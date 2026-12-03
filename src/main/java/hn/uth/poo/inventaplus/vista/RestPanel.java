package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorRest;
import hn.uth.poo.inventaplus.controlador.ControladorVentas;
import hn.uth.poo.inventaplus.excepciones.ApiException;
import hn.uth.poo.inventaplus.integracion.ProductoExterno;
import hn.uth.poo.inventaplus.integracion.RespuestaHttp;
import hn.uth.poo.inventaplus.modelo.ResumenDia;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;

public class RestPanel extends ModuloPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorRest controladorRest;
    private final ControladorVentas controladorVentas;

    private final JTextField codigo = UIUtil.campo(16);
    private final JLabel resultadoOff = new JLabel("Escriba un codigo y presione Buscar.");
    private final JTextArea bitacora = new JTextArea(14, 50);

    public RestPanel(ControladorRest controladorRest, ControladorVentas controladorVentas) {
        super("API REST", "Consulte Open Food Facts y envie el cierre del dia a JSONPlaceholder");
        this.controladorRest = controladorRest;
        this.controladorVentas = controladorVentas;
        construir();
    }

    private void construir() {
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setOpaque(false);

        JPanel superior = new JPanel(new GridLayout(1, 2, 12, 0));
        superior.setOpaque(false);
        superior.add(crearPanelOpenFoodFacts());
        superior.add(crearPanelJsonPlaceholder());

        bitacora.setEditable(false);
        bitacora.setFont(new Font("Consolas", Font.PLAIN, 12));
        bitacora.setBackground(Tema.BLANCO);
        bitacora.setForeground(Tema.TEXTO);
        JScrollPane scroll = UIUtil.scroll(bitacora);

        JPanel inferior = UIUtil.tarjeta(new BorderLayout(0, 8));
        inferior.add(UIUtil.etiqueta("Respuesta del servidor"), BorderLayout.NORTH);
        inferior.add(scroll, BorderLayout.CENTER);

        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(inferior, BorderLayout.CENTER);
        ponerContenido(contenido);
    }

    private JPanel crearPanelOpenFoodFacts() {
        JPanel panel = UIUtil.tarjeta(new BorderLayout(0, 10));
        panel.add(UIUtil.etiqueta("GET - Open Food Facts"), BorderLayout.NORTH);

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        fila.setOpaque(false);
        fila.add(UIUtil.etiqueta("Codigo de barras:"));
        fila.add(codigo);
        JButton buscar = UIUtil.botonAcento("Buscar");
        buscar.addActionListener(e -> buscarOpenFoodFacts(buscar));
        fila.add(buscar);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(fila, BorderLayout.NORTH);
        resultadoOff.setFont(Tema.fuente(Font.PLAIN, 12));
        resultadoOff.setForeground(Tema.TEXTO);
        centro.add(resultadoOff, BorderLayout.CENTER);
        centro.add(crearAviso("Pruebe con el codigo 737628064502. Si no hay Internet, el sistema lo avisa."),
                BorderLayout.SOUTH);
        panel.add(centro, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelJsonPlaceholder() {
        JPanel panel = UIUtil.tarjeta(new BorderLayout(0, 10));
        panel.add(UIUtil.etiqueta("JSONPlaceholder - POST / PUT / DELETE"), BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(0, 2, 8, 8));
        botones.setOpaque(false);

        JButton cierre = UIUtil.botonPrincipal("Enviar cierre del dia");
        JButton post = UIUtil.botonSecundario("POST de prueba");
        JButton put = UIUtil.botonSecundario("PUT de prueba");
        JButton delete = UIUtil.botonSecundario("DELETE de prueba");
        JButton error = UIUtil.botonPeligro("Probar error HTTP");
        JButton faltantes = UIUtil.botonPeligro("Probar campos faltantes");

        cierre.addActionListener(e -> enviarCierre(cierre));
        post.addActionListener(e -> ejecutar(post, "POST de prueba", () -> controladorRest.postPrueba()));
        put.addActionListener(e -> ejecutar(put, "PUT de prueba", () -> controladorRest.putPrueba()));
        delete.addActionListener(e -> ejecutar(delete, "DELETE de prueba", () -> controladorRest.deletePrueba()));
        error.addActionListener(e -> ejecutar(error, "Error HTTP", () -> controladorRest.probarErrorHttp()));
        faltantes.addActionListener(e -> ejecutar(faltantes, "Campos faltantes", () -> controladorRest.probarCamposFaltantes()));

        botones.add(cierre);
        botones.add(post);
        botones.add(put);
        botones.add(delete);
        botones.add(error);
        botones.add(faltantes);

        panel.add(botones, BorderLayout.CENTER);
        panel.add(crearAviso("JSONPlaceholder no guarda los datos: responde como un servidor real. "
                + "El POST correcto responde HTTP 201."), BorderLayout.SOUTH);
        return panel;
    }

    private void buscarOpenFoodFacts(JButton boton) {
        String codigoTexto = codigo.getText().trim();
        resultadoOff.setForeground(Tema.TEXTO_SUAVE);
        resultadoOff.setText("Consultando Open Food Facts...");
        ejecutar(boton, "GET Open Food Facts",
                () -> controladorRest.buscarEnOpenFoodFacts(codigoTexto),
                this::mostrarProductoExterno);
    }

    private void mostrarProductoExterno(ProductoExterno externo) {
        resultadoOff.setForeground(Tema.PRIMARIO);
        resultadoOff.setText("<html><b>" + externo.getNombre() + "</b><br>"
                + "Marca: " + (externo.getMarca().isEmpty() ? "(sin marca)" : externo.getMarca()) + "<br>"
                + "Cantidad: " + (externo.getCantidad().isEmpty() ? "(sin dato)" : externo.getCantidad()) + "</html>");
        escribir("GET https://world.openfoodfacts.org/api/v2/product/" + externo.getCodigo() + ".json -> OK\n"
                + "Nombre: " + externo.getNombre() + "\n"
                + "Marca: " + externo.getMarca() + "\n"
                + "Cantidad: " + externo.getCantidad());
    }

    private void enviarCierre(JButton boton) {
        try {
            ResumenDia resumen = controladorVentas.resumenDelDia();
            if (resumen.estaVacio()) {
                UIUtil.mostrarAdvertencia(this, "Todavia no hay ventas hoy. Registre una venta antes de enviar el cierre.");
                return;
            }
            escribir("JSON que se enviara:\n" + controladorRest.jsonCierre(resumen));
            ejecutar(boton, "POST cierre del dia", () -> controladorRest.publicarCierre(resumen));
        } catch (RuntimeException e) {
            mostrarErrorApi(e);
        }
    }

    private interface Accion<T> {
        T ejecutar();
    }

    private <T> void ejecutar(JButton boton, String nombre, Accion<T> accion) {
        ejecutar(boton, nombre, accion, valor -> {
            if (valor instanceof RespuestaHttp) {
                RespuestaHttp respuesta = (RespuestaHttp) valor;
                escribir(respuesta.getMetodo() + " " + respuesta.getUrl() + " -> HTTP " + respuesta.getCodigo()
                        + "\n" + respuesta.getCuerpo());
            }
        });
    }

    private <T> void ejecutar(JButton boton, String nombre, Accion<T> accion, java.util.function.Consumer<T> alTerminar) {
        boton.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        escribir("== " + nombre + " ==");
        SwingWorker<T, Void> worker = new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return accion.ejecutar();
            }

            @Override
            protected void done() {
                try {
                    T valor = get();
                    alTerminar.accept(valor);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    escribir("La consulta fue interrumpida.");
                } catch (ExecutionException e) {
                    mostrarErrorApi(e.getCause());
                } finally {
                    boton.setEnabled(true);
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }

    private void mostrarErrorApi(Throwable error) {
        if (error instanceof ApiException) {
            ApiException api = (ApiException) error;
            escribir("ERROR: " + api.getMensajeUsuario() + "\n" + api.getMessage());
            if (api.getTipo() == ApiException.TipoError.VALIDACION) {
                UIUtil.mostrarAdvertencia(this, api.getMensajeUsuario());
            } else {
                UIUtil.mostrarError(this, api.getMensajeUsuario());
            }
        } else {
            escribir("ERROR: " + (error == null ? "desconocido" : error.getMessage()));
            UIUtil.mostrarError(this, "Ocurrio un error al llamar al servidor.");
        }
    }

    private void escribir(String texto) {
        if (texto == null || texto.isEmpty()) {
            return;
        }
        bitacora.append(texto + "\n\n");
        bitacora.setCaretPosition(bitacora.getDocument().getLength());
    }
}

