package chat.security;

public class Validador {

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
}
