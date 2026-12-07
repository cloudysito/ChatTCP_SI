package chat.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Genera y verifica hashes seguros para las contraseñas de las cuentas.
 *
 * Utiliza una sal aleatoria y derivación de claves para evitar almacenar
 * contraseñas en texto plano.
 */
public class GestorContrasenas {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 600_000;
    private static final int ITERACIONES_MAXIMAS = 2_000_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;
    private static final int BYTES_HASH = BITS_HASH / 8;

    private final SecureRandom random = new SecureRandom();

    /**
     * Crea un gestor de contraseñas con un generador de sal aleatoria.
     */
    public GestorContrasenas() {
    }

    /**
     * Genera una representación de hash que incluye las iteraciones, la sal y el resultado.
     *
     * @param clave contraseña que se desea procesar
     * @return hash codificado con sus parámetros y su sal
     * @throws IllegalArgumentException si la contraseña es {@code null}
     * @throws IllegalStateException si no se puede ejecutar el algoritmo de derivación
     */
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

    /**
     * Comprueba si una contraseña coincide con un hash almacenado.
     *
     * @param clave contraseña que se desea comprobar
     * @param guardado representación del hash previamente generado
     * @return {@code true} si la contraseña coincide con un hash válido; {@code false} en caso contrario
     * @throws IllegalStateException si no se puede ejecutar el algoritmo de derivación
     */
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

    /**
     * Deriva un hash de la contraseña usando la sal y el número de iteraciones indicados.
     *
     * @param clave contraseña representada como caracteres
     * @param sal sal criptográfica
     * @param iteraciones cantidad de iteraciones para la derivación
     * @return bytes del hash derivado
     * @throws IllegalStateException si no se puede ejecutar el algoritmo de derivación
     */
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