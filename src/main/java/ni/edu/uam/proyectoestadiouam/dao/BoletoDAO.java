package ni.edu.uam.proyectoestadiouam.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Boleto;
import ni.edu.uam.proyectoestadiouam.model.Partido;
import ni.edu.uam.proyectoestadiouam.model.ResumenPartido;
import ni.edu.uam.proyectoestadiouam.model.Usuario;
import ni.edu.uam.proyectoestadiouam.model.Venta;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BoletoDAO {


    public List<Partido> listarPartidos() {

        verificarPermiso();

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT p FROM Partido p WHERE p.estado = :estado ORDER BY p.id",
                    Partido.class
            ).setParameter("estado", "PROGRAMADO").getResultList();

        } finally {
            em.close();
        }
    }


    public List<Boleto> vender(Long partidoId, Usuario usuario, int cantidad) {
        Usuario usuarioSesion = verificarPermiso();
        if (partidoId == null || usuario == null ||
                usuario.getId() == null || cantidad <= 0) {
            throw new IllegalArgumentException(
                    "Los datos de la venta no son válidos"
            );
        }
        if (!usuarioSesion.getId().equals(usuario.getId())) {
            throw new SecurityException(
                    "El vendedor no coincide con el usuario autenticado."
            );
        }
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Usuario vendedor = em.find(
                    Usuario.class,
                    usuario.getId(),
                    LockModeType.PESSIMISTIC_READ
            );
            if (vendedor == null) {
                throw new IllegalArgumentException(
                        "El usuario no existe"
                );
            }
            if (!vendedor.isActivo()) {
                throw new SecurityException(
                        "El usuario se encuentra desactivado."
                );
            }
            if (!"ADMIN".equals(vendedor.getRol()) &&
                    !"VENTA".equals(vendedor.getRol())) {
                throw new SecurityException(
                        "El usuario no tiene permiso para registrar ventas."
                );
            }
            Partido partido = em.find(Partido.class, partidoId, LockModeType.PESSIMISTIC_WRITE
            );
            if (partido == null) {
                throw new IllegalArgumentException(
                        "El partido no existe"
                );
            }

            if (!partido.estaProgramado()) {
                throw new IllegalStateException(
                        "No se pueden vender boletos de un partido " +
                                partido.getEstado().toLowerCase()
                );
            }

            Long vendidos = em.createQuery(
                            "SELECT COUNT(b) FROM Boleto b " +
                                    "WHERE b.partido.id = :partidoId",
                            Long.class
                    ).setParameter("partidoId", partidoId)
                    .getSingleResult();
            if (vendidos + cantidad > partido.getCapacidad()) {
                throw new IllegalStateException(
                        "No hay suficientes boletos disponibles"
                );
            }
            LocalDateTime fecha = LocalDateTime.now();
            BigDecimal total = partido.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            Venta venta = new Venta(partido, vendedor, fecha, cantidad, total);
            em.persist(venta);
            List<Boleto> boletos = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                Boleto boleto = new Boleto(partido, fecha);
                boleto.setVenta(venta);
                em.persist(boleto);
                boletos.add(boleto);
            }
            tx.commit();
            return boletos;
        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Boleto> listarPorPartido(Long partidoId) {

        verificarPermiso();

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT b FROM Boleto b " +
                                    "JOIN FETCH b.partido " +
                                    "WHERE b.partido.id = :partidoId " +
                                    "ORDER BY b.id",
                            Boleto.class
                    ).setParameter("partidoId", partidoId)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public List<Boleto> listarPorVenta(Long ventaId) {

        verificarPermiso();

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT b FROM Boleto b " +
                                    "JOIN FETCH b.partido " +
                                    "WHERE b.venta.id = :ventaId " +
                                    "ORDER BY b.id",
                            Boleto.class
                    ).setParameter("ventaId", ventaId)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public Boleto obtenerParaExportar(Long boletoId) {

        verificarPermiso();

        if (boletoId == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un boleto válido."
            );
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {
            List<Boleto> boletos = em.createQuery(
                            "SELECT b FROM Boleto b " +
                                    "JOIN FETCH b.partido " +
                                    "WHERE b.id = :boletoId",
                            Boleto.class
                    ).setParameter("boletoId", boletoId)
                    .getResultList();

            if (boletos.isEmpty()) {
                throw new IllegalArgumentException(
                        "El boleto no existe."
                );
            }

            Boleto boleto = boletos.get(0);

            if (!boleto.getPartido().estaProgramado()) {
                throw new IllegalStateException(
                        "No se puede exportar un boleto de un partido " +
                                boleto.getPartido().getEstado().toLowerCase(java.util.Locale.ROOT) + "."
                );
            }

            return boleto;

        } finally {
            em.close();
        }
    }

    public ResumenPartido obtenerResumen(Long partidoId) {

        verificarPermiso();

        EntityManager em = JPAUtil.getEntityManager();

        try {
            Partido partido = em.find(Partido.class, partidoId);

            if (partido == null) {
                throw new IllegalArgumentException(
                        "El partido no existe"
                );
            }

            Long vendidos = em.createQuery(
                            "SELECT COUNT(b) FROM Boleto b " +
                                    "WHERE b.partido.id = :partidoId",
                            Long.class
                    ).setParameter("partidoId", partidoId)
                    .getSingleResult();

            Long asistencias = em.createQuery(
                            "SELECT COUNT(b) FROM Boleto b " +
                                    "WHERE b.partido.id = :partidoId " +
                                    "AND b.fechaIngreso IS NOT NULL",
                            Long.class
                    ).setParameter("partidoId", partidoId)
                    .getSingleResult();

            BigDecimal recaudacion = em.createQuery(
                            "SELECT SUM(b.precio) FROM Boleto b " +
                                    "WHERE b.partido.id = :partidoId",
                            BigDecimal.class
                    ).setParameter("partidoId", partidoId)
                    .getSingleResult();

            if (recaudacion == null) {
                recaudacion = BigDecimal.ZERO;
            }

            int disponibles = partido.getCapacidad()
                    - vendidos.intValue();

            return new ResumenPartido(
                    vendidos.intValue(),
                    disponibles,
                    asistencias.intValue(),
                    recaudacion
            );

        } finally {
            em.close();
        }
    }

    private Usuario verificarPermiso() {

        if (!Sesion.puedeVender()) {
            throw new SecurityException(
                    "No tiene permiso para realizar operaciones de venta."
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