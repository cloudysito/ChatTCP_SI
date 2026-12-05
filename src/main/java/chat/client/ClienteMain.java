package chat.client;

import chat.common.Conexion;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class ClienteMain {
    public static void main(String[] args) throws IOException {
        try (Conexion conexion = new Conexion(new Socket("localhost", 5000))) {

            Scanner sc = new Scanner(System.in);
            System.out.print("Escribe tu nombre: ");
            String nombreUsuario = sc.nextLine();
            conexion.enviar(nombreUsuario);

            String respuesta = conexion.leer();
            if (respuesta == null) {
                System.out.println("El servidor cerró la conexión.");
                return;
            }
            if (!respuesta.equals("OK")) {
                System.out.println("No se pudo conectar: " + respuesta.replace("ERROR|", ""));
                return;
            }

            System.out.println("- CHAT TCP -");
            System.out.println("- CLIENTE CONECTADO: " + nombreUsuario + " -");

            Object bloqueoConsola = new Object();
            System.out.println("Conectado. Envía un mensaje:");
            synchronized (bloqueoConsola) {
                System.out.print("Tú > ");
            }

            Thread hiloMensajes = new Thread(() -> {
                try {
                    String mensaje;
                    while ((mensaje = conexion.leer()) != null) {
                        synchronized (bloqueoConsola) {
                            System.out.print("\r\033[2K");
                            System.out.println(mensaje);
                            System.out.print("Tú > ");
                        }
                    }
                } catch (IOException e) {
                    synchronized (bloqueoConsola) {
                        System.out.println();
                        System.out.println("Conexión con el servidor cerrada.");
                    }
                }
            });
            hiloMensajes.start();

            while (sc.hasNextLine()) {
                String texto = sc.nextLine();
                conexion.enviar(texto);
            }
        }
    }
}
