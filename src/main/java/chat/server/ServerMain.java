package chat.server;

import chat.security.CriptografiaRSA;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.util.concurrent.ConcurrentHashMap;
import chat.util.Bitacora;
import chat.auth.ServicioUsuarios;

/**
 * Punto de entrada del servidor de chat TCP.
 *
 * Abre el puerto de escucha y crea un manejador para atender cada conexión
 * entrante.
 */
public class ServerMain {
    /**
     * Crea una instancia del punto de entrada del servidor.
     */
    public ServerMain() {
    }

    /**
     * Inicia el servidor y deja un hilo encargado de cada conexión entrante.
     *
     * @param args argumentos de la línea de comandos; no se utilizan
     * @throws IOException si no se puede abrir el puerto o aceptar una conexión
     * @throws Exception si no se pueden generar las claves criptográficas del servidor
     */
    public static void main(String[] args) throws IOException, Exception {
        KeyPair clavesServidor = CriptografiaRSA.generarParClaves();
        ServerSocket serverSocket = new ServerSocket(5000);
        Bitacora.info("Servidor iniciado en el puerto 5000.");
        ConcurrentHashMap<String, ClientHandler> clientesMap = new ConcurrentHashMap<>();
        ServicioUsuarios servicioUsuarios = new ServicioUsuarios();

        while (true) {
            Socket socketCliente = serverSocket.accept();
            new Thread(new ClientHandler(socketCliente, clientesMap, servicioUsuarios, clavesServidor)).start();
            Bitacora.info("Conexión aceptada desde: " + socketCliente.getInetAddress().getHostAddress());
        }

    }
}
