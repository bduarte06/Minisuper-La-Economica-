package hn.uth.poo.inventaplus.integracion;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import hn.uth.poo.inventaplus.excepciones.ApiException;
import hn.uth.poo.inventaplus.modelo.ResumenDia;

public class JsonPlaceholderCliente {

    private static final String BASE = "https://jsonplaceholder.typicode.com";
    private static final String POSTS = BASE + "/posts";

    private final ClienteHttp cliente;

    public JsonPlaceholderCliente(ClienteHttp cliente) {
        this.cliente = cliente;
    }

    public RespuestaHttp publicarCierre(ResumenDia resumen) {
        if (resumen == null || resumen.getFecha() == null) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "No hay resumen del dia para publicar.");
        }
        ObjectNode cuerpo = crearCierreJson(resumen);
        return cliente.enviarJson("POST", POSTS, cuerpo);
    }

    public String crearJsonCierre(ResumenDia resumen) {
        return cliente.aJsonBonito(crearCierreJson(resumen));
    }

    private ObjectNode crearCierreJson(ResumenDia resumen) {
        ObjectMapper mapper = cliente.getMapper();
        ObjectNode cuerpo = mapper.createObjectNode();
        cuerpo.put("title", "Cierre del dia " + resumen.getFecha());
        cuerpo.put("body", "Resumen de ventas de Minisuper La Economica");
        cuerpo.put("userId", 1);
        cuerpo.put("sucursal", "Minisuper La Economica");
        cuerpo.put("fecha", resumen.getFecha().toString());
        cuerpo.put("ventas", resumen.getVentas());
        cuerpo.put("unidades", resumen.getUnidades());
        cuerpo.put("subtotal", resumen.getSubtotal());
        cuerpo.put("descuento", resumen.getDescuento());
        cuerpo.put("impuesto", resumen.getImpuesto());
        cuerpo.put("total", resumen.getTotal());
        return cuerpo;
    }

    public RespuestaHttp postPrueba(String titulo, String contenido, int usuarioId) {
        validarCampos(titulo, contenido, usuarioId);
        ObjectNode cuerpo = cliente.getMapper().createObjectNode();
        cuerpo.put("title", titulo.trim());
        cuerpo.put("body", contenido.trim());
        cuerpo.put("userId", usuarioId);
        return cliente.enviarJson("POST", POSTS, cuerpo);
    }

    public RespuestaHttp putPrueba(int id, String titulo, String contenido, int usuarioId) {
        if (id <= 0) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "El id del post para PUT debe ser mayor que cero.");
        }
        validarCampos(titulo, contenido, usuarioId);
        ObjectNode cuerpo = cliente.getMapper().createObjectNode();
        cuerpo.put("id", id);
        cuerpo.put("title", titulo.trim());
        cuerpo.put("body", contenido.trim());
        cuerpo.put("userId", usuarioId);
        return cliente.enviarJson("PUT", POSTS + "/" + id, cuerpo);
    }

    public RespuestaHttp deletePrueba(int id) {
        if (id <= 0) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "El id del post para DELETE debe ser mayor que cero.");
        }
        return cliente.enviarJson("DELETE", POSTS + "/" + id, null);
    }

    public RespuestaHttp probarErrorHttp() {
        int idInexistente = 999999;
        ObjectNode cuerpo = cliente.getMapper().createObjectNode();
        cuerpo.put("id", idInexistente);
        cuerpo.put("title", "Prueba de error HTTP");
        cuerpo.put("body", "Este post no existe en JSONPlaceholder");
        cuerpo.put("userId", 1);
        return cliente.enviarJson("PUT", POSTS + "/" + idInexistente, cuerpo);
    }

    public RespuestaHttp probarCamposFaltantes() {
        return postPrueba("", "", 1);
    }

    public static void validarCampos(String titulo, String contenido, int usuarioId) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "Falta el campo title. No se envio nada al servidor.");
        }
        if (contenido == null || contenido.trim().isEmpty()) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "Falta el campo body. No se envio nada al servidor.");
        }
        if (usuarioId <= 0) {
            throw new ApiException(ApiException.TipoError.VALIDACION,
                    "El campo userId debe ser mayor que cero.");
        }
    }
}

