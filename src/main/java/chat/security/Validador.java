package chat.security;

import java.nio.charset.StandardCharsets;

public class Validador {
    public static final int MAX_BYTES_MENSAJE = 80;

    public static String validarNombre(String nombre){
        if (nombre == null || nombre.isBlank()) {
            return "El nombre no puede estar vacio.";
        }
        if (nombre.length() < 3) {
            return "El nombre debe tener al menos 3 caracteres.";
        }
        if (nombre.length() > 15) {
            return "El nombre no puede tener mas de 15 caracteres.";
        }
        if (!nombre.matches("[\\p{L}\\p{N}]+")) {
            return "El nombre solo puede contener letras y números.";
        }
        return null;
    }

    public static String validarMensaje(String mensaje) {
        if (mensaje == null || mensaje.isBlank()) {
            return "El mensaje no puede estar vacio.";
        }
        if (mensaje.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES_MENSAJE) {
            return "El mensaje no puede tener mas de " + MAX_BYTES_MENSAJE + " bytes.";
        }
        if (mensaje.chars().anyMatch(Character::isISOControl)) {
            return "El mensaje contiene caracteres de control no permitidos.";
        }
        return null;
    }
}
