package chat.security;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;

/**
 * Clase CriptografiaRSA encargada de los métodos de generación
 * de clave pública y privada, y encriptado/desencriptado de mensajes
 */
public class CriptografiaRSA {
    // RSA - Algoritmo asimétrico (pública encripta, privada descifra)
    // ECB - Electronic Codebook, modo de cifrado de bloques
    // OAEP... - Tipo de padding (relleno) utilizado (Hash principal: SHA-256, Máscaras: MFG1)
    private static final String TRANSFORMACION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    /**
     * Método que genera clave pública y privada (2048 bits)
     * @return
     * @throws Exception 
     */
    public static KeyPair generarParClaves() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    /**
     * Método que encripta un mensaje.
     * @param textoPlano
     * @param clavePublica
     * @return
     * @throws Exception 
     */
    public static String encriptar(String textoPlano, PublicKey clavePublica) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION);
        cipher.init(Cipher.ENCRYPT_MODE, clavePublica);
        byte[] bytesEncriptados = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(bytesEncriptados);
    }

    /**
     * Método que desencripta un mensaje.
     * @param textoBase64
     * @param clavePrivada
     * @return
     * @throws Exception 
     */
    public static String desencriptar(String textoBase64, PrivateKey clavePrivada) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION); // Objeto Cipher
        cipher.init(Cipher.DECRYPT_MODE, clavePrivada); // Modo DECRYPT, utilizando clave privada
        byte[] bytesDesencriptados = cipher.doFinal(Base64.getDecoder().decode(textoBase64)); // Bytes a texto wowowowowow
        return new String(bytesDesencriptados, StandardCharsets.UTF_8);
    }
    public static String desencriptar(String textoBase64, PrivateKey clavePrivada) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION);
        cipher.init(Cipher.DECRYPT_MODE, clavePrivada);
        byte[] bytesDesencriptados = cipher.doFinal(Base64.getDecoder().decode(textoBase64));
        return new String(bytesDesencriptados, StandardCharsets.UTF_8);
    }

    /**
     * Método que transforma la clave pública a bytes (Base64)
     * @param clavePublica
     * @return 
     */
    public static String clavePublicaABase64(PublicKey clavePublica) {
        return Base64.getEncoder().encodeToString(clavePublica.getEncoded());
    }

    /**
     * Método que regresa la clave pública a su estado original
     * @param base64
     * @return
     * @throws Exception 
     */
    public static PublicKey base64AClavePublica(String base64) throws Exception {
        byte[] bytes = Base64.getDecoder().decode(base64);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytes));
    }
}
