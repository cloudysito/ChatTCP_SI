package chat.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Conexion implements AutoCloseable {
    private final Socket socket;
    private final BufferedReader entrada;
    private final PrintWriter salida;

    public Conexion(Socket socket) throws IOException {
        this.socket = socket;
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.salida = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    public String leer() throws IOException {
        return entrada.readLine();
    }

    public void enviar(String texto) {
        salida.println(texto);
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
