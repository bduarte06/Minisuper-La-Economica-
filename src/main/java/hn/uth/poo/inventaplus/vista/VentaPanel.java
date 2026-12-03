package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorVentas;
import hn.uth.poo.inventaplus.controlador.EventosApp;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.modelo.DetalleVenta;
import hn.uth.poo.inventaplus.modelo.Facturable;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.Venta;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class VentaPanel extends ModuloPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorVentas controlador;
    private final JComboBox<Producto> productos = new JComboBox<>();
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final ModeloCarrito modelo = new ModeloCarrito();
    private final JTable tabla = UIUtil.tabla(modelo);
    private final JLabel subtotal = new JLabel("L 0.00");
    private final JLabel descuento = new JLabel("L 0.00");
    private final JLabel impuesto = new JLabel("L 0.00");
    private final JLabel total = new JLabel("L 0.00");
    private final JLabel aviso = crearAviso("Seleccione un producto, escriba la cantidad y presione Agregar.");

    public VentaPanel(ControladorVentas controlador) {
        super("Nueva venta", "Agregue varios productos; el sistema calcula ISV, descuento y total");
        this.controlador = controlador;
        construir();
        cargarProductos();
        actualizarTotales();
    }

    private void construir() {
        JPanel superior = UIUtil.tarjeta(new GridLayout(1, 1));
        JPanel linea = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        linea.setOpaque(false);
        productos.setPreferredSize(new java.awt.Dimension(340, 30));
        linea.add(UIUtil.etiqueta("Producto:"));
        linea.add(productos);
        linea.add(UIUtil.etiqueta("Cantidad:"));
        linea.add(cantidad);
        JButton agregar = UIUtil.botonPrincipal("Agregar al carrito");
        JButton quitar = UIUtil.botonSecundario("Quitar");
        JButton vaciar = UIUtil.botonPeligro("Vaciar carrito");
        agregar.addActionListener(e -> agregarAlCarrito());
        quitar.addActionListener(e -> quitarDelCarrito());
        vaciar.addActionListener(e -> vaciarCarrito());
        linea.add(agregar);
        linea.add(quitar);
        linea.add(vaciar);
        superior.add(linea);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIUtil.ajustarAnchos(tabla, 90, 260, 90, 110, 100, 110, 110, 110);

        JPanel panelTotales = UIUtil.tarjeta(new GridLayout(4, 2, 10, 4));
        panelTotales.add(UIUtil.etiqueta("Subtotal"));
        panelTotales.add(valor(subtotal));
        panelTotales.add(UIUtil.etiqueta("Descuento"));
        panelTotales.add(valor(descuento));
        panelTotales.add(UIUtil.etiqueta("ISV (15%)"));
        panelTotales.add(valor(impuesto));
        panelTotales.add(UIUtil.etiqueta("TOTAL A PAGAR"));
        panelTotales.add(valor(total));

        JPanel panelAccion = new JPanel(new BorderLayout(0, 10));
        panelAccion.setOpaque(false);
        JButton cobrar = UIUtil.botonPrincipal("Registrar venta");
        cobrar.addActionListener(e -> registrarVenta());
        panelAccion.add(cobrar, BorderLayout.NORTH);
        panelAccion.add(panelTotales, BorderLayout.CENTER);
        panelAccion.add(crearAviso("La venta descuenta la existencia. Si un producto esta vencido, no se puede vender."),
                BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout(12, 10));
        centro.setOpaque(false);
        centro.add(UIUtil.scroll(tabla), BorderLayout.CENTER);
        centro.add(panelAccion, BorderLayout.EAST);

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setOpaque(false);
        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(aviso, BorderLayout.SOUTH);
        ponerContenido(contenido);
    }

    private JLabel valor(JLabel etiqueta) {
        etiqueta.setFont(Tema.fuente(Font.BOLD, 15));
        etiqueta.setForeground(Tema.PRIMARIO);
        etiqueta.setHorizontalAlignment(JLabel.RIGHT);
        return etiqueta;
    }

    private void cargarProductos() {
        try {
            productos.removeAllItems();
            for (Producto p : controlador.listarProductos()) {
                productos.addItem(p);
            }
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void agregarAlCarrito() {
        Producto producto = (Producto) productos.getSelectedItem();
        if (producto == null) {
            UIUtil.mostrarAdvertencia(this, "No hay productos registrados.");
            return;
        }
        int unidades = ((Number) cantidad.getValue()).intValue();
        if (unidades <= 0) {
            UIUtil.mostrarAdvertencia(this, "La cantidad debe ser mayor que cero.");
            return;
        }
        if (producto.estaVencido()) {
            UIUtil.mostrarError(this, "El producto " + producto.getNombre()
                    + " esta vencido y no se puede vender.");
            return;
        }
        int yaEnCarrito = modelo.cantidadDe(producto.getId());
        if (producto.getExistencia() < yaEnCarrito + unidades) {
            UIUtil.mostrarAdvertencia(this, "No hay existencia suficiente de " + producto.getNombre()
                    + ".\nDisponible: " + producto.getExistencia() + ", en el carrito: " + yaEnCarrito + ".");
            return;
        }
        modelo.agregar(producto, unidades);
        actualizarTotales();
        aviso.setText("Agregado: " + producto.getNombre() + " x " + unidades);
        cantidad.setValue(1);
    }

    private void quitarDelCarrito() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            UIUtil.mostrarAdvertencia(this, "Seleccione una linea del carrito.");
            return;
        }
        modelo.quitar(tabla.convertRowIndexToModel(fila));
        actualizarTotales();
    }

    private void vaciarCarrito() {
        modelo.vaciar();
        actualizarTotales();
        aviso.setText("Carrito vacio.");
    }

    private void actualizarTotales() {
        double sumaSubtotal = 0;
        double sumaDescuento = 0;
        double sumaImpuesto = 0;
        double sumaTotal = 0;
        for (LineaCarrito linea : modelo.getLineas()) {
            sumaSubtotal += linea.subtotal();
            sumaDescuento += linea.descuento();
            sumaImpuesto += linea.impuesto();
            sumaTotal += linea.total();
        }
        subtotal.setText(UIUtil.moneda(sumaSubtotal));
        descuento.setText(UIUtil.moneda(sumaDescuento));
        impuesto.setText(UIUtil.moneda(sumaImpuesto));
        total.setText(UIUtil.moneda(sumaTotal));
    }

    private void registrarVenta() {
        if (modelo.getRowCount() == 0) {
            UIUtil.mostrarAdvertencia(this, "Agregue al menos un producto a la venta.");
            return;
        }
        if (!UIUtil.confirmar(this, "¿Registrar la venta por " + total.getText() + "?")) {
            return;
        }
        try {
            List<DetalleVenta> detalles = new ArrayList<>();
            for (LineaCarrito linea : modelo.getLineas()) {
                detalles.add(new DetalleVenta(linea.producto, linea.cantidad));
            }
            Venta venta = controlador.registrarVenta(detalles);
            UIUtil.mostrarInfo(this, "Venta #" + venta.getNumero() + " registrada.\n"
                    + "Subtotal: " + UIUtil.moneda(venta.getSubtotal()) + "\n"
                    + "Descuento: " + UIUtil.moneda(venta.getDescuento()) + "\n"
                    + "ISV: " + UIUtil.moneda(venta.getImpuesto()) + "\n"
                    + "Total: " + UIUtil.moneda(venta.getTotal()));
            modelo.vaciar();
            actualizarTotales();
            aviso.setText("Venta #" + venta.getNumero() + " guardada correctamente.");
            cargarProductos();
            EventosApp.notificarCambio();
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private static class LineaCarrito {

        private final Producto producto;
        private int cantidad;

        LineaCarrito(Producto producto, int cantidad) {
            this.producto = producto;
            this.cantidad = cantidad;
        }

        void sumar(int unidades) {
            this.cantidad += unidades;
        }

        double subtotal() {
            return producto.getPrecio() * cantidad;
        }

        double descuento() {
            Facturable facturable = producto;
            return facturable.calcularDescuento() * cantidad;
        }

        double impuesto() {
            Facturable facturable = producto;
            return facturable.calcularImpuesto() * cantidad;
        }

        double total() {
            Facturable facturable = producto;
            return facturable.calcularPrecioFinal() * cantidad;
        }
    }

    private static class ModeloCarrito extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private final String[] columnas = {
            "Codigo", "Producto", "Cantidad", "Precio base", "Precio final", "Descuento", "ISV", "Total"
        };
        private final List<LineaCarrito> lineas = new ArrayList<>();

        public void agregar(Producto producto, int cantidad) {
            for (LineaCarrito linea : lineas) {
                if (linea.producto.getId() == producto.getId()) {
                    linea.sumar(cantidad);
                    fireTableDataChanged();
                    return;
                }
            }
            lineas.add(new LineaCarrito(producto, cantidad));
            fireTableDataChanged();
        }

        public int cantidadDe(int productoId) {
            for (LineaCarrito linea : lineas) {
                if (linea.producto.getId() == productoId) {
                    return linea.cantidad;
                }
            }
            return 0;
        }

        public void quitar(int fila) {
            if (fila >= 0 && fila < lineas.size()) {
                lineas.remove(fila);
                fireTableDataChanged();
            }
        }

        public void vaciar() {
            lineas.clear();
            fireTableDataChanged();
        }

        public List<LineaCarrito> getLineas() {
            return lineas;
        }

        @Override
        public int getRowCount() {
            return lineas.size();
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
            LineaCarrito linea = lineas.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return linea.producto.getCodigoBarra();
                case 1:
                    return linea.producto.getNombre();
                case 2:
                    return linea.cantidad;
                case 3:
                    return UIUtil.moneda(linea.producto.getPrecio());
                case 4:
                    return UIUtil.moneda(linea.producto.calcularPrecioFinal());
                case 5:
                    return UIUtil.moneda(linea.descuento());
                case 6:
                    return UIUtil.moneda(linea.impuesto());
                case 7:
                    return UIUtil.moneda(linea.total());
                default:
                    return "";
            }
        }
    }
}

