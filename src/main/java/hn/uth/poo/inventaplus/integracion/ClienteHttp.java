package hn.uth.poo.inventaplus.integracion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import hn.uth.poo.inventaplus.excepciones.ApiException;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class ClienteHttp {

    private static final Duration TIEMPO_CONEXION = Duration.ofSeconds(8);
    private static final Duration TIEMPO_RESPUESTA = Duration.ofSeconds(12);
    private static final String USER_AGENT = "InventaPlus/1.0 (proyecto academico UTH)";

    private final HttpClient cliente;
    private final ObjectMapper mapper;

    public ClienteHttp() {
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(TIEMPO_CONEXION)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        this.mapper = new ObjectMapper();
    }

    public ObjectMapper getMapper() {
        return mapper;
    }

    public JsonNode obtenerJson(String url) {
        HttpResponse<String> respuesta = enviar("GET", url, null);
        validarCodigo(respuesta);
        return parsear(respuesta.body());
    }

    public RespuestaHttp enviarJson(String metodo, String url, JsonNode cuerpo) {
        String texto;
        try {
            texto = cuerpo == null ? null : mapper.writeValueAsString(cuerpo);
        } catch (JsonProcessingException e) {
            throw new ApiException(ApiException.TipoError.JSON_INVALIDO,
                    "No se pudo preparar el JSON que se va a enviar.");
        }
        HttpResponse<String> respuesta = enviar(metodo, url, texto);
        validarCodigo(respuesta);
        return new RespuestaHttp(metodo, url, respuesta.statusCode(), respuesta.body());
    }

    public String aJsonBonito(JsonNode nodo) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(nodo);
        } catch (JsonProcessingException e) {
            throw new ApiException(ApiException.TipoError.JSON_INVALIDO,
                    "No se pudo mostrar el JSON.");
        }
    }

    public JsonNode parsear(String texto) {
        try {
            return mapper.readTree(texto);
        } catch (JsonProcessingException e) {
            throw new ApiException(ApiException.TipoError.JSON_INVALIDO,
                    "La respuesta del servidor no es un JSON valido.");
        }
    }

    private HttpResponse<String> enviar(String metodo, String url, String cuerpoJson) {
        HttpRequest.Builder constructor = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(TIEMPO_RESPUESTA)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT);

        if (cuerpoJson == null) {
            constructor.method(metodo, HttpRequest.BodyPublishers.noBody());
        } else {
            constructor.header("Content-Type", "application/json; charset=UTF-8");
            constructor.method(metodo, HttpRequest.BodyPublishers.ofString(cuerpoJson, StandardCharsets.UTF_8));
        }

        try {
            return cliente.send(constructor.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (HttpTimeoutException e) {
            throw new ApiException(ApiException.TipoError.TIEMPO_AGOTADO,
                    "El servidor no respondio a tiempo.");
        } catch (ConnectException e) {
            throw new ApiException(ApiException.TipoError.SIN_CONEXION,
                    "No se pudo conectar con el servidor.");
        } catch (IOException e) {
            throw new ApiException(ApiException.TipoError.SIN_CONEXION,
                    "No hay conexion a Internet o el servidor no responde.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(ApiException.TipoError.SIN_CONEXION,
                    "La consulta fue interrumpida.");
        }
    }

    private void validarCodigo(HttpResponse<String> respuesta) {
        int codigo = respuesta.statusCode();
        if (codigo >= 200 && codigo < 300) {
            return;
        }
        String detalle = respuesta.body() == null ? "" : respuesta.body().trim();
        if (detalle.length() > 300) {
            detalle = detalle.substring(0, 300) + "...";
        }
        String mensaje = "El servidor respondio HTTP " + codigo + ". " + detalle;
        throw new ApiException(ApiException.TipoError.HTTP, codigo, mensaje);
    }
}

