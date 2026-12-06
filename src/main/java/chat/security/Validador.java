package chat.security;

import java.nio.charset.StandardCharsets;

/**
 * Contiene las validaciones de nombres de usuario y mensajes del chat.
 */
public class Validador {
    /** Tamaño máximo permitido para un mensaje, medido en bytes */
    public static final int MAX_BYTES_MENSAJE = 80;

    /** Devuelve un error si el nombre no cumple las reglas y regresa null si es válido. */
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

    /** Devuelve un error si el mensaje está vacío, si es demasiado largo o contiene controles. */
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
