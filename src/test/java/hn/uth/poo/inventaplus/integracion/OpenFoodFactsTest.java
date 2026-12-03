package hn.uth.poo.inventaplus.integracion;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import hn.uth.poo.inventaplus.excepciones.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OpenFoodFactsTest {

    private final ClienteHttp cliente = new ClienteHttp();
    private final OpenFoodFactsCliente openFoodFacts = new OpenFoodFactsCliente(cliente);

    private JsonNode leer(String texto) throws Exception {
        return new ObjectMapper().readTree(texto);
    }

    @Test
    void convierteUnaRespuestaCorrecta() throws Exception {
        String json = "{\"status\":1,\"product\":{"
                + "\"product_name\":\"Nutella\","
                + "\"product_name_es\":\"Crema de avellanas\","
                + "\"brands\":\"Ferrero,Nutella\","
                + "\"quantity\":\"350 g\"}}";

        ProductoExterno producto = openFoodFacts.convertir(leer(json), "3017620422003");

        assertEquals("Crema de avellanas", producto.getNombre());
        assertEquals("Ferrero", producto.getMarca());
        assertEquals("350 g", producto.getCantidad());
        assertEquals("3017620422003", producto.getCodigo());
    }

    @Test
    void usaElNombreGenericoSiNoHayNombreEnEspanol() throws Exception {
        String json = "{\"status\":1,\"product\":{\"product_name\":\"Water\",\"brands\":\"Clara\"}}";
        ProductoExterno producto = openFoodFacts.convertir(leer(json), "12345678");
        assertEquals("Water", producto.getNombre());
    }

    @Test
    void avisaCuandoElProductoNoExiste() throws Exception {
        ApiException error = assertThrows(ApiException.class,
                () -> openFoodFacts.convertir(leer("{\"status\":0}"), "99999999"));
        assertEquals(ApiException.TipoError.NO_ENCONTRADO, error.getTipo());
    }

    @Test
    void avisaCuandoElProductoNoTraeNombre() throws Exception {
        String json = "{\"status\":1,\"product\":{\"brands\":\"Sin Nombre\"}}";
        ApiException error = assertThrows(ApiException.class,
                () -> openFoodFacts.convertir(leer(json), "12345678"));
        assertEquals(ApiException.TipoError.VALIDACION, error.getTipo());
    }

    @Test
    void detectaUnJsonInvalido() {
        ApiException error = assertThrows(ApiException.class,
                () -> cliente.parsear("esto no es json"));
        assertEquals(ApiException.TipoError.JSON_INVALIDO, error.getTipo());
    }

    @Test
    void validaElCodigoAntesDeLlamarAlServidor() {
        ApiException error = assertThrows(ApiException.class,
                () -> openFoodFacts.buscarPorCodigo("abc"));
        assertEquals(ApiException.TipoError.VALIDACION, error.getTipo());
    }
}

