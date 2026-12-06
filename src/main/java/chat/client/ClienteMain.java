package chat.client;

import bitacora.BitacoraDAO;
import static bitacora.BitacoraDAO.getIntancia;
import chat.common.Conexion;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class ClienteMain {
    public static void main(String[] args) throws IOException {
        try (Conexion conexion = new Conexion(new Socket("localhost", 5000))) {
            BitacoraDAO bt=new BitacoraDAO(); 
            getIntancia();
            Scanner sc = new Scanner(System.in);
            System.out.println("1) Registrarme");
            System.out.println("2) Iniciar sesión");
            System.out.print("Opción: ");
            String opcion = sc.nextLine().trim();

            String tipo;
            if ("1".equals(opcion)) {
                tipo = "REGISTRO";
            } else if ("2".equals(opcion)) {
                tipo = "LOGIN";
            } else {
                System.out.println("Opción inválida.");
                return;
            }

            System.out.print("Usuario: ");
            String nombreUsuario = sc.nextLine();
            System.out.print("Clave: ");
            String clave = sc.nextLine();
            conexion.enviar(tipo + "|" + nombreUsuario + "|" + clave);

            String respuesta = conexion.leer();
            if (respuesta == null) {
                System.out.println("El servidor cerró la conexión.");
                return;
            }
            if (!respuesta.equals("OK")) {
                String motivo = respuesta.startsWith("ERROR|")
                        ? respuesta.substring("ERROR|".length())
                        : respuesta;
                bt.crear("Intento_Conextarse", nombreUsuario);
                System.out.println("No se pudo conectar: " + motivo);
                return;
            }

            System.out.println("- CHAT TCP -");
            System.out.println("- CLIENTE CONECTADO: " + nombreUsuario + " -");
            bt.crear("Se_Conecto", nombreUsuario);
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
                            bt.crear("Mando_Mensaje", nombreUsuario);
                            System.out.print("Tú > ");
                        }
                    }
                } catch (IOException e) {
                    synchronized (bloqueoConsola) {
                        System.out.println();
                        bt.crear("Se_Desconecto", nombreUsuario);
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
