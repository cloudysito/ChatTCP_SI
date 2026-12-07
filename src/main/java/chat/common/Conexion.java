package chat.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Proporciona operaciones de lectura y escritura de líneas UTF-8 sobre un socket TCP.
 *
 * También administra el cierre del socket y de los recursos asociados.
 */
public class Conexion implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;

    /**
     * Crea los canales de lectura y escritura para el socket indicado.
     *
     * @param socket socket TCP que utilizará la conexión
     * @throws IOException si no es posible abrir los canales del socket
     */
    public Conexion(Socket socket) throws IOException {
        this.socket = socket;
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    /**
     * Lee una línea recibida.
     *
     * @return la línea recibida, o {@code null} si el otro extremo cerró la conexión
     * @throws IOException si ocurre un error durante la lectura
     */
    public String leer() throws IOException {
        return entrada.readLine();
    }

    /**
     * Envía una línea de texto al otro extremo de la conexión.
     *
     * @param texto texto que se enviará como una línea
     */
    public void enviar(String texto) {
        salida.println(texto);
    }

    /**
     * Cierra el socket y libera los recursos asociados a la conexión.
     *
     * @throws IOException si ocurre un error al cerrar el socket
     */
    @Override
    public void close() throws IOException {
        socket.close();
    }
}
