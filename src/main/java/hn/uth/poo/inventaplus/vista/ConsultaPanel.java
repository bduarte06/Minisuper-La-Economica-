package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorVentas;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.ResumenDia;
import hn.uth.poo.inventaplus.modelo.Venta;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

public class ConsultaPanel extends ModuloPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorVentas controlador;

    private final ModeloVentas modeloVentas = new ModeloVentas();
    private final JTable tablaVentas = UIUtil.tabla(modeloVentas);
    private final JLabel resumen = new JLabel(" ");

    private final ModeloProductos modeloBaja = new ModeloProductos();
    private final JTable tablaBaja = UIUtil.tabla(modeloBaja);
    private final JSpinner limite = new JSpinner(new SpinnerNumberModel(5, 0, 9999, 1));

    private final ModeloProductos modeloVencer = new ModeloProductos();
    private final JTable tablaVencer = UIUtil.tabla(modeloVencer);
    private final JSpinner dias = new JSpinner(new SpinnerNumberModel(3, 0, 365, 1));

    private final ModeloProductos modeloVencidos = new ModeloProductos();
    private final JTable tablaVencidos = UIUtil.tabla(modeloVencidos);

    public ConsultaPanel(ControladorVentas controlador) {
        super("Consultas y reportes", "Revise las ventas del dia, la baja existencia y los vencimientos");
        this.controlador = controlador;
        construir();
        actualizarTodo();
    }

    private void construir() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Tema.fuente(Font.BOLD, 12));
        tabs.setBackground(Tema.BLANCO);
        tabs.addTab("Ventas del dia", crearTabVentas());
        tabs.addTab("Baja existencia", crearTabBaja());
        tabs.addTab("Proximos a vencer", crearTabVencer());
        tabs.addTab("Vencidos", crearTabVencidos());
        ponerContenido(tabs);
    }

    private JPanel crearTabVentas() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Tema.BLANCO);
        panel.setBorder(new javax.swing.border.EmptyBorder(10, 10, 10, 10));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        JButton actualizar = UIUtil.botonSecundario("Actualizar");
        actualizar.addActionListener(e -> actualizarVentas());
        acciones.add(actualizar);
        resumen.setFont(Tema.fuente(Font.BOLD, 13));
        resumen.setForeground(Tema.PRIMARIO);
        acciones.add(resumen);

        UIUtil.ajustarAnchos(tablaVentas, 70, 140, 90, 110, 110, 110, 120);
        panel.add(acciones, BorderLayout.NORTH);
        panel.add(UIUtil.scroll(tablaVentas), BorderLayout.CENTER);
        panel.add(crearAviso("El resumen del dia se puede enviar a JSONPlaceholder desde el modulo API REST."),
                BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTabBaja() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Tema.BLANCO);
        panel.setBorder(new javax.swing.border.EmptyBorder(10, 10, 10, 10));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(UIUtil.etiqueta("Mostrar productos con existencia menor o igual a:"));
        acciones.add(limite);
        JButton buscar = UIUtil.botonSecundario("Buscar");
        buscar.addActionListener(e -> actualizarBaja());
        acciones.add(buscar);

        UIUtil.ajustarAnchos(tablaBaja, 100, 260, 90, 120, 120);
        panel.add(acciones, BorderLayout.NORTH);
        panel.add(UIUtil.scroll(tablaBaja), BorderLayout.CENTER);
        panel.add(crearAviso("Sirve para saber que productos hay que pedir al proveedor."), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTabVencer() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Tema.BLANCO);
        panel.setBorder(new javax.swing.border.EmptyBorder(10, 10, 10, 10));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(UIUtil.etiqueta("Mostrar productos que vencen en los proximos (dias):"));
        acciones.add(dias);
        JButton buscar = UIUtil.botonSecundario("Buscar");
        buscar.addActionListener(e -> actualizarVencer());
        acciones.add(buscar);

        UIUtil.ajustarAnchos(tablaVencer, 100, 260, 90, 120, 140);
        panel.add(acciones, BorderLayout.NORTH);
        panel.add(UIUtil.scroll(tablaVencer), BorderLayout.CENTER);
        panel.add(crearAviso("Los perecederos con 3 dias o menos reciben 20% de descuento."), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTabVencidos() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Tema.BLANCO);
        panel.setBorder(new javax.swing.border.EmptyBorder(10, 10, 10, 10));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        JButton buscar = UIUtil.botonSecundario("Actualizar");
        buscar.addActionListener(e -> actualizarVencidos());
        acciones.add(buscar);

        UIUtil.ajustarAnchos(tablaVencidos, 100, 260, 90, 120, 140);
        panel.add(acciones, BorderLayout.NORTH);
        panel.add(UIUtil.scroll(tablaVencidos), BorderLayout.CENTER);
        panel.add(crearAviso("Estos productos no se pueden vender. Retirelos del inventario."), BorderLayout.SOUTH);
        return panel;
    }

    private void actualizarTodo() {
        actualizarVentas();
        actualizarBaja();
        actualizarVencer();
        actualizarVencidos();
    }

    private void actualizarVentas() {
        try {
            modeloVentas.setDatos(controlador.ventasDelDia());
            ResumenDia r = controlador.resumenDelDia();
            resumen.setText("Ventas: " + r.getVentas() + "   |   Unidades: " + r.getUnidades()
                    + "   |   Total: " + UIUtil.moneda(r.getTotal()));
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void actualizarBaja() {
        try {
            int valor = ((Number) limite.getValue()).intValue();
            modeloBaja.setDatos(controlador.productosBajaExistencia(valor));
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void actualizarVencer() {
        try {
            int valor = ((Number) dias.getValue()).intValue();
            modeloVencer.setDatos(controlador.productosProximosAVencer(valor));
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void actualizarVencidos() {
        try {
            modeloVencidos.setDatos(controlador.productosVencidos());
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private static class ModeloVentas extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private final String[] columnas = {"Venta #", "Fecha y hora", "Unidades", "Subtotal", "Descuento", "ISV", "Total"};
        private List<Venta> datos = new ArrayList<>();

        public void setDatos(List<Venta> datos) {
            this.datos = datos == null ? new ArrayList<>() : new ArrayList<>(datos);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return datos.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnas[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Venta venta = datos.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return venta.getNumero();
                case 1:
                    return UIUtil.fechaHora(venta.getFecha());
                case 2:
                    return venta.getUnidades();
                case 3:
                    return UIUtil.moneda(venta.getSubtotal());
                case 4:
                    return UIUtil.moneda(venta.getDescuento());
                case 5:
                    return UIUtil.moneda(venta.getImpuesto());
                case 6:
                    return UIUtil.moneda(venta.getTotal());
                default:
                    return "";
            }
        }
    }

    private static class ModeloProductos extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private final String[] columnas = {"Codigo", "Producto", "Existencia", "Precio final", "Vencimiento"};
        private List<Producto> datos = new ArrayList<>();

        public void setDatos(List<Producto> datos) {
            this.datos = datos == null ? new ArrayList<>() : new ArrayList<>(datos);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return datos.size();
        }

        @Override
        public int getColumnCount() {
            return columnas.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnas[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Producto producto = datos.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return producto.getCodigoBarra();
                case 1:
                    return producto.getNombre();
                case 2:
                    return producto.getExistencia();
                case 3:
                    return UIUtil.moneda(producto.calcularPrecioFinal());
                case 4:
                    String estado = producto.getEstadoVencimiento();
                    return estado.isEmpty() ? "—" : estado;
                default:
                    return "";
            }
        }
    }
}

