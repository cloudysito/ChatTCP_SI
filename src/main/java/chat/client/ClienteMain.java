package chat.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteMain {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("localhost", 5000);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            Scanner sc = new Scanner(System.in);
            System.out.print("Escribe tu nombre: ");
            out.println(sc.nextLine());

            String respuesta = in.readLine();
            if (respuesta == null) {
                System.out.println("El servidor cerró la conexión.");
                return;
            }
            if (!respuesta.equals("OK")) {
                System.out.println("No se pudo conectar: " + respuesta.replace("ERROR|", ""));
                return;
            }

            System.out.println("Conectado. Envía un mensaje: ");
            System.out.print("> ");
            while (sc.hasNextLine()) {
                out.println(sc.nextLine());
                System.out.print("> ");
            }
        }
    }
}