package chat.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ClientHandler implements Runnable {
    private static final int MAX_CLIENTES = 5;

    private final Socket socketCliente;
    private final Map<String, ClientHandler> clientes;
    private String nombreCliente;
    private PrintWriter salida;

    public ClientHandler(Socket socketCliente, Map<String, ClientHandler> clientes) {
        this.socketCliente = socketCliente;
        this.clientes = clientes;
    }

    public void enviar(String texto) {
        salida.println(texto);
    }

    private String intentarRegistrar() {
        synchronized (clientes) {
            if (clientes.size() >= MAX_CLIENTES) {
                return "Servidor lleno";
            }
            if (clientes.putIfAbsent(nombreCliente, this) != null) {
                return "Nombre en uso";
            }
            return null;
        }
    }

    @Override
    public void run() {
        boolean registrado = false;

        try (Socket conexion = socketCliente;
             BufferedReader entrada = new BufferedReader(
                     new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(conexion.getOutputStream(), true, StandardCharsets.UTF_8)) {

            this.salida = out;
            nombreCliente = entrada.readLine();

            if (nombreCliente == null || nombreCliente.isBlank()) {
                System.err.println("Nombre de cliente no válido: " + nombreCliente);
                enviar("ERROR|Nombre vacío");
                return;
            }

            String error = intentarRegistrar();
            if (error != null) {
                System.out.println("Rechazado " + nombreCliente + ": " + error);
                enviar("ERROR|" + error);
                return;
            }

            registrado = true;
            enviar("OK");
            System.out.println("Cliente registrado: " + nombreCliente);

            String mensaje;
            while ((mensaje = entrada.readLine()) != null) {
                System.out.println(nombreCliente + ": " + mensaje);
            }

        } catch (IOException e) {
            System.err.println("Error en la conexión con el cliente: " + e.getMessage());
        } finally {
            if (registrado) {
                clientes.remove(nombreCliente);
                System.out.println("Cliente desconectado: " + nombreCliente);
            }
        }
    }
}