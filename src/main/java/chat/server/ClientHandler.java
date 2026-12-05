package chat.server;

import java.io.IOException;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import chat.auth.ServicioUsuarios;
import chat.common.Conexion;
import chat.security.Validador;

public class ClientHandler implements Runnable {
    private static final int MAX_CLIENTES = 5;
    private final ServicioUsuarios servicioUsuarios;
    private final Socket socketCliente;
    private final Map<String, ClientHandler> clientes;
    private String nombreCliente;
    private Conexion salida;

    DateTimeFormatter formatoFechaHoraMsj = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public ClientHandler(Socket socketCliente, Map<String, ClientHandler> clientes, ServicioUsuarios servicioUsuarios) {
        this.socketCliente = socketCliente;
        this.clientes = clientes;
        this.servicioUsuarios = servicioUsuarios;
    }

    public void enviar(String texto) {
        salida.enviar(texto);
    }

    private String intentarRegistrar() {
        synchronized (clientes) {
            if (clientes.containsKey(nombreCliente)) {
                return "Usuario ya conectado";
            }
            if (clientes.size() >= MAX_CLIENTES) {
                return "Servidor lleno";
            }
            clientes.put(nombreCliente, this);
            return null;
        }
    }

    @Override
    public void run() {
        boolean registrado = false;

        try (Conexion socketClienteConexion = new Conexion(socketCliente)) {

            this.salida = socketClienteConexion;
            String linea = socketClienteConexion.leer();
            if (linea == null) {
                return;
            }

            String[] partes = linea.split("\\|", 3);
            if (partes.length != 3) {
                enviar("ERROR|Formato inválido");
                return;
            }

            String tipo = partes[0];
            String usuario = partes[1];
            String clave = partes[2];

            String errorValidacion = Validador.validarNombre(usuario);
            if (errorValidacion != null) {
                enviar("ERROR|" + errorValidacion);
                return;
            }

            String error;
            if ("REGISTRO".equals(tipo)) {
                error = servicioUsuarios.registrar(usuario, clave);
            } else if ("LOGIN".equals(tipo)) {
                error = servicioUsuarios.autenticar(usuario, clave);
            } else {
                enviar("ERROR|Tipo desconocido");
                return;
            }

            if (error != null) {
                enviar("ERROR|" + error);
                return;
            }

            nombreCliente = usuario;
            error = intentarRegistrar();
            if (error != null) {
                enviar("ERROR|" + error);
                return;
            }

            registrado = true;
            enviar("OK");
            System.out.println("Cliente registrado: " + nombreCliente);

            String mensaje;
            while ((mensaje = socketClienteConexion.leer()) != null) {
                String fechaYHora = formatoFechaHoraMsj.format(LocalDateTime.now());
                System.out.println("[" + fechaYHora + "] - " + nombreCliente + ": " + mensaje);
                for (ClientHandler cliente : clientes.values()) {
                    cliente.enviar("[" + fechaYHora + "] - " + nombreCliente + ": " + mensaje);
                }
            }

        } catch (IOException e) {
            System.err.println("Error en la conexión con el cliente: " + e.getMessage());
        } finally {
            if (registrado) {
                clientes.remove(nombreCliente);
                System.out.println("Cliente desconectado: " + nombreCliente);
            }
        }
    }
}
