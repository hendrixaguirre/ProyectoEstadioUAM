package ni.edu.uam.proyectoestadiouam.seguridad;

import jakarta.persistence.EntityManager;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Usuario;

public final class Sesion {
    private static Usuario usuarioActual;

    private Sesion() { }

    public static void iniciarSesion(Usuario usuario) {
        if (usuario == null || usuario.getId() == null
                || usuario.getRol() == null || !usuario.isActivo()
                || !java.util.Set.of("ADMIN", "VENTA", "ACCESO").contains(usuario.getRol())) {
            throw new IllegalArgumentException("Usuario o rol inválido");
        }
        usuarioActual = usuario;
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public static boolean haySesion() {
        if (usuarioActual == null) {
            return false;
        }

        try (EntityManager em = JPAUtil.getEntityManager()) {
            Long cantidad = em.createQuery(
                            "SELECT COUNT(u) FROM Usuario u " +
                                    "WHERE u.id = :id AND u.activo = true AND u.rol = :rol",
                            Long.class)
                    .setParameter("id", usuarioActual.getId())
                    .setParameter("rol", usuarioActual.getRol())
                    .getSingleResult();

            if (cantidad == 0) {
                cerrarSesion();
                return false;
            }

            return true;

        } catch (RuntimeException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean esAdmin() {
        return tieneRol("ADMIN");
    }

    public static boolean esVenta() {
        return tieneRol("VENTA");
    }

    public static boolean esAcceso() {
        return tieneRol("ACCESO");
    }

    public static boolean puedeVender() {
        return tieneRol("ADMIN", "VENTA");
    }

    public static boolean puedeConsultarHistorial() {
        return puedeVender();
    }

    public static boolean puedeValidarAcceso() {
        return tieneRol("ADMIN", "ACCESO");
    }

    public static boolean puedeGestionarPartidos() {
        return esAdmin();
    }

    public static boolean puedeVerReportes() {
        return esAdmin();
    }

    public static boolean puedeVerEstadisticas() {
        return esAdmin();
    }

    public static boolean puedeGestionarUsuarios() {
        return esAdmin();
    }

    public static void cerrarSesion() {
        usuarioActual = null;
    }

    private static boolean tieneRol(String... roles) {
        if (!haySesion()) {
            return false;
        }

        for (String rol : roles) {
            if (rol.equals(usuarioActual.getRol())) {
                return true;
            }
        }

        return false;
    }
}