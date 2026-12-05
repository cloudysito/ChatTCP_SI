package chat.server;

import chat.security.CriptografiaRSA;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ServerMain {

    public static void main(String[] args) throws IOException, Exception {
        KeyPair clavesServidor = CriptografiaRSA.generarParClaves(); // Cambio cifrado-mensajes
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Esperando clientes en el puerto 5000...");
        ConcurrentHashMap<String, ClientHandler> clientesMap = new ConcurrentHashMap<>();

        while (true) {
            Socket socketCliente = serverSocket.accept();
            new Thread(new ClientHandler(socketCliente, clientesMap, clavesServidor)).start(); // Cambio cifrado-mensajes (clavesServidor))
            System.out.println("Cliente conectado: " + socketCliente.getInetAddress());
        }

    }
}
