package hn.uth.poo.inventaplus.controlador;

import hn.uth.poo.inventaplus.integracion.JsonPlaceholderCliente;
import hn.uth.poo.inventaplus.integracion.OpenFoodFactsCliente;
import hn.uth.poo.inventaplus.integracion.ProductoExterno;
import hn.uth.poo.inventaplus.integracion.RespuestaHttp;
import hn.uth.poo.inventaplus.modelo.ResumenDia;

public class ControladorRest {

    private final OpenFoodFactsCliente openFoodFacts;
    private final JsonPlaceholderCliente jsonPlaceholder;

    public ControladorRest(OpenFoodFactsCliente openFoodFacts, JsonPlaceholderCliente jsonPlaceholder) {
        this.openFoodFacts = openFoodFacts;
        this.jsonPlaceholder = jsonPlaceholder;
    }

    public ProductoExterno buscarEnOpenFoodFacts(String codigo) {
        return openFoodFacts.buscarPorCodigo(codigo);
    }

    public String jsonCierre(ResumenDia resumen) {
        return jsonPlaceholder.crearJsonCierre(resumen);
    }

    public RespuestaHttp publicarCierre(ResumenDia resumen) {
        return jsonPlaceholder.publicarCierre(resumen);
    }

    public RespuestaHttp postPrueba() {
        return jsonPlaceholder.postPrueba("Prueba de InventaPlus",
                "Este es un POST de prueba del cierre de ventas.", 1);
    }

    public RespuestaHttp putPrueba() {
        return jsonPlaceholder.putPrueba(1, "Cierre corregido",
                "Este es un PUT de prueba de InventaPlus.", 1);
    }

    public RespuestaHttp deletePrueba() {
        return jsonPlaceholder.deletePrueba(1);
    }

    public RespuestaHttp probarErrorHttp() {
        return jsonPlaceholder.probarErrorHttp();
    }

    public RespuestaHttp probarCamposFaltantes() {
        return jsonPlaceholder.probarCamposFaltantes();
    }
}

