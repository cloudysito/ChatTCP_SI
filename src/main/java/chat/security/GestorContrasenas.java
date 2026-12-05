package chat.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class GestorContrasenas {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 600_000;
    private static final int ITERACIONES_MAXIMAS = 2_000_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;
    private static final int BYTES_HASH = BITS_HASH / 8;

    private final SecureRandom random = new SecureRandom();

    public String hashear(String clave) {
        if (clave == null) {
            throw new IllegalArgumentException("La clave no puede ser null.");
        }

        byte[] sal = new byte[BYTES_SAL];
        random.nextBytes(sal);
        char[] claveChars = clave.toCharArray();
        byte[] hash;
        try {
            hash = derivar(claveChars, sal, ITERACIONES);
        } finally {
            Arrays.fill(claveChars, '\0');
        }

        Base64.Encoder base64 = Base64.getEncoder();
        return ITERACIONES + ":" + base64.encodeToString(sal) + ":" + base64.encodeToString(hash);
    }

    public boolean verificar(String clave, String guardado) {
        if (clave == null || guardado == null) {
            return false;
        }

        String[] partes = guardado.split(":", 3);
        if (partes.length != 3) {
            return false;
        }

        final int iteraciones;
        final byte[] sal;
        final byte[] esperado;
        try {
            iteraciones = Integer.parseInt(partes[0]);
            sal = Base64.getDecoder().decode(partes[1]);
            esperado = Base64.getDecoder().decode(partes[2]);
        } catch (IllegalArgumentException e) {
            return false;
        }

        if (iteraciones < ITERACIONES || iteraciones > ITERACIONES_MAXIMAS
                || sal.length != BYTES_SAL || esperado.length != BYTES_HASH) {
            return false;
        }

        char[] claveChars = clave.toCharArray();
        byte[] calculado;
        try {
            calculado = derivar(claveChars, sal, iteraciones);
        } finally {
            Arrays.fill(claveChars, '\0');
        }
        return MessageDigest.isEqual(esperado, calculado);
    }

    private byte[] derivar(char[] clave, byte[] sal, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(clave, sal, iteraciones, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo hashear la clave", e);
        } finally {
            spec.clearPassword();
        }
    }
}