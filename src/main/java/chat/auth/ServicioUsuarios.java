package chat.auth;

import chat.security.GestorContrasenas;
import chat.security.Validador;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestiona el registro y la autenticación de las cuentas del chat.
 *
 * Valida los datos de las cuentas, almacena las contraseñas mediante
 * {@link chat.security.GestorContrasenas} y carga los usuarios persistidos
 * en {@code data/usuarios.txt}.
 */
public class ServicioUsuarios {
    private static final String ERROR_AUTENTICACION = "Usuario o clave incorrectos";
    private static final Path ARCHIVO_USUARIOS = Path.of("data", "usuarios.txt");
    private static final int ITERACIONES_MINIMAS = 600_000;
    private static final int ITERACIONES_MAXIMAS = 2_000_000;

    private final Map<String, String> usuarios = new ConcurrentHashMap<>();
    private final GestorContrasenas gestor = new GestorContrasenas();
    private final String hashRelleno;

    /**
     * Crea el servicio y carga las cuentas guardadas.
     *
     * @throws UncheckedIOException si no es posible leer o preparar el archivo de usuarios
     */
    public ServicioUsuarios() {
        cargarUsuarios();
        hashRelleno = gestor.hashear("clave-de-relleno-no-utilizable");
    }

    /**
     * Valida y registra una cuenta nueva, guardando el hash de su contraseña.
     *
     * @param usuario nombre de usuario que se desea registrar
     * @param clave contraseña de la cuenta
     * @return {@code null} si el registro tuvo éxito; de lo contrario, el motivo del rechazo
     */
    public synchronized String registrar(String usuario, String clave) {
        String errorNombre = Validador.validarNombre(usuario);
        if (errorNombre != null) {
            return errorNombre;
        }
        if (clave == null || clave.length() < 8 || clave.length() > 64) {
            return "La clave debe tener entre 8 y 64 caracteres.";
        }
        if (usuarios.containsKey(usuario)) {
            return "El usuario ya existe.";
        }

        String guardado = gestor.hashear(clave);
        String linea = usuario + ":" + guardado + System.lineSeparator();
        try {
            Files.createDirectories(ARCHIVO_USUARIOS.getParent());
            Files.writeString(ARCHIVO_USUARIOS, linea, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            return "No se pudo guardar el usuario.";
        }

        usuarios.put(usuario, guardado);
        return null;
    }

    /**
     * Comprueba las credenciales de una cuenta existente.
     *
     * @param usuario nombre de la cuenta
     * @param clave contraseña que se desea comprobar
     * @return {@code null} si las credenciales son válidas; de lo contrario, un mensaje de error
     */
    public String autenticar(String usuario, String clave) {
        String guardado = usuario == null ? null : usuarios.get(usuario);
        String claveParaVerificar = clave == null ? "" : clave;
        String hashParaVerificar = guardado == null ? hashRelleno : guardado;
        boolean claveCorrecta = gestor.verificar(claveParaVerificar, hashParaVerificar);

        return guardado != null && clave != null && claveCorrecta
                ? null
                : ERROR_AUTENTICACION;
    }

    /**
     * Lee del archivo las cuentas con nombre y hash válidos.
     *
     * @throws UncheckedIOException si no es posible preparar o leer el archivo de usuarios
     */
    private void cargarUsuarios() {
        try {
            Files.createDirectories(ARCHIVO_USUARIOS.getParent());
            if (!Files.exists(ARCHIVO_USUARIOS)) {
                return;
            }

            for (String linea : Files.readAllLines(ARCHIVO_USUARIOS, StandardCharsets.UTF_8)) {
                String[] partes = linea.split(":", 2);
                if (partes.length != 2
                        || Validador.validarNombre(partes[0]) != null
                        || !formatoHashValido(partes[1])) {
                    continue;
                }
                usuarios.putIfAbsent(partes[0], partes[1]);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo cargar data/usuarios.txt", e);
        }
    }

    /**
     * Comprueba la estructura y los tamaños de los componentes de un hash almacenado.
     *
     * @param guardado representación del hash con iteraciones, sal y valor codificados en Base64
     * @return {@code true} si la representación cumple el formato esperado
     */
    private boolean formatoHashValido(String guardado) {
        String[] partes = guardado.split(":", 3);
        if (partes.length != 3) {
            return false;
        }

        try {
            int iteraciones = Integer.parseInt(partes[0]);
            byte[] sal = Base64.getDecoder().decode(partes[1]);
            byte[] hash = Base64.getDecoder().decode(partes[2]);
            return iteraciones >= ITERACIONES_MINIMAS
                    && iteraciones <= ITERACIONES_MAXIMAS
                    && sal.length == 16
                    && hash.length == 32;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}