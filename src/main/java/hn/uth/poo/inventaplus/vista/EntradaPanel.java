package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.controlador.EventosApp;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.modelo.EntradaInventario;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.Proveedor;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class EntradaPanel extends ModuloPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorInventario controlador;
    private final JComboBox<Producto> producto = new JComboBox<>();
    private final JComboBox<Proveedor> proveedor = new JComboBox<>();
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
    private final JTextField costo = UIUtil.campo(12);
    private final JSpinner fecha = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JLabel aviso = crearAviso(" ");
    private final ModeloEntradas modelo = new ModeloEntradas();
    private final JTable tabla = UIUtil.tabla(modelo);

    public EntradaPanel(ControladorInventario controlador) {
        super("Entrada de mercaderia", "Registre la compra al proveedor y aumente la existencia");
        this.controlador = controlador;
        construir();
        cargarCombos();
        cargarTabla();
    }

    private void construir() {
        JPanel formulario = UIUtil.tarjeta(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        producto.setPreferredSize(new java.awt.Dimension(320, 30));
        proveedor.setPreferredSize(new java.awt.Dimension(260, 30));

        int fila = 0;
        agregar(formulario, gbc, fila, 0, "Producto *", producto);
        agregar(formulario, gbc, fila++, 2, "Proveedor *", proveedor);
        agregar(formulario, gbc, fila, 0, "Cantidad *", cantidad);
        agregar(formulario, gbc, fila++, 2, "Costo unitario (L) *", costo);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(fecha, "dd/MM/yyyy");
        fecha.setEditor(editor);
        agregar(formulario, gbc, fila++, 0, "Fecha de la entrada", fecha);

        JButton registrar = UIUtil.botonPrincipal("Registrar entrada");
        JButton limpiar = UIUtil.botonSecundario("Limpiar");
        registrar.addActionListener(e -> registrar());
        limpiar.addActionListener(e -> limpiar());

        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 4;
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(registrar);
        botones.add(limpiar);
        formulario.add(botones, gbc);

        gbc.gridy = fila + 1;
        formulario.add(aviso, gbc);

        JPanel inferior = new JPanel(new BorderLayout(0, 8));
        inferior.setOpaque(false);
        inferior.add(UIUtil.etiqueta("Ultimas entradas registradas"), BorderLayout.NORTH);
        inferior.add(UIUtil.scroll(tabla), BorderLayout.CENTER);
        inferior.add(crearAviso("Cada entrada suma unidades a la existencia del producto."), BorderLayout.SOUTH);
        UIUtil.ajustarAnchos(tabla, 60, 280, 220, 90, 130, 110);

        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setOpaque(false);
        contenido.add(formulario, BorderLayout.NORTH);
        contenido.add(inferior, BorderLayout.CENTER);
        ponerContenido(contenido);
    }

    private void agregar(JPanel panel, GridBagConstraints gbc, int fila, int columna, String texto, java.awt.Component campo) {
        gbc.gridx = columna;
        gbc.gridy = fila;
        gbc.gridwidth = 1;
        panel.add(UIUtil.etiqueta(texto), gbc);
        gbc.gridx = columna + 1;
        panel.add(campo, gbc);
    }

    private void cargarCombos() {
        try {
            producto.removeAllItems();
            for (Producto p : controlador.listarProductos()) {
                producto.addItem(p);
            }
            proveedor.removeAllItems();
            for (Proveedor p : controlador.listarProveedores()) {
                proveedor.addItem(p);
            }
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            modelo.setDatos(controlador.listarEntradas());
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void registrar() {
        try {
            Producto productoSeleccionado = (Producto) producto.getSelectedItem();
            Proveedor proveedorSeleccionado = (Proveedor) proveedor.getSelectedItem();
            if (productoSeleccionado == null || proveedorSeleccionado == null) {
                UIUtil.mostrarAdvertencia(this, "Seleccione un producto y un proveedor.");
                return;
            }
            int unidades = ((Number) cantidad.getValue()).intValue();
            double costoNumero = UIUtil.parsearNumero(costo.getText());
            LocalDate fechaEntrada = UIUtil.aFecha((Date) fecha.getValue());

            int nuevaExistencia = controlador.registrarEntrada(productoSeleccionado.getId(),
                    proveedorSeleccionado.getId(), unidades, costoNumero, fechaEntrada);

            aviso.setText("Entrada guardada. " + productoSeleccionado.getNombre()
                    + " ahora tiene " + nuevaExistencia + " unidades.");
            UIUtil.mostrarInfo(this, "Se registraron " + unidades + " unidades de "
                    + productoSeleccionado.getNombre() + ".\nExistencia actual: " + nuevaExistencia + ".");
            limpiar();
            cargarTabla();
            cargarCombos();
            EventosApp.notificarCambio();
        } catch (NumberFormatException e) {
            UIUtil.mostrarError(this, "Escriba un costo valido. Ejemplo: 22.50");
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void limpiar() {
        cantidad.setValue(1);
        costo.setText("");
        fecha.setValue(new Date());
    }

    private static class ModeloEntradas extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private final String[] columnas = {"ID", "Producto", "Proveedor", "Cantidad", "Costo unitario", "Fecha"};
        private List<EntradaInventario> datos = new ArrayList<>();

        public void setDatos(List<EntradaInventario> datos) {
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
            EntradaInventario entrada = datos.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return entrada.getId();
                case 1:
                    return entrada.getProducto().getNombre();
                case 2:
                    return entrada.getProveedor().getNombre();
                case 3:
                    return entrada.getCantidad();
                case 4:
                    return UIUtil.moneda(entrada.getCostoUnitario());
                case 5:
                    return UIUtil.fecha(entrada.getFecha());
                default:
                    return "";
            }
        }
    }

}

