package chat.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Logger;

/**
 * Registra eventos relevantes del servidor en la bitácora de la aplicación.
 *
 * Centraliza la escritura de entradas para facilitar el seguimiento
 * de la actividad y los errores.
 *
 * @author edgar
 */
public class Bitacora {
    private static final Logger logger = Logger.getLogger("chat");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

    /**
     * Crea una instancia de la utilidad de bitácora.
     */
    public Bitacora() {
    }

    static {
        Formatter formato = new Formatter() {
            @Override
            public String format(java.util.logging.LogRecord record) {
                String texto = record.getMessage().replaceAll("[\\r\\n]", " ");
                return FORMATO_FECHA_HORA.format(Instant.ofEpochMilli(record.getMillis())) + " [" + record.getLevel() + "] - " + texto + System.lineSeparator();
            }
        };
        logger.setUseParentHandlers(false);
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setFormatter(formato);
        logger.addHandler(consoleHandler);
        
        try {
            Files.createDirectories(Path.of("logs"));
            FileHandler fileHandler = new FileHandler("logs/bitacora.log", true);
            fileHandler.setEncoding("UTF-8");
            fileHandler.setFormatter(formato);
            logger.addHandler(fileHandler);
        } catch (Exception e) {
            System.err.println("No se pudo abrir la bitácora: " + e.getMessage());
        }
    }

    /**
     * Registra un mensaje informativo.
     *
     * @param mensaje mensaje que se añadirá a la bitácora
     */
    public static void info(String mensaje) {
        logger.info(mensaje);
    }

    /**
     * Registra un mensaje de advertencia.
     *
     * @param mensaje mensaje que se añadirá a la bitácora
     */
    public static void advertencia(String mensaje) {
        logger.warning(mensaje);
    }

    /**
     * Registra un mensaje de error.
     *
     * @param mensaje mensaje que se añadirá a la bitácora
     */
    public static void error(String mensaje) {
        logger.severe(mensaje);
    }
    
}
