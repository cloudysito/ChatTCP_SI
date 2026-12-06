package chat.server;

import chat.security.CriptografiaRSA;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.util.concurrent.ConcurrentHashMap;
import chat.util.Bitacora;
import chat.auth.ServicioUsuarios;

public class ServerMain {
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
