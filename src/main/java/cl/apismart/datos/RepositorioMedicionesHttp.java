package cl.apismart.datos;

import cl.apismart.modelo.Medicion;
import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Consume la API de Flask y convierte JSON en objetos del modelo. */
public final class RepositorioMedicionesHttp implements RepositorioMediciones {
    private final String urlServidor;
    private final HttpClient cliente;

    public RepositorioMedicionesHttp(String urlServidor) {
        this.urlServidor = urlServidor.replaceAll("/+$", "");
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3)).build();
    }

    @Override
    public List<Medicion> consultar(String colmenaId, int limite)
            throws IOException, InterruptedException {
        if (limite < 1 || limite > 200) {
            throw new IllegalArgumentException("El límite debe ser de 1 a 200");
        }
        String url = urlServidor + "/mediciones?colmena_id="
                + URLEncoder.encode(colmenaId, StandardCharsets.UTF_8)
                + "&limite=" + limite;

        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .GET().build();

        HttpResponse<String> respuesta = cliente.send(
                peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (respuesta.statusCode() != 200) {
            throw new IOException("El servidor respondió HTTP " + respuesta.statusCode());
        }
        return convertirJson(respuesta.body());
    }

    private List<Medicion> convertirJson(String contenido) throws IOException {
        try {
            JsonArray registros = JsonParser.parseString(contenido).getAsJsonArray();
            List<Medicion> mediciones = new ArrayList<>();
            for (JsonElement elemento : registros) {
                JsonObject registro = elemento.getAsJsonObject();
                mediciones.add(new Medicion(
                        registro.get("colmena_id").getAsString(),
                        OffsetDateTime.parse(registro.get("fecha_hora").getAsString()).toInstant(),
                        obtenerNumero(registro, "temperatura"),
                        obtenerNumero(registro, "humedad"),
                        obtenerNumero(registro, "luminosidad"),
                        obtenerNumero(registro, "sonido_rms")));
            }
            // La API devuelve las más nuevas primero; los gráficos requieren orden temporal.
            mediciones.sort(Comparator.comparing(Medicion::getFechaHora));
            return List.copyOf(mediciones);
        } catch (RuntimeException e) {
            throw new IOException("La API devolvió un JSON no válido", e);
        }
    }

    private Double obtenerNumero(JsonObject registro, String clave) {
        JsonElement dato = registro.get(clave);
        if (dato == null || dato.isJsonNull()) return null;
        if (!dato.isJsonPrimitive() || !dato.getAsJsonPrimitive().isNumber()) {
            throw new JsonParseException("Campo numérico inválido: " + clave);
        }
        double valor = dato.getAsDouble();
        return Double.isFinite(valor) ? valor : null;
    }
}
