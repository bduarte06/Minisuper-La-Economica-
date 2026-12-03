package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.controlador.ControladorRest;
import hn.uth.poo.inventaplus.controlador.EventosApp;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.modelo.Producto;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ProductoPanel extends ModuloPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorInventario controlador;
    private final ControladorRest controladorRest;
    private final ModeloProductos modelo = new ModeloProductos();
    private final JTable tabla = UIUtil.tabla(modelo);
    private final TableRowSorter<ModeloProductos> sorter = new TableRowSorter<>(modelo);
    private final JTextField busqueda = UIUtil.campo(18);
    private final JComboBox<String> filtroTipo = new JComboBox<>(
            new String[]{"Todos", "Gravado", "Exento", "Perecedero"});
    private final JLabel resumen = crearAviso(" ");
    private final Runnable recargarListener = this::cargar;

    public ProductoPanel(ControladorInventario controlador, ControladorRest controladorRest) {
        super("Productos", "Registre productos gravados, exentos y perecederos");
        this.controlador = controlador;
        this.controladorRest = controladorRest;
        construir();
        EventosApp.registrar(recargarListener);
        cargar();
    }

    private void construir() {
        JPanel superior = UIUtil.tarjeta(new BorderLayout(8, 8));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        JButton nuevo = UIUtil.botonPrincipal("Nuevo producto");
        JButton editar = UIUtil.botonSecundario("Editar");
        JButton eliminar = UIUtil.botonPeligro("Eliminar");
        JButton actualizar = UIUtil.botonSecundario("Actualizar");
        nuevo.addActionListener(e -> abrirFormulario(null));
        editar.addActionListener(e -> editar());
        eliminar.addActionListener(e -> eliminar());
        actualizar.addActionListener(e -> cargar());
        botones.add(nuevo);
        botones.add(editar);
        botones.add(eliminar);
        botones.add(actualizar);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(UIUtil.etiqueta("Tipo:"));
        filtros.add(filtroTipo);
        filtros.add(UIUtil.etiqueta("Buscar:"));
        busqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });
        filtros.add(busqueda);

        filtroTipo.addActionListener(e -> filtrar());

        superior.add(botones, BorderLayout.WEST);
        superior.add(filtros, BorderLayout.EAST);
        superior.add(resumen, BorderLayout.SOUTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowSorter(sorter);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editar();
                }
            }
        });
        UIUtil.ajustarAnchos(tabla, 110, 180, 100, 90, 110, 130, 80, 90, 70, 150);

        DefaultTableCellRenderer dinero = new DefaultTableCellRenderer();
        dinero.setHorizontalAlignment(JLabel.RIGHT);
        tabla.getColumnModel().getColumn(6).setCellRenderer(dinero);
        tabla.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.RIGHT);
                setFont(Tema.fuente(Font.BOLD, 12));
                setForeground(Tema.PRIMARIO);
                return c;
            }
        });
        tabla.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.RIGHT);
                if (value instanceof Number) {
                    int existencia = ((Number) value).intValue();
                    if (existencia <= 5) {
                        setForeground(Tema.PELIGRO);
                        setFont(Tema.fuente(Font.BOLD, 12));
                    } else {
                        setForeground(Tema.TEXTO);
                        setFont(Tema.fuente(Font.PLAIN, 12));
                    }
                }
                return c;
            }
        });
        tabla.getColumnModel().getColumn(9).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String texto = value == null ? "" : value.toString();
                if (texto.contains("VENCIDO")) {
                    setForeground(Tema.PELIGRO);
                    setFont(Tema.fuente(Font.BOLD, 12));
                } else if (texto.startsWith("Vence hoy") || texto.startsWith("Vence en")) {
                    setForeground(new Color(0xB9770E));
                    setFont(Tema.fuente(Font.BOLD, 12));
                } else {
                    setForeground(Tema.TEXTO);
                    setFont(Tema.fuente(Font.PLAIN, 12));
                }
                return c;
            }
        });

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(UIUtil.scroll(tabla), BorderLayout.CENTER);
        centro.add(crearAviso("El precio final se calcula automaticamente: gravado 15% ISV; exento sin ISV; perecedero 20% de descuento si faltan 3 dias o menos."), BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setOpaque(false);
        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        ponerContenido(contenido);
    }

    private void cargar() {
        try {
            modelo.setDatos(controlador.listarProductos());
            resumen.setText("Productos registrados: " + modelo.getRowCount()
                    + "   |   Los productos con existencia baja se muestran en rojo.");
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void filtrar() {
        String texto = busqueda.getText().trim();
        String tipo = (String) filtroTipo.getSelectedItem();
        List<RowFilter<Object, Object>> filtros = new ArrayList<>();
        if (!texto.isEmpty()) {
            filtros.add(RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
        }
        if (tipo != null && !"Todos".equals(tipo)) {
            filtros.add(RowFilter.regexFilter("^" + Pattern.quote(tipo) + "$", 3));
        }
        if (filtros.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filtros));
        }
    }

    private void abrirFormulario(Producto producto) {
        Window duenio = javax.swing.SwingUtilities.getWindowAncestor(this);
        ProductoDialog dialogo = new ProductoDialog(duenio, controlador, controladorRest, producto);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            cargar();
            EventosApp.notificarCambio();
        }
    }

    private void editar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            UIUtil.mostrarAdvertencia(this, "Seleccione un producto de la tabla.");
            return;
        }
        Producto producto = modelo.get(tabla.convertRowIndexToModel(fila));
        abrirFormulario(producto);
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            UIUtil.mostrarAdvertencia(this, "Seleccione un producto de la tabla.");
            return;
        }
        Producto producto = modelo.get(tabla.convertRowIndexToModel(fila));
        if (!UIUtil.confirmar(this, "¿Eliminar el producto \"" + producto.getNombre() + "\"?")) {
            return;
        }
        try {
            controlador.eliminarProducto(producto.getId());
            cargar();
            EventosApp.notificarCambio();
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    @Override
    public void removeNotify() {
        EventosApp.quitar(recargarListener);
        super.removeNotify();
    }

    private static class ModeloProductos extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private final String[] columnas = {
            "Codigo", "Producto", "Marca", "Tipo", "Categoria", "Proveedor",
            "Precio", "Precio final", "Existencia", "Vencimiento"
        };
        private List<Producto> datos = new ArrayList<>();

        public void setDatos(List<Producto> datos) {
            this.datos = datos == null ? new ArrayList<>() : new ArrayList<>(datos);
            fireTableDataChanged();
        }

        public Producto get(int fila) {
            return datos.get(fila);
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
                    return producto.getMarca();
                case 3:
                    return producto.getTipo().getEtiqueta();
                case 4:
                    return producto.getCategoria() == null ? "" : producto.getCategoria().getNombre();
                case 5:
                    return producto.getProveedor() == null ? "Sin proveedor" : producto.getProveedor().getNombre();
                case 6:
                    return UIUtil.moneda(producto.getPrecio());
                case 7:
                    return UIUtil.moneda(producto.calcularPrecioFinal());
                case 8:
                    return producto.getExistencia();
                case 9:
                    String estado = producto.getEstadoVencimiento();
                    return estado.isEmpty() ? "—" : estado;
                default:
                    return "";
            }
        }
    }
}

