package chat.client;

import chat.security.Validador;
import chat.common.Conexion;
import chat.security.CriptografiaRSA;
import java.io.IOException;
import java.net.Socket;
import java.security.*;
import java.util.Scanner;

/**
 * Punto de entrada del cliente de chat TCP.
 *
 * Establece la conexión con el servidor, permite registrar una cuenta o
 * iniciar sesión y coordina el envío y la recepción de mensajes.
 */
public class ClienteMain {

    /**
     * Crea una instancia del punto de entrada del cliente.
     */
    public ClienteMain() {
    }

    /**
     * Conecta al servidor y coordina la autenticación y el intercambio de mensajes.
     *
     * @param args argumentos de la línea de comandos; no se utilizan
     * @throws Exception si ocurre un error al generar claves, establecer la conexión
     *                   o cifrar y descifrar mensajes
     */
    public static void main(String[] args) throws Exception {
        KeyPair clavesCliente = CriptografiaRSA.generarParClaves();
        try (Conexion conexion = new Conexion(new Socket("localhost", 5000))) {
            
            String claveServidorB64 = conexion.leer();
            if (claveServidorB64 == null) {
                System.out.println("El servidor cerró la conexión.");
                return;
            }
            PublicKey clavePublicaServidor = CriptografiaRSA.base64AClavePublica(claveServidorB64);
            conexion.enviar(CriptografiaRSA.clavePublicaABase64(clavesCliente.getPublic()));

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
            System.out.print("Contraseña: ");
            String contrasena = sc.nextLine();
            conexion.enviar(CriptografiaRSA.encriptar(tipo + "|" + nombreUsuario + "|" + contrasena, clavePublicaServidor));

            String respuesta = conexion.leer();
            if (respuesta == null) {
                System.out.println("El servidor cerró la conexión.");
                return;
            }
            if (!respuesta.equals("OK")) {
                String motivo = respuesta.startsWith("ERROR|") ? respuesta.substring("ERROR|".length()): respuesta;
                System.out.println("No se pudo conectar: " + motivo);
                return;
            }

            System.out.println("- CHAT TCP -");
            System.out.println("- CLIENTE CONECTADO: " + nombreUsuario + " -");
            Object bloqueoConsola = new Object();
            System.out.println("Conectado. Envía un mensaje:");
            synchronized (bloqueoConsola) {
                System.out.print("Tú > ");
            }

            // Un hilo separado el cuál permite recibir mensajes mientras el usuario escribe.
            Thread hiloMensajes = new Thread(() -> {
                try {
                    String mensajeEncriptado;
                    while ((mensajeEncriptado = conexion.leer()) != null) {
                        String mensaje = CriptografiaRSA.desencriptar(mensajeEncriptado, clavesCliente.getPrivate());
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
                } catch (Exception e) {
                    synchronized (bloqueoConsola) {
                        System.out.println();
                        System.out.println("Error al desencriptar mensaje: " + e.getMessage());
                    }
                }
            });
            hiloMensajes.start();

            while (sc.hasNextLine()) { 
                String texto = sc.nextLine();
                if (texto.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > Validador.MAX_BYTES_MENSAJE) {
                    synchronized (bloqueoConsola) {
                        System.out.println("Mensaje demasiado largo (máximo " + Validador.MAX_BYTES_MENSAJE + " bytes para RSA-2048).");
                        System.out.print("Tú > ");
                    }
                    continue;
                }
                if (texto.startsWith("/p ")){
                    // Convierte el comando del usuario al formato privado que espera el servidor para los mensajes privados.
                    String resto = texto.substring(3).trim();
                    int espacio = resto.indexOf(' ');

                    if (espacio == -1) {
                        synchronized (bloqueoConsola) {
                            System.out.print("Tú > ");
                            System.out.println("Formato inválido. Uso: /p <usuario> <mensaje>");
                        }
                        continue;
                    }
                    String usuario = resto.substring(0, espacio);
                    String mensaje = resto.substring(espacio + 1);
                    texto = "PRIVADO|" + usuario + "|" + mensaje;
                }
                conexion.enviar(CriptografiaRSA.encriptar(texto, clavePublicaServidor));
            }
        }
    }
}
