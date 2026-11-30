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
            System.out.print("> ");
            Scanner sc = new Scanner(System.in);
            while (sc.hasNextLine()) {
                System.out.print("> ");
                out.println(sc.nextLine());
            }
        }
    }
}
