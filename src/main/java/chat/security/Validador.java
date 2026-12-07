package chat.security;

import java.nio.charset.StandardCharsets;

/**
 * Valida nombres de usuario y mensajes antes de que se procesen en el chat.
 *
 * Centraliza las reglas de formato y tamaño aplicables a esos datos.
 */
public class Validador {
    /** Tamaño máximo permitido para un mensaje, medido en bytes. */
    public static final int MAX_BYTES_MENSAJE = 80;

    /**
     * Crea una instancia de esta utilidad de validación.
     */
    public Validador() {
    }

    /**
     * Comprueba que el nombre contenga entre 3 y 15 letras o números.
     *
     * @param nombre nombre que se desea validar
     * @return {@code null} si el nombre es válido; de lo contrario, el motivo del rechazo
     */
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

    /**
     * Comprueba que el mensaje no esté vacío, supere el tamaño permitido ni contenga controles.
     *
     * @param mensaje mensaje que se desea validar
     * @return {@code null} si el mensaje es válido; de lo contrario, el motivo del rechazo
     */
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
