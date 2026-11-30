package ni.edu.uam.proyectoestadiouam.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    public record FilaVenta(Long id, LocalDateTime fecha, String partido, String vendedor, int cantidad, BigDecimal total) {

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
        StringBuilder sql = new StringBuilder("""
                SELECT v.id, v.fecha_venta, p.equipo_local || ' vs ' || p.equipo_visitante,
                       u.nombre, v.cantidad, v.total
                FROM public.ventas v
                JOIN public.partidos p ON p.id = v.partido_id
                JOIN public.usuarios u ON u.id = v.usuario_id
                WHERE 1 = 1
                """);
        if (desde != null) sql.append(" AND v.fecha_venta >= :desde");
        if (hasta != null) sql.append(" AND v.fecha_venta < :hasta");
        if (partidoId != null) sql.append(" AND v.partido_id = :partido");
        if (!Sesion.esAdmin()) sql.append(" AND v.usuario_id = :vendedor");
        sql.append(" ORDER BY v.fecha_venta DESC, v.id DESC");
        try (EntityManager em = JPAUtil.getEntityManager()) {
            Query query = em.createNativeQuery(sql.toString());
            if (desde != null) query.setParameter("desde", Timestamp.valueOf(desde.atStartOfDay()));
            if (hasta != null) query.setParameter("hasta", Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
            if (partidoId != null) query.setParameter("partido", partidoId);
            if (!Sesion.esAdmin()) query.setParameter("vendedor", Sesion.getUsuarioActual().getId());
            List<FilaVenta> ventas = new ArrayList<>();
            for (Object resultado : query.getResultList()) {
                Object[] fila = (Object[]) resultado;
                LocalDateTime fecha = fila[1] instanceof LocalDateTime f ? f : ((Timestamp) fila[1]).toLocalDateTime();
                ventas.add(new FilaVenta(((Number) fila[0]).longValue(), fecha, (String) fila[2], (String) fila[3], ((Number) fila[4]).intValue(), (BigDecimal) fila[5]));
            }
            return ventas;
        }
    }

    public List<FiltroPartido> listarPartidos() {
        verificarPermiso();
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<FiltroPartido> partidos = new ArrayList<>();
            for (Object resultado : em.createNativeQuery("""
                    SELECT id, equipo_local || ' vs ' || equipo_visitante || ' (' ||
                           to_char(fecha_hora, 'DD/MM/YYYY HH24:MI') || ')' AS nombre
                    FROM public.partidos ORDER BY fecha_hora DESC, id DESC
                    """).getResultList()) {
                Object[] fila = (Object[]) resultado;
                partidos.add(new FiltroPartido(((Number) fila[0]).longValue(), (String) fila[1]));
            }
            return partidos;
        }
    }

    private void verificarPermiso() {
        if (!Sesion.puedeConsultarHistorial()) {
            throw new SecurityException("No tiene permiso para consultar el historial.");
        }
    }
}
