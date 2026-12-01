package ni.edu.uam.proyectoestadiouam.dao;

import ni.edu.uam.proyectoestadiouam.model.ReporteFila;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Boleto;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Consultas JPQL de ventas y asistencias usando la conexión común del proyecto. */
public class ReporteDAO {
    private static final DateTimeFormatter FORMATO_PARTIDO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public record PartidoOpcion(long id, String nombre) {
        @Override public String toString() { return nombre; }
    }

    public List<PartidoOpcion> listarPartidos() {
        verificarPermiso();

        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Partido p ORDER BY p.fechaHora DESC", Partido.class)
                    .getResultList()
                    .stream()
                    .map(p -> new PartidoOpcion(p.getId(), p.getEncuentro() + " — " + p.getFechaHora().format(FORMATO_PARTIDO) + " — " + p.getEstado()))
                    .toList();
        } finally {
            em.close();
        }
    }

    public List<ReporteFila> consultarVentas(Long partidoId, LocalDate inicio, LocalDate fin) {
        return consultar(false, partidoId, inicio, fin);
    }

    public List<ReporteFila> consultarAsistencia(Long partidoId, LocalDate inicio, LocalDate fin) {
        return consultar(true, partidoId, inicio, fin);
    }

    private List<ReporteFila> consultar(boolean asistencia, Long partidoId, LocalDate inicio, LocalDate fin) {
        verificarPermiso();

        if (inicio != null && fin != null && fin.isBefore(inicio)) {
            throw new IllegalArgumentException("La fecha final no puede ser anterior a la inicial.");
        }

        StringBuilder jpql = new StringBuilder("SELECT b FROM Boleto b JOIN FETCH b.partido WHERE 1 = 1");
        if (asistencia) jpql.append(" AND b.fechaIngreso IS NOT NULL");
        if (partidoId != null) jpql.append(" AND b.partido.id = :partidoId");
        if (inicio != null) jpql.append(asistencia ? " AND b.fechaIngreso >= :inicio" : " AND b.fechaVenta >= :inicio");
        if (fin != null) jpql.append(asistencia ? " AND b.fechaIngreso < :finExclusivo" : " AND b.fechaVenta < :finExclusivo");
        jpql.append(asistencia ? " ORDER BY b.fechaIngreso, b.codigo" : " ORDER BY b.fechaVenta, b.codigo");

        EntityManager em = JPAUtil.getEntityManager();
        try {
            var consulta = em.createQuery(jpql.toString(), Boleto.class);
            if (partidoId != null) consulta.setParameter("partidoId", partidoId);
            if (inicio != null) consulta.setParameter("inicio", inicio.atStartOfDay());
            if (fin != null) consulta.setParameter("finExclusivo", fin.plusDays(1).atStartOfDay());

            return consulta.getResultList().stream()
                    .map(b -> new ReporteFila(
                            b.getCodigo(),
                            b.getPartido().getEncuentro(),
                            b.getFechaVenta(),
                            b.getFechaIngreso(),
                            b.getPrecio(),
                            b.getPartido().getEstado()))
                    .toList();
        } finally {
            em.close();
        }
    }

    private void verificarPermiso() {
        if (!Sesion.puedeVerReportes()) {
            throw new SecurityException("No tiene permiso para consultar reportes.");
        }
    }
}