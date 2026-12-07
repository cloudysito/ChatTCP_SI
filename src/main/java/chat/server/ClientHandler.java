package chat.server;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.security.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import chat.util.Bitacora;
import chat.auth.ServicioUsuarios;
import chat.common.Conexion;
import chat.security.*;

/**
 * Atiende la conexión de un cliente, procesa su autenticación
 * y gestiona los mensajes públicos y privados.
 */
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

    /**
     * Prepara el manejo de una conexión con los servicios compartidos del servidor.
     *
     * @param socketCliente socket asociado al cliente
     * @param clientes mapa compartido de los clientes conectados
     * @param servicioUsuarios servicio usado para registrar y autenticar cuentas
     * @param clavesServidor par de claves utilizado por el servidor
     */
    public ClientHandler(Socket socketCliente, Map<String, ClientHandler> clientes, ServicioUsuarios servicioUsuarios, KeyPair clavesServidor) {
        this.socketCliente = socketCliente;
        this.clientes = clientes;
        this.servicioUsuarios = servicioUsuarios;
        this.clavesServidor = clavesServidor;
    }

    /**
     * Cifra un mensaje con la clave pública del cliente y se lo envía.
     *
     * @param texto mensaje que se cifrará y enviará
     */
    public void enviarEncriptado(String texto) {
        try {
            salida.enviar(CriptografiaRSA.encriptar(texto, clavePublicaCliente));
        } catch (Exception e) {
            Bitacora.error("Error al encriptar mensaje para " + nombreCliente + ": " + e.getMessage());
        }
    }

    /**
     * Envía texto sin cifrar, usado para respuestas iniciales del protocolo.
     *
     * @param mensaje texto que se enviará
     */
    public void enviar(String mensaje) {
        salida.enviar(mensaje);
    }

    /**
     * Registra al usuario conectado si no está repetido y hay espacio disponible.
     *
     * @return {@code null} si se registró; de lo contrario, el motivo por el que se rechazó
     */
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

    /**
     * Obtiene la dirección IP del cliente conectado.
     *
     * @return dirección IP del socket del cliente
     */
    private String ip() {
        String ip = socketCliente.getInetAddress().getHostAddress();
        return ip;
    }

    /**
     * Ejecuta la autenticación y atiende los mensajes de esta conexión hasta que se cierre.
     */
    @Override
    public void run() {
        boolean registrado = false;

        try (Conexion conexionCliente = new Conexion(socketCliente)) {
            socketCliente.setSoTimeout(30_000);
            this.salida = conexionCliente;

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
                Bitacora.advertencia("Solicitud invalida desde: " + ip());
                enviar("ERROR|Formato inválido");
                return;
            }

            String tipo = partes[0];
            String usuario = partes[1];
            String clave = partes[2];

            String errorValidacion = Validador.validarNombre(usuario);
            if (errorValidacion != null) {
                Bitacora.advertencia("Nombre invalido desde: " + ip());
                enviar("ERROR|" + errorValidacion);
                return;
            }

            String error;
            if ("REGISTRO".equals(tipo)) {
                error = servicioUsuarios.registrar(usuario, clave);
            } else if ("LOGIN".equals(tipo)) {
                error = servicioUsuarios.autenticar(usuario, clave);
            } else {
                Bitacora.advertencia("Tipo desconocido desde: " + ip());
                enviar("ERROR|Tipo desconocido");
                return;
            }

            if (error != null) {
                Bitacora.advertencia(tipo + " fallido: " + usuario + " (" + ip() + ") " + error);
                enviar("ERROR|" + error);
                return;
            }

            nombreCliente = usuario;
            error = intentarRegistrar();
            if (error != null) {
                Bitacora.advertencia("Rechazado: " + usuario + " (" + ip() + ") " + error);
                enviar("ERROR|" + error);
                return;
            }

            registrado = true;
            salida.enviar("OK");
            socketCliente.setSoTimeout(0);
            Bitacora.info(tipo + " exitoso: " + nombreCliente + " (" + ip() + ")");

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

                    Bitacora.info("Privado de " + nombreCliente + " a " + destino);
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

                Bitacora.info("Mensaje público de " + nombreCliente);
                for (ClientHandler cliente : clientes.values()) {
                    cliente.enviarEncriptado(lineaPublica);
                }
            }

        } catch (SocketTimeoutException e) {
            Bitacora.advertencia("Tiempo de espera agotado desde: " + "(" + ip() + ")");
        } catch (IOException e) {
            Bitacora.error("Error en la conexión con el cliente: " + e.getMessage() + " (" + ip() + ")");
        } catch (Exception e) {
            Bitacora.error("Error criptográfico con el cliente: " + e.getMessage() + " (" + ip() + ")");
        } finally {
            if (registrado) {
                clientes.remove(nombreCliente);
                Bitacora.info("Cliente desconectado: " + nombreCliente);
            }
        }
    }
}
