package hn.uth.poo.inventaplus.vista;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.awt.Font;
import java.util.Enumeration;

public final class Tema {

    public static final Color FONDO = new Color(0xF2F5F2);
    public static final Color PRIMARIO = new Color(0x145A32);
    public static final Color PRIMARIO_OSCURO = new Color(0x0E4024);
    public static final Color ACENTO = new Color(0xD68910);
    public static final Color PELIGRO = new Color(0xB03A2E);
    public static final Color TEXTO = new Color(0x1F2A24);
    public static final Color TEXTO_SUAVE = new Color(0x5F6B63);
    public static final Color BORDE = new Color(0xD5DED7);
    public static final Color FILA_ALTERNA = new Color(0xF7FAF8);
    public static final Color SELECCION = new Color(0xD7EBDC);
    public static final Color BLANCO = Color.WHITE;

    public static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 13);

    private Tema() {
    }

    public static void instalar() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {

        }

        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object clave = claves.nextElement();
            Object valor = UIManager.get(clave);
            if (valor instanceof FontUIResource) {
                UIManager.put(clave, new FontUIResource(FUENTE));
            }
        }

        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.showGrid", Boolean.FALSE);
        UIManager.put("TableHeader.font", fuente(Font.BOLD, 12));
        UIManager.put("Button.font", fuente(Font.BOLD, 13));
        UIManager.put("Label.font", FUENTE);
        UIManager.put("TextField.font", FUENTE);
        UIManager.put("ComboBox.font", FUENTE);
        UIManager.put("Spinner.font", FUENTE);
        UIManager.put("OptionPane.messageFont", FUENTE);
        UIManager.put("OptionPane.buttonFont", fuente(Font.BOLD, 12));
        UIManager.put("ToolTip.font", fuente(Font.PLAIN, 12));
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("Menu.font", fuente(Font.BOLD, 13));
        UIManager.put("MenuItem.font", FUENTE);
        UIManager.put("InternalFrame.titleFont", fuente(Font.BOLD, 13));
    }

    public static Font fuente(int estilo, int tamano) {
        return new Font("Segoe UI", estilo, tamano);
    }
}

