# Chat TCP - Seguridad Informática

## Requisitos
- JDK 21 y Maven (o abrir el proyecto en IntelliJ).

## Cómo ejecutarlo
Desde la carpeta del proyecto (ahí se crean `data/` y `logs/`):

    mvn compile
    java -cp target/classes chat.server.ServerMain      (servidor)
    java -cp target/classes chat.client.ClienteMain     (cliente, en otra terminal; hasta 5)

## Uso
- Menú: 1) Registrarme, 2) Iniciar sesión.
- Un texto normal se envía a todos. `/p usuario mensaje` envía un privado.

## Reglas
- Usuario: 3 a 15 letras o números. Contraseña: 8 a 64 caracteres.
- Mensajes: máximo 80 bytes. Máximo 5 clientes conectados.
- Si el cliente no completa el login en 30 segundos, se cierra la conexión.

## Seguridad
- Contraseñas: PBKDF2WithHmacSHA256 con salt aleatorio (600,000 iteraciones), guardadas en `data/usuarios.txt`.
- Cifrado: RSA 2048 (OAEP con SHA-256). Las llaves públicas se intercambian al conectar.
- Validación de usuario y mensajes en el servidor.
- Bitácora en `logs/bitacora.log` (no guarda contraseñas ni mensajes).

## Protocolo
Líneas de texto separadas por `|`: `REGISTRO|usuario|clave`, `LOGIN|usuario|clave`, `PRIVADO|destino|texto`. El servidor responde `OK` o `ERROR|motivo`.

## Documentación
Javadoc en `docs/index.html`.
