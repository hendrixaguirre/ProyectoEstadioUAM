package ni.edu.uam.proyectoestadiouam.dao;

import ni.edu.uam.proyectoestadiouam.model.ResultadoAcceso;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Boleto;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.model.ResumenPartido;
import ni.edu.uam.proyectoestadiouam.model.Usuario;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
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

        Usuario usuarioSesion = verificarPermiso();

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Escribe el código del boleto.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            Usuario operador = em.find(
                    Usuario.class,
                    usuarioSesion.getId(),
                    LockModeType.PESSIMISTIC_READ
            );

            if (operador == null || !operador.isActivo()
                    || (!"ADMIN".equals(operador.getRol())
                    && !"ACCESO".equals(operador.getRol()))) {

                throw new SecurityException(
                        "El usuario no tiene permiso para validar boletos."
                );
            }

            Partido partido = em.find(
                    Partido.class,
                    partidoId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (partido == null) {
                throw new IllegalArgumentException(
                        "El partido seleccionado no existe."
                );
            }

            if (!partido.estaProgramado()) {
                throw new IllegalStateException(
                        "No se pueden validar boletos de un partido "
                                + partido.getEstado().toLowerCase(Locale.ROOT) + "."
                );
            }

            List<Boleto> encontrados = em.createQuery(
                            "SELECT b FROM Boleto b JOIN FETCH b.partido WHERE b.codigo = :codigo",
                            Boleto.class
                    )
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

            boleto.registrarIngreso(
                    LocalDateTime.now(ZoneId.of("America/Managua"))
            );

            tx.commit();

            return ResultadoAcceso.AUTORIZADO;

        } catch (RuntimeException error) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw error;

        } finally {
            em.close();
        }
    }

    public List<Boleto> listarIngresos(long partidoId) {

        verificarPermiso();

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                            "SELECT b FROM Boleto b JOIN FETCH b.partido WHERE b.partido.id = :id " +
                                    "AND b.fechaIngreso IS NOT NULL ORDER BY b.fechaIngreso DESC",
                            Boleto.class
                    )
                    .setParameter("id", partidoId)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public ResumenPartido consultarResumen(long partidoId) {

        verificarPermiso();

        EntityManager em = JPAUtil.getEntityManager();

        try {

            Partido partido = em.find(Partido.class, partidoId);

            if (partido == null) {
                throw new IllegalArgumentException(
                        "El partido seleccionado no existe."
                );
            }

            Long vendidos = em.createQuery(
                            "SELECT COUNT(b) FROM Boleto b WHERE b.partido.id = :id",
                            Long.class
                    )
                    .setParameter("id", partidoId)
                    .getSingleResult();

            Long asistencias = em.createQuery(
                            "SELECT COUNT(b) FROM Boleto b WHERE b.partido.id = :id AND b.fechaIngreso IS NOT NULL",
                            Long.class
                    )
                    .setParameter("id", partidoId)
                    .getSingleResult();

            BigDecimal recaudacion = em.createQuery(
                            "SELECT SUM(b.precio) FROM Boleto b WHERE b.partido.id = :id",
                            BigDecimal.class
                    )
                    .setParameter("id", partidoId)
                    .getSingleResult();

            if (recaudacion == null) {
                recaudacion = BigDecimal.ZERO;
            }

            return new ResumenPartido(
                    vendidos.intValue(),
                    partido.getCapacidad() - vendidos.intValue(),
                    asistencias.intValue(),
                    recaudacion
            );

        } finally {
            em.close();
        }
    }

    private Usuario verificarPermiso() {

        if (!Sesion.puedeValidarAcceso()) {
            throw new SecurityException(
                    "No tiene permiso para realizar operaciones de acceso."
            );
        }

        Usuario usuario = Sesion.getUsuarioActual();

        if (usuario == null || usuario.getId() == null) {
            throw new SecurityException(
                    "No hay un usuario autenticado."
            );
        }

        return usuario;
    }
}