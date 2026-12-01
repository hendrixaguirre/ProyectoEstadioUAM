package ni.edu.uam.proyectoestadiouam.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.model.Venta;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    public record FilaVenta(Long id, LocalDateTime fecha, String partido, String vendedor, int cantidad, BigDecimal total, String estadoPartido) {

    }

    public record FiltroPartido(Long id, String nombre) {
        @Override public String toString() { return nombre; }
    }

    public List<FilaVenta> listar() {
        return buscarPorFiltros(null, null, null);
    }

    public List<FilaVenta> buscarPorFiltros(LocalDate desde, LocalDate hasta, Long partidoId) {
        verificarPermiso();

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede superar la final.");
        }

        boolean administrador = Sesion.esAdmin();
        Long usuarioId = Sesion.getUsuarioActual().getId();

        StringBuilder jpql = new StringBuilder("""
                SELECT v
                FROM Venta v
                JOIN FETCH v.partido p
                JOIN FETCH v.usuario u
                WHERE 1 = 1
                """);

        if (desde != null) jpql.append(" AND v.fechaVenta >= :desde");
        if (hasta != null) jpql.append(" AND v.fechaVenta < :hasta");
        if (partidoId != null) jpql.append(" AND p.id = :partido");
        if (!administrador) jpql.append(" AND u.id = :vendedor");

        jpql.append(" ORDER BY v.fechaVenta DESC, v.id DESC");

        try (EntityManager em = JPAUtil.getEntityManager()) {
            TypedQuery<Venta> query = em.createQuery(jpql.toString(), Venta.class);

            if (desde != null) query.setParameter("desde", desde.atStartOfDay());
            if (hasta != null) query.setParameter("hasta", hasta.plusDays(1).atStartOfDay());
            if (partidoId != null) query.setParameter("partido", partidoId);
            if (!administrador) query.setParameter("vendedor", usuarioId);

            List<FilaVenta> ventas = new ArrayList<>();

            for (Venta venta : query.getResultList()) {
                ventas.add(new FilaVenta(
                        venta.getId(),
                        venta.getFechaVenta(),
                        venta.getPartido().getEncuentro(),
                        venta.getUsuario().getNombre(),
                        venta.getCantidad(),
                        venta.getTotal(),
                        venta.getPartido().getEstado()
                ));
            }

            return ventas;
        }
    }

    public List<FiltroPartido> listarPartidos() {
        verificarPermiso();

        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<FiltroPartido> partidos = new ArrayList<>();

            List<Partido> resultados = em.createQuery("""
                    SELECT p
                    FROM Partido p
                    ORDER BY p.fechaHora DESC, p.id DESC
                    """, Partido.class).getResultList();

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (Partido partido : resultados) {
                partidos.add(new FiltroPartido(
                        partido.getId(),
                        partido.getEncuentro() + " (" +
                                partido.getFechaHora().format(formato) +
                                ") - " + partido.getEstado()
                ));
            }

            return partidos;
        }
    }

    private void verificarPermiso() {
        if (!Sesion.puedeConsultarHistorial()) {
            throw new SecurityException("No tiene permiso para consultar el historial.");
        }

        if (Sesion.getUsuarioActual() == null || Sesion.getUsuarioActual().getId() == null) {
            throw new SecurityException("No hay un usuario autenticado.");
        }
    }
}