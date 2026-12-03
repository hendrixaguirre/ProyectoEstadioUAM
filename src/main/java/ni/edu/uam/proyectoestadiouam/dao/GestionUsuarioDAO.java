package ni.edu.uam.proyectoestadiouam.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Usuario;
import ni.edu.uam.proyectoestadiouam.seguridad.ClaveUtil;
import ni.edu.uam.proyectoestadiouam.seguridad.Sesion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BiFunction;

public class GestionUsuarioDAO {

    private static final Set<String> ROLES =
            Set.of("ADMIN", "VENTA", "ACCESO");

    public record FilaUsuario(
            Long id,
            String usuario,
            String nombre,
            String rol,
            boolean activo,
            boolean tieneHistorial
    ) {
    }

    public List<FilaUsuario> listar() {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            verificarAdministrador(em);

            List<Object[]> resultados = em.createQuery(
                    "SELECT u.id, u.usuario, u.nombre, u.rol, u.activo " +
                            "FROM Usuario u ORDER BY u.id",
                    Object[].class
            ).getResultList();

            Set<Long> vinculados = new HashSet<>(em.createQuery(
                    "SELECT DISTINCT v.usuario.id FROM Venta v",
                    Long.class
            ).getResultList());

            vinculados.addAll(em.createQuery(
                    "SELECT DISTINCT p.usuarioCierreId FROM Partido p " +
                            "WHERE p.usuarioCierreId IS NOT NULL",
                    Long.class
            ).getResultList());

            List<FilaUsuario> usuarios = new ArrayList<>();

            for (Object[] fila : resultados) {

                Long id = (Long) fila[0];

                usuarios.add(new FilaUsuario(
                        id,
                        (String) fila[1],
                        (String) fila[2],
                        (String) fila[3],
                        (Boolean) fila[4],
                        vinculados.contains(id)
                ));
            }

            return usuarios;
        }
    }

    public Long crear(String nombre, String usuario,
                      String clave, String rol) {

        return escribir((em, administradorId) -> {

            if (nombre == null || nombre.isBlank()) {
                throw new IllegalArgumentException(
                        "Ingrese el nombre completo."
                );
            }

            nombreValidado(nombre);

            if (usuario == null || usuario.isBlank()) {
                throw new IllegalArgumentException(
                        "Ingrese el nombre de usuario."
                );
            }

            String usuarioNormalizado =
                    usuario.strip().toLowerCase(Locale.ROOT);

            if (!usuarioNormalizado.matches("[a-z0-9._-]{3,40}")) {
                throw new IllegalArgumentException(
                        "El usuario debe tener entre 3 y 40 caracteres. " +
                                "Utilice letras, números, puntos, guiones o guiones bajos."
                );
            }

            if (clave == null || clave.isBlank() || clave.length() < 10) {
                throw new IllegalArgumentException(
                        "La contraseña debe contener al menos 10 caracteres."
                );
            }

            if (clave.length() > 128) {
                throw new IllegalArgumentException(
                        "La contraseña no puede superar los 128 caracteres."
                );
            }

            if (rol == null || !ROLES.contains(rol)) {
                throw new IllegalArgumentException(
                        "Seleccione un rol válido."
                );
            }

            Long existentes = em.createQuery(
                            "SELECT COUNT(u) FROM Usuario u " +
                                    "WHERE LOWER(u.usuario) = :usuario",
                            Long.class
                    ).setParameter("usuario", usuarioNormalizado)
                    .getSingleResult();

            if (existentes > 0) {
                throw new IllegalArgumentException(
                        "El nombre de usuario ya existe."
                );
            }

            String sal = ClaveUtil.generarSal();
            String hash = ClaveUtil.generarHash(clave, sal);

            Usuario nuevo = new Usuario(
                    usuarioNormalizado,
                    nombre.strip(),
                    hash,
                    sal,
                    rol
            );

            nuevo.setActivo(true);

            em.persist(nuevo);
            em.flush();

            return nuevo.getId();
        });
    }

    public void cambiarEstado(Long id, boolean activo) {

        escribir((em, administradorId) -> {

            Usuario usuario = buscarUsuario(em, id);

            if (!activo && administradorId.equals(usuario.getId())) {
                throw new IllegalStateException(
                        "No puede desactivar su propia cuenta."
                );
            }

            usuario.setActivo(activo);

            return null;
        });
    }

    public void eliminar(Long id) {

        escribir((em, administradorId) -> {

            Usuario usuario = buscarUsuario(em, id);

            if (administradorId.equals(usuario.getId())) {
                throw new IllegalStateException(
                        "No puede eliminar su propia cuenta."
                );
            }

            if (tieneHistorial(em, id)) {
                throw new IllegalStateException(
                        "Este usuario tiene operaciones asociadas. " +
                                "Puede desactivarlo, pero no eliminarlo."
                );
            }

            em.remove(usuario);
            em.flush();

            return null;
        });
    }

    private void nombreValidado(String nombre) {

        if (nombre.strip().length() > 80) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 80 caracteres."
            );
        }
    }

    private Usuario buscarUsuario(EntityManager em, Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Seleccione un usuario válido."
            );
        }

        Usuario usuario = em.find(
                Usuario.class,
                id,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "El usuario seleccionado no existe."
            );
        }

        return usuario;
    }

    private boolean tieneHistorial(EntityManager em, Long id) {

        Long ventas = em.createQuery(
                        "SELECT COUNT(v) FROM Venta v " +
                                "WHERE v.usuario.id = :id",
                        Long.class
                ).setParameter("id", id)
                .getSingleResult();

        Long cierres = em.createQuery(
                        "SELECT COUNT(p) FROM Partido p " +
                                "WHERE p.usuarioCierreId = :id",
                        Long.class
                ).setParameter("id", id)
                .getSingleResult();

        return ventas > 0 || cierres > 0;
    }

    private Long verificarAdministrador(EntityManager em) {

        Usuario sesion = Sesion.getUsuarioActual();

        if (sesion == null || sesion.getId() == null
                || !sesion.isActivo()
                || !"ADMIN".equals(sesion.getRol())) {

            throw new SecurityException(
                    "Solo administración puede gestionar usuarios."
            );
        }

        Usuario administrador = em.find(
                Usuario.class,
                sesion.getId()
        );

        if (administrador == null
                || !administrador.isActivo()
                || !"ADMIN".equals(administrador.getRol())) {

            throw new SecurityException(
                    "El usuario no tiene permisos de administrador."
            );
        }

        return administrador.getId();
    }

    private <T> T escribir(
            BiFunction<EntityManager, Long, T> operacion) {

        if (!Sesion.puedeGestionarUsuarios()) {
            throw new SecurityException(
                    "No tiene permiso para gestionar usuarios."
            );
        }

        try (EntityManager em = JPAUtil.getEntityManager()) {

            EntityTransaction tx = em.getTransaction();

            try {

                tx.begin();

                em.createNativeQuery(
                        "LOCK TABLE public.usuarios " +
                                "IN SHARE ROW EXCLUSIVE MODE"
                ).executeUpdate();

                Long administradorId = verificarAdministrador(em);

                T resultado = operacion.apply(em, administradorId);

                tx.commit();

                return resultado;

            } catch (RuntimeException e) {

                if (tx.isActive()) {
                    tx.rollback();
                }

                throw e;
            }
        }
    }
}