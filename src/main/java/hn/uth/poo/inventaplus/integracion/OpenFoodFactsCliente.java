package hn.uth.poo.inventaplus.integracion;

import com.fasterxml.jackson.databind.JsonNode;

import hn.uth.poo.inventaplus.excepciones.ApiException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class OpenFoodFactsCliente {

    private static final String BASE = "https://world.openfoodfacts.org/api/v2/product/";
    private static final String CAMPOS = "product_name,product_name_es,brands,generic_name,quantity";

    private final ClienteHttp cliente;

    public OpenFoodFactsCliente(ClienteHttp cliente) {
        this.cliente = cliente;
    }

    public ProductoExterno buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "Escriba el codigo de barras antes de consultar.");
        }
        String codigoLimpio = codigo.trim();
        if (!codigoLimpio.matches("\\d{8,14}")) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "El codigo de barras debe tener entre 8 y 14 digitos.");
        }

        String codigoUrl = URLEncoder.encode(codigoLimpio, StandardCharsets.UTF_8);
        String url = BASE + codigoUrl + ".json?fields=" + CAMPOS;
        try {
            JsonNode raiz = cliente.obtenerJson(url);
            return convertir(raiz, codigoLimpio);
        } catch (ApiException e) {
            if (e.getTipo() == ApiException.TipoError.HTTP && e.getCodigoHttp() == 404) {
                throw new ApiException(ApiException.TipoError.NO_ENCONTRADO, 404,
                        "Open Food Facts no tiene el codigo " + codigoLimpio + ".");
            }
            throw e;
        }
    }

    public ProductoExterno convertir(JsonNode raiz, String codigo) {
        if (raiz == null || raiz.isMissingNode()) {
            throw new ApiException(ApiException.TipoError.JSON_INVALIDO,
                    "La respuesta de Open Food Facts esta vacia.");
        }
        int estado = raiz.path("status").asInt(0);
        JsonNode producto = raiz.path("product");
        if (estado != 1 || producto.isMissingNode() || producto.isNull()) {
            throw new ApiException(ApiException.TipoError.NO_ENCONTRADO, 200,
                    "No se encontro el producto " + codigo + " en Open Food Facts.");
        }

        String nombre = primerTexto(producto, "product_name_es", "product_name", "generic_name");
        if (nombre.isEmpty()) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "Open Food Facts encontro el codigo, pero no trajo el nombre. Escribalo a mano.");
        }
        String marcas = texto(producto, "brands");
        String marca = primeraMarca(marcas);
        String cantidad = texto(producto, "quantity");
        return new ProductoExterno(codigo, nombre, marca, cantidad);
    }

    private String primerTexto(JsonNode nodo, String... campos) {
        for (String campo : campos) {
            String valor = texto(nodo, campo);
            if (!valor.isEmpty()) {
                return valor;
            }
        }
        return "";
    }

    private String texto(JsonNode nodo, String campo) {
        JsonNode valor = nodo.get(campo);
        return valor == null || valor.isNull() ? "" : valor.asText("").trim();
    }

    private String primeraMarca(String marcas) {
        if (marcas == null || marcas.trim().isEmpty()) {
            return "";
        }
        String primera = marcas.split(",")[0].trim();
        return primera;
    }
}

