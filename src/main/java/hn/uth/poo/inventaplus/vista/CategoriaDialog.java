package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.modelo.Categoria;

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

public class CategoriaDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ControladorInventario controlador;
    private final Categoria categoria;
    private final JTextField nombre = UIUtil.campo(24);
    private final JTextField descripcion = UIUtil.campo(24);
    private boolean guardado;

    public CategoriaDialog(Window duenio, ControladorInventario controlador, Categoria categoria) {
        super(duenio, categoria == null ? "Nueva categoria" : "Editar categoria", ModalityType.APPLICATION_MODAL);
        this.controlador = controlador;
        this.categoria = categoria;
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

        gbc.gridx = 0;
        gbc.gridy = 0;
        formulario.add(UIUtil.etiqueta("Nombre *"), gbc);
        gbc.gridx = 1;
        formulario.add(nombre, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formulario.add(UIUtil.etiqueta("Descripcion"), gbc);
        gbc.gridx = 1;
        formulario.add(descripcion, gbc);

        JLabel ayuda = new JLabel("El nombre es obligatorio. No se puede repetir.");
        ayuda.setFont(Tema.fuente(java.awt.Font.PLAIN, 11));
        ayuda.setForeground(Tema.TEXTO_SUAVE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formulario.add(ayuda, gbc);

        if (categoria != null) {
            nombre.setText(categoria.getNombre());
            descripcion.setText(categoria.getDescripcion());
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
        setSize(450, 260);
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void guardar() {
        try {
            int id = categoria == null ? 0 : categoria.getId();
            Categoria nueva = new Categoria(id, nombre.getText(), descripcion.getText());
            controlador.guardarCategoria(nueva);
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

