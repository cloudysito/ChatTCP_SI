package chat.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private final Socket socketCliente;
    private String nombreCliente;

    public ClientHandler(Socket socketCliente) {
        this.socketCliente = socketCliente;
    }

    @Override
    public void run() {
        try (Socket conexion = socketCliente;
             BufferedReader entrada = new BufferedReader(new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8)))
        {
            String mensaje;
            nombreCliente = entrada.readLine();
            while ((mensaje = entrada.readLine()) != null) {
                System.out.println(nombreCliente + ": " + mensaje);
            }
        } catch (IOException e) {
            System.err.println("Error en la conexión con el cliente: " + e.getMessage());
        }
    }
}
