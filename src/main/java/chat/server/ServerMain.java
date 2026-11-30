package chat.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerMain {
     public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Esperando clientes en el puerto 5000...");

        while (true) {
            Socket cliente = serverSocket.accept();
            new Thread(new ClientHandler(cliente)).start();
            System.out.println("Cliente conectado: " + cliente.getInetAddress());
        }

    }
}
