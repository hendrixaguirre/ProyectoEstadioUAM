package ni.edu.uam.proyectoestadiouam.dao;

import ni.edu.uam.proyectoestadiouam.model.ResultadoAcceso;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Boleto;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.model.ResumenPartido;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

public class AccesoDAO {
    public ResultadoAcceso validar(long partidoId, String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Escribe el código del boleto.");
        }
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Partido partido = em.find(Partido.class, partidoId, LockModeType.PESSIMISTIC_WRITE);
            if (partido == null) {
                throw new IllegalArgumentException("El partido seleccionado no existe.");
            }
            List<Boleto> encontrados = em.createQuery(
                            "SELECT b FROM Boleto b JOIN FETCH b.partido WHERE b.codigo = :codigo", Boleto.class)
                    .setParameter("codigo", codigo.trim().toUpperCase(Locale.ROOT))
                    .getResultList();
            if (encontrados.isEmpty()) {
                tx.commit();
                return ResultadoAcceso.NO_ENCONTRADO;
            }
            Boleto boleto = encontrados.get(0);
            if (boleto.getPartidoId() != partidoId) {
                tx.commit();
                return ResultadoAcceso.OTRO_PARTIDO;
            }
            if (boleto.isUtilizado()) {
                tx.commit();
                return ResultadoAcceso.YA_UTILIZADO;
            }
            boleto.registrarIngreso(LocalDateTime.now(ZoneId.of("America/Managua")));
            tx.commit();
            return ResultadoAcceso.AUTORIZADO;
        } catch (RuntimeException error) {
            if (tx.isActive()) tx.rollback();
            throw error;
        } finally {
            em.close();
        }
    }

    public List<Boleto> listarIngresos(long partidoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT b FROM Boleto b JOIN FETCH b.partido WHERE b.partido.id = :id " +
                                    "AND b.fechaIngreso IS NOT NULL ORDER BY b.fechaIngreso DESC", Boleto.class)
                    .setParameter("id", partidoId).getResultList();
        } finally {
            em.close();
        }
    }

    public ResumenPartido consultarResumen(long partidoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Partido partido = em.find(Partido.class, partidoId);
            if (partido == null) {
                throw new IllegalArgumentException("El partido seleccionado no existe.");
            }
            Long vendidos = em.createQuery(
                            "SELECT COUNT(b) FROM Boleto b WHERE b.partido.id = :id", Long.class)
                    .setParameter("id", partidoId).getSingleResult();
            Long asistencias = em.createQuery(
                            "SELECT COUNT(b) FROM Boleto b WHERE b.partido.id = :id AND b.fechaIngreso IS NOT NULL", Long.class)
                    .setParameter("id", partidoId).getSingleResult();
            BigDecimal recaudacion = em.createQuery(
                            "SELECT SUM(b.precio) FROM Boleto b WHERE b.partido.id = :id", BigDecimal.class)
                    .setParameter("id", partidoId).getSingleResult();
            if (recaudacion == null) {
                recaudacion = BigDecimal.ZERO;
            }
            return new ResumenPartido(vendidos.intValue(),
                    partido.getCapacidad() - vendidos.intValue(), asistencias.intValue(), recaudacion);
        } finally {
            em.close();
        }
    }
}
