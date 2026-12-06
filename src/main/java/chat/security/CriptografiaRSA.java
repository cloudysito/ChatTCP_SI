package chat.security;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;

public class CriptografiaRSA {
    private static final String TRANSFORMACION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    public static KeyPair generarParClaves() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    public static String encriptar(String textoPlano, PublicKey clavePublica) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION);
        cipher.init(Cipher.ENCRYPT_MODE, clavePublica);
        byte[] bytesEncriptados = cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(bytesEncriptados);
    }

    public static String desencriptar(String textoBase64, PrivateKey clavePrivada) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION);
        cipher.init(Cipher.DECRYPT_MODE, clavePrivada);
        byte[] bytesDesencriptados = cipher.doFinal(Base64.getDecoder().decode(textoBase64));
        return new String(bytesDesencriptados, StandardCharsets.UTF_8);
    }

    public static String clavePublicaABase64(PublicKey clavePublica) {
        return Base64.getEncoder().encodeToString(clavePublica.getEncoded());
    }

    public static PublicKey base64AClavePublica(String base64) throws Exception {
        byte[] bytes = Base64.getDecoder().decode(base64);
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytes));
    }
}
