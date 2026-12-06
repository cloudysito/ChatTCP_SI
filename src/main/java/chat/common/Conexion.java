package chat.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Simplifica la comunicación TCP mediante el envío y la lectura de líneas UTF-8.
 */
public class Conexion implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;

    /** Crea los canales de lectura y escritura para el socket indicado. */
    public Conexion(Socket socket) throws IOException {
        this.socket = socket;
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    /** Lee una línea recibida y devuelve null si el otro extremo cerró la conexión. */
    public String leer() throws IOException {
        return entrada.readLine();
    }

    /** Envía una línea de texto al otro extremo de la conexión. */
    public void enviar(String texto) {
        salida.println(texto);
    }

    /** Cierra el socket y libera los recursos asociados a la conexión. */
    @Override
    public void close() throws IOException {
        socket.close();
    }
}
