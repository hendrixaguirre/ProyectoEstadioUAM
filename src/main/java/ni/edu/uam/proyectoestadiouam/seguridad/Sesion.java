package ni.edu.uam.proyectoestadiouam.seguridad;

import ni.edu.uam.proyectoestadiouam.model.Usuario;

public final class Sesion {
    private static Usuario usuarioActual;

    private Sesion() { }

    public static void iniciarSesion(Usuario usuario) {
        if (usuario == null || !java.util.Set.of("ADMIN", "VENTA", "ACCESO").contains(usuario.getRol())) {
            throw new IllegalArgumentException("Usuario o rol inválido");
        }
        usuarioActual = usuario;
    }

    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }
    public static boolean haySesion() {
        return usuarioActual != null;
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
        return esAdmin() || esVenta();
    }
    public static boolean puedeConsultarHistorial() {
        return puedeVender();
    }
    public static boolean puedeValidarAcceso() {
        return esAdmin() || esAcceso();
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
    public static void cerrarSesion() {
        usuarioActual = null;
    }

    private static boolean tieneRol(String rol) {
        return haySesion() && rol.equals(usuarioActual.getRol());
    }
}
