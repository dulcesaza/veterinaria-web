package util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import modelo.Usuario;

public class JwtUtil {

    private static final long DURACION = 2 * 60 * 60;
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    private static final Gson gson = new Gson();
    private static final byte[] secreto = cargarSecreto();

    private static byte[] cargarSecreto() {
        Properties props = new Properties();
        try (InputStream in = JwtUtil.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (Exception e) {
            System.out.println("No se pudo leer jwt.secreto: " + e.getMessage());
        }
        String valor = props.getProperty("jwt.secreto");
        if (valor != null && !valor.isBlank()) {
            return valor.getBytes(StandardCharsets.UTF_8);
        }
        byte[] aleatorio = new byte[32];
        new SecureRandom().nextBytes(aleatorio);
        return aleatorio;
    }

    public static String generar(Usuario u) {
        JsonObject header = new JsonObject();
        header.addProperty("alg", "HS256");
        header.addProperty("typ", "JWT");

        JsonObject payload = new JsonObject();
        payload.addProperty("sub", u.getId());
        payload.addProperty("nombre", u.getNombre());
        payload.addProperty("rol", u.getRol());
        payload.addProperty("exp", System.currentTimeMillis() / 1000 + DURACION);

        String contenido = codificar(gson.toJson(header)) + "." + codificar(gson.toJson(payload));
        return contenido + "." + firmar(contenido);
    }

    public static JsonObject validar(String token) {
        if (token == null) {
            return null;
        }
        String[] partes = token.split("\\.");
        if (partes.length != 3) {
            return null;
        }
        String firmaEsperada = firmar(partes[0] + "." + partes[1]);
        boolean firmaOk = MessageDigest.isEqual(
                firmaEsperada.getBytes(StandardCharsets.UTF_8),
                partes[2].getBytes(StandardCharsets.UTF_8));
        if (!firmaOk) {
            return null;
        }
        try {
            String json = new String(DECODER.decode(partes[1]), StandardCharsets.UTF_8);
            JsonObject payload = gson.fromJson(json, JsonObject.class);
            if (payload.get("exp").getAsLong() < System.currentTimeMillis() / 1000) {
                return null;
            }
            return payload;
        } catch (Exception e) {
            return null;
        }
    }

    private static String codificar(String texto) {
        return ENCODER.encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    private static String firmar(String contenido) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto, "HmacSHA256"));
            return ENCODER.encodeToString(mac.doFinal(contenido.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException("Error al firmar el token", e);
        }
    }
}
