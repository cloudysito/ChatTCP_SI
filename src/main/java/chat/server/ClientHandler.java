package chat.server;

import java.io.IOException;
import java.net.Socket;
import java.security.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import chat.common.Conexion;
import chat.security.*;

public class ClientHandler implements Runnable {
    private static final int MAX_CLIENTES = 5;

    private final Socket socketCliente;
    private final Map<String, ClientHandler> clientes;
    private final KeyPair clavesServidor;
    private PublicKey clavePublicaCliente;
    private String nombreCliente;
    private Conexion salida;

    DateTimeFormatter formatoFechaHoraMsj = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public ClientHandler(Socket socketCliente, Map<String, ClientHandler> clientes, KeyPair clavesServidor) {
        this.socketCliente = socketCliente;
        this.clientes = clientes;
        this.clavesServidor = clavesServidor;
    }

    public void enviarEncriptado(String texto) {
        try {
            salida.enviar(CriptografiaRSA.encriptar(texto, clavePublicaCliente));
        } catch (Exception e) {
            System.err.println("Error al encriptar mensaje para " + nombreCliente + ": " + e.getMessage());
        }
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

        try (Conexion socketClienteConexion = new Conexion(socketCliente)) {
            this.salida = socketClienteConexion;

            // Handshake - Envío clave pública del servidor y recibir la del cliente
            salida.enviar(CriptografiaRSA.clavePublicaABase64(clavesServidor.getPublic()));
            String claveClienteB64 = socketClienteConexion.leer();
            if (claveClienteB64 == null) return;
            this.clavePublicaCliente = CriptografiaRSA.base64AClavePublica(claveClienteB64);

            // Lectura y deseencriptado de nombre de usuario
            String nombreEncriptado = socketClienteConexion.leer();
            if (nombreEncriptado == null) return;
            nombreCliente = CriptografiaRSA.desencriptar(nombreEncriptado, clavesServidor.getPrivate());

            String errorValidacion = Validador.validarNombre(nombreCliente);
            if (errorValidacion != null) {
                System.err.println("Nombre de cliente no válido: " + nombreCliente);
                salida.enviar("ERROR|" + errorValidacion);
                return;
            }

            String error = intentarRegistrar();
            if (error != null) {
                System.out.println("Rechazado " + nombreCliente + ": " + error);
                salida.enviar("ERROR|" + error);
                return;
            }

            registrado = true;
            salida.enviar("OK");
            System.out.println("Cliente registrado: " + nombreCliente);

            // Cambio para cifrado-mensajes
            String mensajeEncriptado;
            while ((mensajeEncriptado = socketClienteConexion.leer()) != null) {
                String mensaje = CriptografiaRSA.desencriptar(mensajeEncriptado, clavesServidor.getPrivate());
                String fechaYHora = formatoFechaHoraMsj.format(LocalDateTime.now());
                String formateado = "[" + fechaYHora + "] - " + nombreCliente + ": " + mensaje;
                System.out.println(formateado);

                for (ClientHandler cliente : clientes.values()) {
                    cliente.enviarEncriptado(formateado);
                }
            }

        } catch (IOException e) {
            System.err.println("Error en la conexión con el cliente: " + e.getMessage());
        } catch (Exception e) { // Cambio para cifrado-mensajes
            System.err.println("Error criptográfico con el cliente: " + e.getMessage());
        } finally {
            if (registrado) {
                clientes.remove(nombreCliente);
                System.out.println("Cliente desconectado: " + nombreCliente);
            }
        }
    }
}
