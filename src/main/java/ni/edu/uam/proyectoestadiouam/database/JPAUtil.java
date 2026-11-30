package ni.edu.uam.proyectoestadiouam.database;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class JPAUtil {
    private static EntityManagerFactory fabrica;

    public static synchronized void iniciar() {
        if (fabrica != null) {
            return;
        }
        String clave = System.getenv("DB_PASSWORD");
        if (clave == null || clave.isBlank()) {
            throw new IllegalStateException("Configura la variable de entorno DB_PASSWORD.");
        }
        String url = System.getenv("DB_URL");
        if (url == null || url.isBlank()) {
            url = "jdbc:postgresql://localhost:5432/bd_estadio";
        }
        String usuario = System.getenv("DB_USER");
        if (usuario == null || usuario.isBlank()) {
            usuario = "postgres";
        }
        Map<String, String> propiedades = new HashMap<>();
        propiedades.put("jakarta.persistence.jdbc.url", url);
        propiedades.put("jakarta.persistence.jdbc.user", usuario);
        propiedades.put("jakarta.persistence.jdbc.password", clave);
        fabrica = Persistence.createEntityManagerFactory("EstadioPU", propiedades);
    }

    public static synchronized EntityManager getEntityManager() {
        if (fabrica == null) {
            iniciar();
        }
        return fabrica.createEntityManager();
    }

    public static synchronized void cerrar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
            fabrica = null;
        }
    }
}
