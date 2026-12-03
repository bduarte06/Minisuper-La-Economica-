package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.modelo.Dinero;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

public final class UIUtil {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private UIUtil() {
    }

    public static JPanel tarjeta() {
        return tarjeta(new BorderLayout(10, 10));
    }

    public static JPanel tarjeta(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Tema.BLANCO);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Tema.BORDE, 1, true),
                new EmptyBorder(12, 14, 12, 14)));
        return panel;
    }

    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.fuente(Font.BOLD, 22));
        label.setForeground(Tema.TEXTO);
        return label;
    }

    public static JLabel subtitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.fuente(Font.PLAIN, 12));
        label.setForeground(Tema.TEXTO_SUAVE);
        return label;
    }

    public static JLabel etiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.fuente(Font.BOLD, 12));
        label.setForeground(Tema.TEXTO_SUAVE);
        return label;
    }

    public static JLabel texto(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Tema.FUENTE);
        label.setForeground(Tema.TEXTO);
        return label;
    }

    public static JButton boton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(Tema.fuente(Font.BOLD, 12));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(8, 14, 8, 14));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JButton botonPrincipal(String texto) {
        return boton(texto, Tema.PRIMARIO);
    }

    public static JButton botonSecundario(String texto) {
        JButton boton = boton(texto, new Color(0x5D6D63));
        return boton;
    }

    public static JButton botonPeligro(String texto) {
        return boton(texto, Tema.PELIGRO);
    }

    public static JButton botonAcento(String texto) {
        return boton(texto, Tema.ACENTO);
    }

    public static JTextField campo(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setFont(Tema.FUENTE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Tema.BORDE),
                new EmptyBorder(6, 8, 6, 8)));
        return campo;
    }

    public static JTable tabla(javax.swing.table.TableModel modelo) {
        JTable tabla = new JTable(modelo) {
            private static final long serialVersionUID = 1L;

            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component componente = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    componente.setBackground(row % 2 == 0 ? Tema.BLANCO : Tema.FILA_ALTERNA);
                } else {
                    componente.setBackground(Tema.SELECCION);
                }
                return componente;
            }
        };
        tabla.setFont(Tema.FUENTE);
        tabla.setRowHeight(28);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(Tema.SELECCION);
        tabla.setSelectionForeground(Tema.TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setFont(Tema.fuente(Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(0xE8EFE9));
        return tabla;
    }

    public static JScrollPane scroll(Component componente) {
        JScrollPane scroll = new JScrollPane(componente);
        scroll.setBorder(new LineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Tema.BLANCO);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    public static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "InventaPlus - Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarInfo(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "InventaPlus", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarAdvertencia(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "InventaPlus - Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        int resultado = JOptionPane.showConfirmDialog(padre, mensaje, "InventaPlus",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return resultado == JOptionPane.YES_OPTION;
    }

    public static String moneda(double valor) {
        return Dinero.formatear(valor);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FECHA);
    }

    public static String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(FECHA_HORA);
    }

    public static String hora(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(HORA);
    }

    public static LocalDate aFecha(Date fecha) {
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static double parsearNumero(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new NumberFormatException("Numero vacio");
        }
        String limpio = texto.trim().replace("L", "").replace("l", "").replace(" ", "");
        if (limpio.contains(",") && !limpio.contains(".")) {
            limpio = limpio.replace(",", ".");
        } else {
            limpio = limpio.replace(",", "");
        }
        return Double.parseDouble(limpio);
    }

    public static void ajustarAnchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnModel().getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    public static String localeEspanol() {
        Locale locale = new Locale("es", "HN");
        return locale.getDisplayName();
    }
}

