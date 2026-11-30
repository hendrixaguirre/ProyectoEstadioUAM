package ni.edu.uam.proyectoestadiouam.seguridad;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class ClaveUtil {
    private static final int ITERACIONES = 600_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private ClaveUtil() { }

    public static String generarSal() {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    public static String generarHash(String clave, String sal) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(),
                Base64.getDecoder().decode(sal), ITERACIONES, 256);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo generar el hash", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verificarClave(String clave, String hash, String sal) {
        if (clave == null || hash == null || sal == null) return false;
        try {
            return MessageDigest.isEqual(Base64.getDecoder().decode(hash), Base64.getDecoder().decode(generarHash(clave, sal)));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
