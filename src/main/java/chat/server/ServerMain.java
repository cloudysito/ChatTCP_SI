package chat.server;

import bitacora.BitacoraDAO;
import static bitacora.BitacoraDAO.getIntancia;
import chat.security.CriptografiaRSA;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import chat.auth.ServicioUsuarios;

public class ServerMain {

    public static void main(String[] args) throws IOException, Exception {
        KeyPair clavesServidor = CriptografiaRSA.generarParClaves(); // Cambio cifrado-mensajes
        ServerSocket serverSocket = new ServerSocket(5000);
        BitacoraDAO bt=new BitacoraDAO(); 
        getIntancia();
        bt.crear("Se_Inicio_Servidor", "Servidor");
        System.out.println("Esperando clientes en el puerto 5000...");
        ConcurrentHashMap<String, ClientHandler> clientesMap = new ConcurrentHashMap<>();
        ServicioUsuarios servicioUsuarios = new ServicioUsuarios();

        
        while (true) {
            Socket socketCliente = serverSocket.accept();
            new Thread(new ClientHandler(socketCliente, clientesMap, servicioUsuarios, clavesServidor)).start();
            System.out.println("Cliente conectado: " + socketCliente.getInetAddress());
            bt.crear("Se_Conecto_un_Usuasio", "Servidor");
        }

    }
}
