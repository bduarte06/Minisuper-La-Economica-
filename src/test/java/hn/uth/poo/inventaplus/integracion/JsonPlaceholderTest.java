package hn.uth.poo.inventaplus.integracion;

import com.fasterxml.jackson.databind.JsonNode;
import hn.uth.poo.inventaplus.excepciones.ApiException;
import hn.uth.poo.inventaplus.modelo.ResumenDia;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonPlaceholderTest {

    private final ClienteHttp cliente = new ClienteHttp();
    private final JsonPlaceholderCliente jsonPlaceholder = new JsonPlaceholderCliente(cliente);

    @Test
    void creaElJsonDelCierreConTodosLosCampos() throws Exception {
        ResumenDia resumen = new ResumenDia(LocalDate.of(2026, 5, 20), 3, 8,
                150.00, 12.00, 20.70, 158.70);

        String texto = jsonPlaceholder.crearJsonCierre(resumen);
        JsonNode json = cliente.getMapper().readTree(texto);

        assertEquals("2026-05-20", json.get("fecha").asText());
        assertEquals(3, json.get("ventas").asInt());
        assertEquals(8, json.get("unidades").asInt());
        assertEquals(150.00, json.get("subtotal").asDouble(), 0.001);
        assertEquals(158.70, json.get("total").asDouble(), 0.001);
        assertTrue(json.get("title").asText().contains("2026-05-20"));
    }

    @Test
    void exigeElTituloAntesDeEnviar() {
        ApiException error = assertThrows(ApiException.class,
                () -> JsonPlaceholderCliente.validarCampos("", "Contenido", 1));
        assertEquals(ApiException.TipoError.VALIDACION, error.getTipo());
        assertTrue(error.getMessage().contains("title"));
    }

    @Test
    void exigeElContenidoAntesDeEnviar() {
        ApiException error = assertThrows(ApiException.class,
                () -> JsonPlaceholderCliente.validarCampos("Titulo", "  ", 1));
        assertEquals(ApiException.TipoError.VALIDACION, error.getTipo());
        assertTrue(error.getMessage().contains("body"));
    }

    @Test
    void exigeUnUsuarioValido() {
        ApiException error = assertThrows(ApiException.class,
                () -> JsonPlaceholderCliente.validarCampos("Titulo", "Contenido", 0));
        assertEquals(ApiException.TipoError.VALIDACION, error.getTipo());
        assertTrue(error.getMessage().contains("userId"));
    }

    @Test
    void noEnviaUnCierreSinFecha() {
        ApiException error = assertThrows(ApiException.class,
                () -> jsonPlaceholder.publicarCierre(null));
        assertEquals(ApiException.TipoError.VALIDACION, error.getTipo());
    }
}

