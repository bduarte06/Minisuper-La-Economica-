package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.controlador.EventosApp;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.modelo.Categoria;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CategoriaPanel extends ModuloPanel {

    private static final long serialVersionUID = 1L;

    private final ControladorInventario controlador;
    private final ModeloCategorias modelo = new ModeloCategorias();
    private final JTable tabla = UIUtil.tabla(modelo);
    private final TableRowSorter<ModeloCategorias> sorter = new TableRowSorter<>(modelo);
    private final JTextField busqueda = UIUtil.campo(18);
    private final JLabel resumen = crearAviso(" ");
    private final Runnable recargarListener = this::cargar;

    public CategoriaPanel(ControladorInventario controlador) {
        super("Categorias", "Cree, edite y elimine las categorias del minisuper");
        this.controlador = controlador;
        construir();
        EventosApp.registrar(recargarListener);
        cargar();
    }

    private void construir() {
        JPanel superior = UIUtil.tarjeta(new BorderLayout(8, 8));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        JButton nuevo = UIUtil.botonPrincipal("Nueva categoria");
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

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtro.setOpaque(false);
        filtro.add(UIUtil.etiqueta("Buscar:"));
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
        filtro.add(busqueda);

        superior.add(botones, BorderLayout.WEST);
        superior.add(filtro, BorderLayout.EAST);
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
        UIUtil.ajustarAnchos(tabla, 60, 220, 420);

        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(UIUtil.scroll(tabla), BorderLayout.CENTER);
        centro.add(crearAviso("Doble clic sobre una fila para editarla."), BorderLayout.SOUTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setOpaque(false);
        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        ponerContenido(contenido);
    }

    private void cargar() {
        try {
            modelo.setDatos(controlador.listarCategorias());
            resumen.setText("Categorias registradas: " + modelo.getRowCount()
                    + "   |   Los productos se organizan por categoria.");
        } catch (InventaPlusException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void filtrar() {
        String texto = busqueda.getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
        }
    }

    private void abrirFormulario(Categoria categoria) {
        Window duenio = javax.swing.SwingUtilities.getWindowAncestor(this);
        CategoriaDialog dialogo = new CategoriaDialog(duenio, controlador, categoria);
        dialogo.setVisible(true);
        if (dialogo.isGuardado()) {
            cargar();
            EventosApp.notificarCambio();
        }
    }

    private void editar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            UIUtil.mostrarAdvertencia(this, "Seleccione una categoria de la tabla.");
            return;
        }
        Categoria categoria = modelo.get(tabla.convertRowIndexToModel(fila));
        abrirFormulario(categoria);
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            UIUtil.mostrarAdvertencia(this, "Seleccione una categoria de la tabla.");
            return;
        }
        Categoria categoria = modelo.get(tabla.convertRowIndexToModel(fila));
        if (!UIUtil.confirmar(this, "¿Eliminar la categoria \"" + categoria.getNombre() + "\"?")) {
            return;
        }
        try {
            controlador.eliminarCategoria(categoria.getId());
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

    private static class ModeloCategorias extends AbstractTableModel {

        private static final long serialVersionUID = 1L;
        private final String[] columnas = {"ID", "Nombre", "Descripcion"};
        private List<Categoria> datos = new ArrayList<>();

        public void setDatos(List<Categoria> datos) {
            this.datos = datos == null ? new ArrayList<>() : new ArrayList<>(datos);
            fireTableDataChanged();
        }

        public Categoria get(int fila) {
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
            Categoria categoria = datos.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return categoria.getId();
                case 1:
                    return categoria.getNombre();
                case 2:
                    return categoria.getDescripcion();
                default:
                    return "";
            }
        }
    }
}

