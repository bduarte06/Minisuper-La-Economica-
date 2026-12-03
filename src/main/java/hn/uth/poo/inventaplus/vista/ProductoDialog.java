package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.controlador.ControladorRest;
import hn.uth.poo.inventaplus.excepciones.ApiException;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.integracion.ProductoExterno;
import hn.uth.poo.inventaplus.modelo.Categoria;
import hn.uth.poo.inventaplus.modelo.Facturable;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.Proveedor;
import hn.uth.poo.inventaplus.modelo.TipoProducto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.ExecutionException;

public class ProductoDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ControladorInventario controlador;
    private final ControladorRest controladorRest;
    private final Producto productoOriginal;

    private final JTextField codigo = UIUtil.campo(20);
    private final JTextField nombre = UIUtil.campo(24);
    private final JTextField marca = UIUtil.campo(24);
    private final JComboBox<TipoProducto> tipo = new JComboBox<>(TipoProducto.values());
    private final JComboBox<Categoria> categoria = new JComboBox<>();
    private final JComboBox<Proveedor> proveedor = new JComboBox<>();
    private final JTextField precio = UIUtil.campo(14);
    private final JSpinner existencia = new JSpinner(new SpinnerNumberModel(0, 0, 999999, 1));
    private final JSpinner vencimiento = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JLabel vistaPrevia = new JLabel("Precio final: --");
    private final JLabel estadoRest = new JLabel(" ");
    private final JButton buscarRest = UIUtil.botonAcento("Buscar en Open Food Facts");
    private boolean guardado;

    public ProductoDialog(Window duenio, ControladorInventario controlador,
            ControladorRest controladorRest, Producto producto) {
        super(duenio, producto == null ? "Nuevo producto" : "Editar producto", ModalityType.APPLICATION_MODAL);
        this.controlador = controlador;
        this.controladorRest = controladorRest;
        this.productoOriginal = producto;
        construir();
        cargarCombos();
        llenarFormulario();
        conectarEventos();
        actualizarVistaPrevia();
    }

    private void construir() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Tema.BLANCO);
        formulario.setBorder(new EmptyBorder(14, 18, 8, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int fila = 0;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Codigo de barras *"), gbc);
        gbc.gridx = 1;
        JPanel panelCodigo = new JPanel(new BorderLayout(8, 0));
        panelCodigo.setOpaque(false);
        panelCodigo.add(codigo, BorderLayout.CENTER);
        panelCodigo.add(buscarRest, BorderLayout.EAST);
        formulario.add(panelCodigo, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Nombre *"), gbc);
        gbc.gridx = 1;
        formulario.add(nombre, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Marca"), gbc);
        gbc.gridx = 1;
        formulario.add(marca, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Tipo *"), gbc);
        gbc.gridx = 1;
        formulario.add(tipo, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Categoria *"), gbc);
        gbc.gridx = 1;
        formulario.add(categoria, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Proveedor"), gbc);
        gbc.gridx = 1;
        formulario.add(proveedor, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Precio base (L) *"), gbc);
        gbc.gridx = 1;
        formulario.add(precio, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Existencia *"), gbc);
        gbc.gridx = 1;
        formulario.add(existencia, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        formulario.add(UIUtil.etiqueta("Fecha de vencimiento"), gbc);
        gbc.gridx = 1;
        JSpinner.DateEditor editor = new JSpinner.DateEditor(vencimiento, "dd/MM/yyyy");
        vencimiento.setEditor(editor);
        formulario.add(vencimiento, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        vistaPrevia.setFont(Tema.fuente(Font.BOLD, 13));
        vistaPrevia.setForeground(Tema.PRIMARIO);
        formulario.add(vistaPrevia, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        JLabel ayuda = new JLabel("El precio final lo calcula cada tipo de producto. El perecedero descuenta 20% si faltan 3 dias o menos.");
        ayuda.setFont(Tema.fuente(Font.PLAIN, 11));
        ayuda.setForeground(Tema.TEXTO_SUAVE);
        formulario.add(ayuda, gbc);

        fila++;
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        estadoRest.setFont(Tema.fuente(Font.PLAIN, 11));
        estadoRest.setForeground(Tema.TEXTO_SUAVE);
        formulario.add(estadoRest, gbc);

        JButton guardar = UIUtil.botonPrincipal("Guardar producto");
        JButton cancelar = UIUtil.botonSecundario("Cancelar");
        guardar.addActionListener(e -> guardar());
        cancelar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botones.setBackground(Tema.BLANCO);
        botones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE));
        botones.add(cancelar);
        botones.add(guardar);

        setLayout(new BorderLayout());
        add(formulario, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(guardar);
        setSize(680, 620);
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void cargarCombos() {
        categoria.removeAllItems();
        categoria.addItem(new Categoria(0, "Seleccione una categoria", ""));
        for (Categoria c : controlador.listarCategorias()) {
            categoria.addItem(c);
        }
        proveedor.removeAllItems();
        proveedor.addItem(new Proveedor(0, "Sin proveedor", "", "", ""));
        for (Proveedor p : controlador.listarProveedores()) {
            proveedor.addItem(p);
        }
    }

    private void llenarFormulario() {
        vencimiento.setValue(fechaADate(LocalDate.now().plusDays(7)));
        if (productoOriginal == null) {
            precio.setText("0.00");
            return;
        }
        codigo.setText(productoOriginal.getCodigoBarra());
        nombre.setText(productoOriginal.getNombre());
        marca.setText(productoOriginal.getMarca());
        tipo.setSelectedItem(productoOriginal.getTipo());
        seleccionarCategoria(productoOriginal.getCategoria() == null ? 0 : productoOriginal.getCategoria().getId());
        seleccionarProveedor(productoOriginal.getProveedor() == null ? 0 : productoOriginal.getProveedor().getId());
        precio.setText(String.format(java.util.Locale.US, "%.2f", productoOriginal.getPrecio()));
        existencia.setValue(productoOriginal.getExistencia());
        if (productoOriginal.getFechaVencimiento() != null) {
            vencimiento.setValue(fechaADate(productoOriginal.getFechaVencimiento()));
        }
    }

    private void seleccionarCategoria(int id) {
        for (int i = 0; i < categoria.getItemCount(); i++) {
            Categoria item = categoria.getItemAt(i);
            if (item.getId() == id) {
                categoria.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarProveedor(int id) {
        for (int i = 0; i < proveedor.getItemCount(); i++) {
            Proveedor item = proveedor.getItemAt(i);
            if (item.getId() == id) {
                proveedor.setSelectedIndex(i);
                return;
            }
        }
    }

    private void conectarEventos() {
        tipo.addActionListener(e -> {
            boolean esPerecedero = tipo.getSelectedItem() == TipoProducto.PERECEDERO;
            vencimiento.setEnabled(esPerecedero);
            actualizarVistaPrevia();
        });
        precio.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarVistaPrevia();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarVistaPrevia();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarVistaPrevia();
            }
        });
        vencimiento.addChangeListener(e -> actualizarVistaPrevia());
        buscarRest.addActionListener(e -> buscarEnOpenFoodFacts());
        boolean esPerecedero = tipo.getSelectedItem() == TipoProducto.PERECEDERO;
        vencimiento.setEnabled(esPerecedero);
    }

    private void actualizarVistaPrevia() {
        try {
            double precioNumero = UIUtil.parsearNumero(precio.getText());
            Producto temporal = crearProductoDesdeFormulario(precioNumero);
            Facturable facturable = temporal;
            vistaPrevia.setText("Precio final: " + UIUtil.moneda(facturable.calcularPrecioFinal())
                    + "   |   ISV: " + UIUtil.moneda(facturable.calcularImpuesto())
                    + "   |   Descuento: " + UIUtil.moneda(facturable.calcularDescuento()));
        } catch (RuntimeException e) {
            vistaPrevia.setText("Precio final: --");
        }
    }

    private Producto crearProductoDesdeFormulario(double precioNumero) {
        TipoProducto tipoSeleccionado = (TipoProducto) tipo.getSelectedItem();
        Categoria categoriaSeleccionada = (Categoria) categoria.getSelectedItem();
        Proveedor proveedorSeleccionado = (Proveedor) proveedor.getSelectedItem();
        if (categoriaSeleccionada == null || categoriaSeleccionada.getId() <= 0) {
            categoriaSeleccionada = new Categoria(1, "Temporal", "");
        }
        if (proveedorSeleccionado == null || proveedorSeleccionado.getId() <= 0) {
            proveedorSeleccionado = null;
        }
        String codigoTexto = codigo.getText().trim().isEmpty() ? "00000000" : codigo.getText().trim();
        String nombreTexto = nombre.getText().trim().isEmpty() ? "Producto" : nombre.getText().trim();
        LocalDate fecha = tipoSeleccionado == TipoProducto.PERECEDERO ? leerFechaVencimiento() : null;
        int id = productoOriginal == null ? 0 : productoOriginal.getId();
        return controlador.crearProducto(tipoSeleccionado, id, codigoTexto, nombreTexto,
                marca.getText(), precioNumero, 0, categoriaSeleccionada,
                proveedorSeleccionado, fecha);
    }

    private LocalDate leerFechaVencimiento() {
        return UIUtil.aFecha((Date) vencimiento.getValue());
    }

    private Date fechaADate(LocalDate fecha) {
        return Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private void guardar() {
        try {
            double precioNumero = UIUtil.parsearNumero(precio.getText());
            Categoria categoriaSeleccionada = (Categoria) categoria.getSelectedItem();
            Proveedor proveedorSeleccionado = (Proveedor) proveedor.getSelectedItem();
            if (categoriaSeleccionada == null || categoriaSeleccionada.getId() <= 0) {
                throw new IllegalArgumentException("Seleccione una categoria.");
            }
            if (proveedorSeleccionado != null && proveedorSeleccionado.getId() <= 0) {
                proveedorSeleccionado = null;
            }

            TipoProducto tipoSeleccionado = (TipoProducto) tipo.getSelectedItem();
            LocalDate fecha = tipoSeleccionado == TipoProducto.PERECEDERO ? leerFechaVencimiento() : null;
            int id = productoOriginal == null ? 0 : productoOriginal.getId();
            int stock = ((Number) existencia.getValue()).intValue();

            Producto producto = controlador.crearProducto(tipoSeleccionado, id, codigo.getText(),
                    nombre.getText(), marca.getText(), precioNumero, stock,
                    categoriaSeleccionada, proveedorSeleccionado, fecha);
            controlador.guardarProducto(producto);
            guardado = true;
            dispose();
        } catch (NumberFormatException e) {
            UIUtil.mostrarError(this, "Escriba un precio valido. Ejemplo: 25.50");
        } catch (InventaPlusException | IllegalArgumentException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    private void buscarEnOpenFoodFacts() {
        String codigoTexto = codigo.getText().trim();
        if (codigoTexto.isEmpty()) {
            UIUtil.mostrarAdvertencia(this, "Escriba primero el codigo de barras.");
            codigo.requestFocus();
            return;
        }
        buscarRest.setEnabled(false);
        buscarRest.setText("Consultando...");
        estadoRest.setForeground(Tema.TEXTO_SUAVE);
        estadoRest.setText("Conectando con Open Food Facts...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<ProductoExterno, Void> worker = new SwingWorker<ProductoExterno, Void>() {
            @Override
            protected ProductoExterno doInBackground() {
                return controladorRest.buscarEnOpenFoodFacts(codigoTexto);
            }

            @Override
            protected void done() {
                try {
                    ProductoExterno externo = get();
                    if (!externo.getNombre().isEmpty()) {
                        nombre.setText(externo.getNombre());
                    }
                    if (!externo.getMarca().isEmpty()) {
                        marca.setText(externo.getMarca());
                    }
                    estadoRest.setForeground(Tema.PRIMARIO);
                    estadoRest.setText("Datos encontrados en Open Food Facts: "
                            + externo.getNombre() + (externo.getMarca().isEmpty() ? "" : " / " + externo.getMarca()));
                    UIUtil.mostrarInfo(ProductoDialog.this,
                            "Nombre y marca completados desde Open Food Facts.\n"
                            + "Revise el precio, la categoria y la existencia antes de guardar.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    estadoRest.setForeground(Tema.PELIGRO);
                    estadoRest.setText("Consulta interrumpida.");
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    if (causa instanceof ApiException) {
                        ApiException api = (ApiException) causa;
                        estadoRest.setForeground(Tema.PELIGRO);
                        estadoRest.setText(api.getMensajeUsuario());
                        if (api.getTipo() == ApiException.TipoError.NO_ENCONTRADO
                                || api.getTipo() == ApiException.TipoError.VALIDACION) {
                            UIUtil.mostrarAdvertencia(ProductoDialog.this,
                                    api.getMensajeUsuario() + "\nPuede escribir los datos a mano.");
                            nombre.requestFocus();
                        } else {
                            UIUtil.mostrarError(ProductoDialog.this, api.getMensajeUsuario()
                                    + "\nPuede escribir los datos a mano y guardar el producto.");
                        }
                    } else {
                        estadoRest.setForeground(Tema.PELIGRO);
                        estadoRest.setText("No se pudo consultar la API.");
                        UIUtil.mostrarError(ProductoDialog.this,
                                "No se pudo consultar Open Food Facts. Puede escribir los datos a mano.");
                    }
                } finally {
                    buscarRest.setEnabled(true);
                    buscarRest.setText("Buscar en Open Food Facts");
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }

    public boolean isGuardado() {
        return guardado;
    }
}

