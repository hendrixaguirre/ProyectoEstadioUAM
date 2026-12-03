package ni.edu.uam.proyectoestadiouam.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import ni.edu.uam.proyectoestadiouam.database.JPAUtil;
import ni.edu.uam.proyectoestadiouam.model.Usuario;
import ni.edu.uam.proyectoestadiouam.seguridad.ClaveUtil;
import java.util.List;

public class UsuarioDAO {

    public Usuario buscarPorUsuario(String usuario) {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            List<Usuario> lista = em.createQuery("SELECT u FROM Usuario u WHERE u.usuario = :usuario", Usuario.class).setParameter("usuario", usuario).getResultList();
            return lista.isEmpty() ? null : lista.getFirst();
        }
    }

    public Usuario autenticar(String usuario, String clave) {
        Usuario encontrado = buscarPorUsuario(usuario.trim());

        if (encontrado != null && encontrado.isActivo()
                && ClaveUtil.verificarClave(clave, encontrado.getClaveHash(), encontrado.getSal())) {
            return encontrado;
        }

        return null;
    }

    public void crearUsuariosIniciales() {
        try (EntityManager em = JPAUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.createNativeQuery("LOCK TABLE public.usuarios IN SHARE ROW EXCLUSIVE MODE").executeUpdate();
                Long cantidad = em.createQuery("SELECT COUNT(u) FROM Usuario u", Long.class).getSingleResult();
                if (cantidad == 0) {
                    String admin = System.getenv("DEMO_ADMIN_PASSWORD");
                    String venta = System.getenv("DEMO_VENTA_PASSWORD");
                    String acceso = System.getenv("DEMO_ACCESO_PASSWORD");
                    if (admin == null || venta == null || acceso == null || admin.length() < 10 || venta.length() < 10 || acceso.length() < 10) {
                        throw new IllegalStateException("Configura las tres claves DEMO_*_PASSWORD (mínimo 10 caracteres).");
                    }
                    em.persist(nuevo("admin", "Administrador", admin, "ADMIN"));
                    em.persist(nuevo("ventas", "Operador de ventas", venta, "VENTA"));
                    em.persist(nuevo("acceso", "Operador de acceso", acceso, "ACCESO"));
                }
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    private Usuario nuevo(String usuario, String nombre, String clave, String rol) {
        String sal = ClaveUtil.generarSal();
        return new Usuario(usuario, nombre, ClaveUtil.generarHash(clave, sal), sal, rol);
    }
}