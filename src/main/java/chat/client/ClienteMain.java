package chat.client;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteMain {
    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket("localhost", 5000);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        )  {
            Scanner sc = new Scanner(System.in);
            System.out.print("> Escribe tu nombre: ");
            String nombreUsuario = sc.toString();

            while (sc.hasNextLine()) {
                System.out.print("> ");
                out.println(sc.nextLine());
            }
        }
    }
}
