package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.modelo.Proveedor;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

public class ProveedorDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ControladorInventario controlador;
    private final Proveedor proveedor;
    private final JTextField nombre = UIUtil.campo(24);
    private final JTextField telefono = UIUtil.campo(24);
    private final JTextField correo = UIUtil.campo(24);
    private final JTextField direccion = UIUtil.campo(24);
    private boolean guardado;

    public ProveedorDialog(Window duenio, ControladorInventario controlador, Proveedor proveedor) {
        super(duenio, proveedor == null ? "Nuevo proveedor" : "Editar proveedor", ModalityType.APPLICATION_MODAL);
        this.controlador = controlador;
        this.proveedor = proveedor;
        construir();
    }

    private void construir() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(new EmptyBorder(16, 18, 8, 18));
        formulario.setBackground(Tema.BLANCO);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        agregarFila(formulario, gbc, 0, "Nombre *", nombre);
        agregarFila(formulario, gbc, 1, "Telefono", telefono);
        agregarFila(formulario, gbc, 2, "Correo", correo);
        agregarFila(formulario, gbc, 3, "Direccion", direccion);

        JLabel ayuda = new JLabel("El nombre es obligatorio. Si el proveedor tiene productos, no se puede eliminar.");
        ayuda.setFont(Tema.fuente(java.awt.Font.PLAIN, 11));
        ayuda.setForeground(Tema.TEXTO_SUAVE);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        formulario.add(ayuda, gbc);

        if (proveedor != null) {
            nombre.setText(proveedor.getNombre());
            telefono.setText(proveedor.getTelefono());
            correo.setText(proveedor.getCorreo());
            direccion.setText(proveedor.getDireccion());
        }

        JButton guardar = UIUtil.botonPrincipal("Guardar");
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
        setSize(500, 360);
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String texto, JTextField campo) {
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 1;
        panel.add(UIUtil.etiqueta(texto), gbc);
        gbc.gridx = 1;
        panel.add(campo, gbc);
    }

    private void guardar() {
        try {
            int id = proveedor == null ? 0 : proveedor.getId();
            Proveedor nuevo = new Proveedor(id, nombre.getText(), telefono.getText(),
                    correo.getText(), direccion.getText());
            controlador.guardarProveedor(nuevo);
            guardado = true;
            dispose();
        } catch (InventaPlusException | IllegalArgumentException e) {
            UIUtil.mostrarError(this, e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }
}

