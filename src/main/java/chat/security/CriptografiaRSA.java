package chat.security;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;

/**
 * Proporciona operaciones criptográficas RSA para el intercambio de mensajes
 * y la representación Base64 de claves públicas.
 *
 * Utiliza claves RSA de 2048 bits y cifrado OAEP con SHA-256.
 */
public class CriptografiaRSA {
    // RSA - Algoritmo asimétrico (pública encripta, privada descifra)
    // ECB - Electronic Codebook, modo de cifrado de bloques
    // OAEP... - Tipo de padding (relleno) utilizado (Hash principal: SHA-256, Máscaras: MFG1)
    private static final String TRANSFORMACION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    /**
     * Crea una instancia de esta utilidad criptográfica.
     */
    public CriptografiaRSA() {
    }

    /**
     * Genera un par de claves RSA de 2048 bits.
     *
     * @return par compuesto por una clave pública y una clave privada
     * @throws Exception si el entorno no permite inicializar el generador RSA
     */
    public static KeyPair generarParClaves() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    /**
     * Cifra un texto usando la clave pública indicada y codifica el resultado en Base64.
     *
     * @param textoPlano texto que se desea cifrar
     * @param clavePublica clave pública RSA utilizada para el cifrado
     * @return texto cifrado codificado en Base64
     * @throws Exception si la clave, la transformación o el cifrado no son válidos
     */
    public static String encriptar(String textoPlano, PublicKey clavePublica) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION);
        cipher.init(Cipher.ENCRYPT_MODE, clavePublica);
        byte[] bytesEncriptados = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(bytesEncriptados);
    }

    /**
     * Descifra un texto codificado en Base64 usando la clave privada indicada.
     *
     * @param textoBase64 texto cifrado codificado en Base64
     * @param clavePrivada clave privada RSA utilizada para el descifrado
     * @return texto plano descifrado
     * @throws Exception si el texto, la clave o el descifrado no son válidos
     */
    public static String desencriptar(String textoBase64, PrivateKey clavePrivada) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION); // Objeto Cipher
        cipher.init(Cipher.DECRYPT_MODE, clavePrivada); // Modo DECRYPT, utilizando clave privada
        byte[] bytesDesencriptados = cipher.doFinal(Base64.getDecoder().decode(textoBase64)); // Bytes a texto wowowowowow
        return new String(bytesDesencriptados, StandardCharsets.UTF_8);
    }

    /**
     * Codifica la representación de una clave pública en Base64.
     *
     * @param clavePublica clave pública que se desea codificar
     * @return representación codificada en Base64
     */
    public static String clavePublicaABase64(PublicKey clavePublica) {
        return Base64.getEncoder().encodeToString(clavePublica.getEncoded());
    }

    /**
     * Reconstruye una clave pública RSA desde su representación Base64.
     *
     * @param base64 representación codificada en Base64 de la clave pública
     * @return clave pública RSA reconstruida
     * @throws Exception si el texto no es Base64 válido o no representa una clave RSA
     */
    public static PublicKey base64AClavePublica(String base64) throws Exception {
        byte[] bytes = Base64.getDecoder().decode(base64);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytes));
    }
}
