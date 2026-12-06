package chat.server;

import java.io.IOException;
import java.net.Socket;
import java.security.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import chat.auth.ServicioUsuarios;
import chat.common.Conexion;
import chat.security.*;

public class ClientHandler implements Runnable {
    private static final int MAX_CLIENTES = 5;
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final ServicioUsuarios servicioUsuarios;
    private final Socket socketCliente;
    private final Map<String, ClientHandler> clientes;
    private final KeyPair clavesServidor;
    private PublicKey clavePublicaCliente;
    private String nombreCliente;
    private Conexion salida;

    public ClientHandler(Socket socketCliente, Map<String, ClientHandler> clientes, ServicioUsuarios servicioUsuarios, KeyPair clavesServidor) {
        this.socketCliente = socketCliente;
        this.clientes = clientes;
        this.servicioUsuarios = servicioUsuarios;
        this.clavesServidor = clavesServidor;
    }

    public void enviarEncriptado(String texto) {
        try {
            salida.enviar(CriptografiaRSA.encriptar(texto, clavePublicaCliente));
        } catch (Exception e) {
            System.err.println("Error al encriptar mensaje para " + nombreCliente + ": " + e.getMessage());
        }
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

        try (Conexion conexionCliente = new Conexion(socketCliente)) {
            this.salida = conexionCliente;

            // Handshake - envío clave pública del servidor y recepción de la del cliente
            salida.enviar(CriptografiaRSA.clavePublicaABase64(clavesServidor.getPublic()));
            String claveClienteB64 = conexionCliente.leer();
            if (claveClienteB64 == null) {
                return;
            }
            this.clavePublicaCliente = CriptografiaRSA.base64AClavePublica(claveClienteB64);

            String lineaEncriptada = conexionCliente.leer();
            if (lineaEncriptada == null) {
                return;
            }
            String linea = CriptografiaRSA.desencriptar(lineaEncriptada, clavesServidor.getPrivate());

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
            salida.enviar("OK");
            System.out.println("Cliente registrado: " + nombreCliente);

            String mensajeEncriptado;
            while ((mensajeEncriptado = conexionCliente.leer()) != null) {
                String mensaje = CriptografiaRSA.desencriptar(mensajeEncriptado, clavesServidor.getPrivate());

                if (mensaje.startsWith("PRIVADO|")) {
                    String[] partesPrivado = mensaje.split("\\|", 3);
                    if (partesPrivado.length != 3) {
                        enviarEncriptado("ERROR|Formato de privado inválido");
                        continue;
                    }

                    String destino = partesPrivado[1];
                    String texto = partesPrivado[2];

                    String errorTextoMsjPrivado = Validador.validarMensaje(texto);
                    if (errorTextoMsjPrivado != null) {
                        enviarEncriptado("ERROR|" + errorTextoMsjPrivado);
                        continue;
                    }

                    ClientHandler handlerDestino = clientes.get(destino);

                    if (handlerDestino == null) {
                        enviarEncriptado("ERROR|Usuario no conectado");
                        continue;
                    }

                    if (handlerDestino == this) {
                        enviarEncriptado("ERROR|No puedes enviarte un privado a ti mismo");
                        continue;
                    }

                    String fechaYHora = FORMATO_FECHA_HORA.format(LocalDateTime.now());
                    String lineaPrivada = "[" + fechaYHora + "] [PRIVADO] " + nombreCliente + " -> " + destino + ": " + texto;

                    System.out.println("Privado de " + nombreCliente + " a " + destino);
                    handlerDestino.enviarEncriptado(lineaPrivada);
                    enviarEncriptado(lineaPrivada);
                    continue;
                }

                String errorMsjPublico = Validador.validarMensaje(mensaje);
                if (errorMsjPublico != null) {
                    enviarEncriptado("ERROR|" + errorMsjPublico);
                    continue;
                }

                String fechaYHora = FORMATO_FECHA_HORA.format(LocalDateTime.now());
                String lineaPublica = "[" + fechaYHora + "] - " + nombreCliente + ": " + mensaje;

                System.out.println(lineaPublica);
                for (ClientHandler cliente : clientes.values()) {
                    cliente.enviarEncriptado(lineaPublica);
                }
            }

        } catch (IOException e) {
            System.err.println(
                    "Error en la conexión con el cliente: " + e.getMessage()
            );
        } catch (Exception e) {
            System.err.println("Error criptográfico con el cliente: " + e.getMessage());
        } finally {
            if (registrado) {
                clientes.remove(nombreCliente);
                System.out.println("Cliente desconectado: " + nombreCliente);
            }
        }
    }
}
