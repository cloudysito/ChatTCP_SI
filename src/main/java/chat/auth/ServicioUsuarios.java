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

public class ServicioUsuarios {
    private static final String ERROR_AUTENTICACION = "Usuario o clave incorrectos";
    private static final Path ARCHIVO_USUARIOS = Path.of("data", "usuarios.txt");
    private static final int ITERACIONES_MINIMAS = 600_000;
    private static final int ITERACIONES_MAXIMAS = 2_000_000;

    private final Map<String, String> usuarios = new ConcurrentHashMap<>();
    private final GestorContrasenas gestor = new GestorContrasenas();
    private final String hashRelleno;

    public ServicioUsuarios() {
        cargarUsuarios();
        hashRelleno = gestor.hashear("clave-de-relleno-no-utilizable");
    }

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

    public String autenticar(String usuario, String clave) {
        String guardado = usuario == null ? null : usuarios.get(usuario);
        String claveParaVerificar = clave == null ? "" : clave;
        String hashParaVerificar = guardado == null ? hashRelleno : guardado;
        boolean claveCorrecta = gestor.verificar(claveParaVerificar, hashParaVerificar);

        return guardado != null && clave != null && claveCorrecta
                ? null
                : ERROR_AUTENTICACION;
    }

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