package hn.uth.poo.inventaplus.vista;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

public abstract class ModuloPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final JPanel contenido = new JPanel(new BorderLayout(0, 10));

    protected ModuloPanel(String titulo, String subtitulo) {
        setLayout(new BorderLayout(0, 12));
        setBackground(Tema.FONDO);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel encabezado = new JPanel(new BorderLayout(12, 0));
        encabezado.setOpaque(false);
        JPanel barra = new JPanel();
        barra.setBackground(Tema.PRIMARIO);
        barra.setPreferredSize(new Dimension(5, 46));
        encabezado.add(barra, BorderLayout.WEST);

        JPanel textos = new JPanel(new BorderLayout(0, 2));
        textos.setOpaque(false);
        textos.add(UIUtil.titulo(titulo), BorderLayout.NORTH);
        textos.add(UIUtil.subtitulo(subtitulo), BorderLayout.CENTER);
        encabezado.add(textos, BorderLayout.CENTER);

        contenido.setOpaque(false);
        add(encabezado, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
    }

    protected final void ponerContenido(JComponent componente) {
        contenido.removeAll();
        contenido.add(componente, BorderLayout.CENTER);
        contenido.revalidate();
        contenido.repaint();
    }

    protected final JPanel getContenido() {
        return contenido;
    }

    protected final JLabel crearAviso(String texto) {
        JLabel aviso = new JLabel(texto);
        aviso.setFont(Tema.fuente(java.awt.Font.PLAIN, 12));
        aviso.setForeground(Tema.TEXTO_SUAVE);
        aviso.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        return aviso;
    }

    protected final JPanel barraBotones() {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        return panel;
    }

    protected static JLabel separador() {
        JLabel label = new JLabel(" ");
        label.setForeground(Color.GRAY);
        return label;
    }
}

