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
 *  Es la que se va a encargar de llevar todo el registro de las 
 * acciones que tenga el servidor y rl clienteHandler, guardando 
 * @author edgar
 */
public class Bitacora {
    private static final Logger logger = Logger.getLogger("chat");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(ZoneId.systemDefault());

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
     * Metodo Donde se Guarda un Mensaje de información
     * @param mensaje mensaje de informacion
     */
    public static void info(String mensaje) {
        logger.info(mensaje);
    }

    /**
     * Metodo Donde se Guarda un Mensaje de advertencia
     * @param mensaje mensaje de alerta
     */
    public static void advertencia(String mensaje) {
        logger.warning(mensaje);
    }

    /**
     * Metodo Donde se Guarda un Mensaje de error
     * @param mensaje mensaje de error
     */
    public static void error(String mensaje) {
        logger.severe(mensaje);
    }
    
}
