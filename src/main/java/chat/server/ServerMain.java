package chat.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import chat.auth.ServicioUsuarios;

public class ServerMain {
     public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Esperando clientes en el puerto 5000...");
        ConcurrentHashMap<String, ClientHandler> clientesMap = new ConcurrentHashMap<>();
        ServicioUsuarios servicioUsuarios = new ServicioUsuarios();

        
        while (true) {
            Socket socketCliente = serverSocket.accept();
            new Thread(new ClientHandler(socketCliente, clientesMap, servicioUsuarios)).start();
            System.out.println("Cliente conectado: " + socketCliente.getInetAddress());
        }

    }
}
