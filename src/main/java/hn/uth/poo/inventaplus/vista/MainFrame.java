package hn.uth.poo.inventaplus.vista;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.controlador.ControladorRest;
import hn.uth.poo.inventaplus.controlador.ControladorVentas;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ControladorInventario controladorInventario;
    private final ControladorVentas controladorVentas;
    private final ControladorRest controladorRest;

    private final JDesktopPane escritorio = new JDesktopPane();
    private final JLabel estado = new JLabel(" Listo");

    public MainFrame(ControladorInventario controladorInventario,
            ControladorVentas controladorVentas,
            ControladorRest controladorRest) {
        super("InventaPlus - Minisuper La Economica");
        this.controladorInventario = controladorInventario;
        this.controladorVentas = controladorVentas;
        this.controladorRest = controladorRest;
        construir();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
    }

    private void construir() {
        escritorio.setBackground(new Color(0xE7EEE8));
        setLayout(new BorderLayout());
        setJMenuBar(crearMenu());
        add(crearBarraHerramientas(), BorderLayout.NORTH);
        add(escritorio, BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);
        abrirBienvenida();
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();
        barra.setBackground(Tema.PRIMARIO_OSCURO);
        barra.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        JMenu archivo = menu("Archivo");
        JMenuItem salir = item("Salir", KeyEvent.VK_Q);
        salir.addActionListener(e -> salir());
        archivo.add(salir);

        JMenu catalogos = menu("Catalogos");
        catalogos.add(item("Categorias", KeyEvent.VK_1, e -> abrirCategorias()));
        catalogos.add(item("Proveedores", KeyEvent.VK_2, e -> abrirProveedores()));
        catalogos.add(item("Productos", KeyEvent.VK_3, e -> abrirProductos()));

        JMenu movimientos = menu("Movimientos");
        movimientos.add(item("Entrada de mercaderia", KeyEvent.VK_4, e -> abrirEntradas()));
        movimientos.add(item("Nueva venta", KeyEvent.VK_5, e -> abrirVentas()));

        JMenu consultas = menu("Consultas");
        consultas.add(item("Ventas, baja existencia y vencimientos", KeyEvent.VK_6, e -> abrirConsultas()));

        JMenu servicios = menu("Servicios");
        servicios.add(item("API REST (Open Food Facts y JSONPlaceholder)", KeyEvent.VK_7, e -> abrirRest()));

        JMenu ayuda = menu("Ayuda");
        JMenuItem acerca = item("Acerca de InventaPlus", KeyEvent.VK_H);
        acerca.addActionListener(e -> acercaDe());
        ayuda.add(acerca);

        barra.add(archivo);
        barra.add(catalogos);
        barra.add(movimientos);
        barra.add(consultas);
        barra.add(servicios);
        barra.add(ayuda);
        return barra;
    }

    private JMenu menu(String texto) {
        JMenu menu = new JMenu(texto);
        menu.setForeground(Color.WHITE);
        menu.setFont(Tema.fuente(Font.BOLD, 13));
        return menu;
    }

    private JMenuItem item(String texto, int tecla) {
        return item(texto, tecla, null);
    }

    private JMenuItem item(String texto, int tecla, java.awt.event.ActionListener accion) {
        JMenuItem menuItem = new JMenuItem(texto);
        menuItem.setFont(Tema.FUENTE);
        menuItem.setAccelerator(KeyStroke.getKeyStroke(tecla, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        if (accion != null) {
            menuItem.addActionListener(accion);
        }
        return menuItem;
    }

    private JToolBar crearBarraHerramientas() {
        JToolBar barra = new JToolBar();
        barra.setFloatable(false);
        barra.setBackground(Tema.PRIMARIO);
        barra.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JLabel marca = new JLabel("  InventaPlus  ");
        marca.setFont(Tema.fuente(Font.BOLD, 18));
        marca.setForeground(Color.WHITE);
        barra.add(marca);
        barra.add(separadorBarra());

        barra.add(botonBarra("Categorias", this::abrirCategorias));
        barra.add(botonBarra("Proveedores", this::abrirProveedores));
        barra.add(botonBarra("Productos", this::abrirProductos));
        barra.add(separadorBarra());
        barra.add(botonBarra("Entrada", this::abrirEntradas));
        barra.add(botonBarra("Venta", this::abrirVentas));
        barra.add(separadorBarra());
        barra.add(botonBarra("Consultas", this::abrirConsultas));
        barra.add(botonBarra("API REST", this::abrirRest));
        barra.add(Box.createHorizontalGlue());

        JLabel sucursal = new JLabel("Minisuper La Economica  ");
        sucursal.setFont(Tema.fuente(Font.PLAIN, 12));
        sucursal.setForeground(new Color(0xDDEFE1));
        barra.add(sucursal);
        return barra;
    }

    private JButton botonBarra(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setFont(Tema.fuente(Font.BOLD, 12));
        boton.setForeground(Color.WHITE);
        boton.setBackground(Tema.PRIMARIO);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorder(new EmptyBorder(6, 10, 6, 10));
        boton.setFocusPainted(false);
        boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private JLabel separadorBarra() {
        JLabel separador = new JLabel(" | ");
        separador.setForeground(new Color(0x9CC5A8));
        return separador;
    }

    private JPanel crearBarraEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(0xE8EFE9));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE));

        estado.setFont(Tema.fuente(Font.PLAIN, 12));
        estado.setForeground(Tema.TEXTO_SUAVE);
        estado.setHorizontalAlignment(SwingConstants.LEFT);
        estado.setBorder(new EmptyBorder(4, 10, 4, 10));

        JLabel base = new JLabel("Base de datos: " + ConexionSQLite.getRutaBaseDatos()
                + "   |   " + LocalDate.now().format(FECHA) + "  ");
        base.setFont(Tema.fuente(Font.PLAIN, 12));
        base.setForeground(Tema.TEXTO_SUAVE);
        base.setBorder(new EmptyBorder(4, 10, 4, 10));

        panel.add(estado, BorderLayout.WEST);
        panel.add(base, BorderLayout.EAST);
        return panel;
    }

    private void abrirBienvenida() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(Tema.FONDO);
        panel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel titulo = new JLabel("Bienvenido a InventaPlus");
        titulo.setFont(Tema.fuente(Font.BOLD, 28));
        titulo.setForeground(Tema.PRIMARIO);
        JLabel subtitulo = new JLabel("Sistema de inventario y ventas de Minisuper La Economica");
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 14));
        subtitulo.setForeground(Tema.TEXTO_SUAVE);

        JPanel encabezado = new JPanel(new BorderLayout(0, 6));
        encabezado.setOpaque(false);
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(subtitulo, BorderLayout.CENTER);

        JPanel tarjetas = new JPanel(new java.awt.GridLayout(2, 3, 12, 12));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("1. Categorias", "Cree las categorias de los productos.", this::abrirCategorias));
        tarjetas.add(tarjeta("2. Proveedores", "Registre a quien le compra la mercaderia.", this::abrirProveedores));
        tarjetas.add(tarjeta("3. Productos", "Agregue productos gravados, exentos y perecederos.", this::abrirProductos));
        tarjetas.add(tarjeta("4. Entradas", "Sume existencia cuando llega mercaderia.", this::abrirEntradas));
        tarjetas.add(tarjeta("5. Ventas", "Cobre varios productos y descuente existencia.", this::abrirVentas));
        tarjetas.add(tarjeta("6. Consultas", "Vea ventas del dia y productos por vencer.", this::abrirConsultas));

        JLabel nota = new JLabel("<html>Use el menu o los botones de arriba. "
                + "Los precios se calculan solos: gravado 15% ISV, exento sin ISV y perecedero "
                + "con 20% de descuento cuando faltan 3 dias o menos.</html>");
        nota.setFont(Tema.fuente(Font.PLAIN, 12));
        nota.setForeground(Tema.TEXTO_SUAVE);

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(tarjetas, BorderLayout.CENTER);
        panel.add(nota, BorderLayout.SOUTH);

        abrirModulo("Inicio", panel, 900, 560);
    }

    private JPanel tarjeta(String titulo, String texto, Runnable accion) {
        JPanel tarjeta = UIUtil.tarjeta(new BorderLayout(0, 8));
        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(Tema.fuente(Font.BOLD, 16));
        labelTitulo.setForeground(Tema.PRIMARIO);
        JLabel labelTexto = new JLabel("<html>" + texto + "</html>");
        labelTexto.setFont(Tema.fuente(Font.PLAIN, 12));
        labelTexto.setForeground(Tema.TEXTO_SUAVE);
        JButton abrir = UIUtil.botonSecundario("Abrir");
        abrir.addActionListener(e -> accion.run());
        tarjeta.add(labelTitulo, BorderLayout.NORTH);
        tarjeta.add(labelTexto, BorderLayout.CENTER);
        tarjeta.add(abrir, BorderLayout.SOUTH);
        return tarjeta;
    }

    private void abrirCategorias() {
        abrirModulo("Categorias", new CategoriaPanel(controladorInventario), 820, 540);
    }

    private void abrirProveedores() {
        abrirModulo("Proveedores", new ProveedorPanel(controladorInventario), 940, 540);
    }

    private void abrirProductos() {
        abrirModulo("Productos", new ProductoPanel(controladorInventario, controladorRest), 1180, 620);
    }

    private void abrirEntradas() {
        abrirModulo("Entrada de mercaderia", new EntradaPanel(controladorInventario), 980, 640);
    }

    private void abrirVentas() {
        abrirModulo("Nueva venta", new VentaPanel(controladorVentas), 1120, 640);
    }

    private void abrirConsultas() {
        abrirModulo("Consultas y reportes", new ConsultaPanel(controladorVentas), 1000, 600);
    }

    private void abrirRest() {
        abrirModulo("API REST", new RestPanel(controladorRest, controladorVentas), 1080, 680);
    }

    private void abrirModulo(String titulo, JPanel panel, int ancho, int alto) {
        JInternalFrame existente = buscarVentana(titulo);
        if (existente != null) {
            try {
                existente.setSelected(true);
                existente.toFront();
            } catch (java.beans.PropertyVetoException e) {

            }
            return;
        }

        JInternalFrame ventana = new JInternalFrame(titulo, true, true, true, true);
        ventana.setLayout(new BorderLayout());
        ventana.add(panel, BorderLayout.CENTER);
        ventana.setSize(ancho, alto);
        ventana.setVisible(true);

        int cantidad = escritorio.getAllFrames().length;
        int desplazamiento = (cantidad % 6) * 26;
        if (escritorio.getWidth() <= 0 || escritorio.getHeight() <= 0) {
            ventana.setLocation(30 + desplazamiento, 20 + desplazamiento);
        } else {
            ventana.setLocation(Math.max(0, (escritorio.getWidth() - ancho) / 2 + desplazamiento - 60),
                    Math.max(0, (escritorio.getHeight() - alto) / 2 + desplazamiento - 40));
        }
        escritorio.add(ventana);
        try {
            ventana.setSelected(true);
        } catch (java.beans.PropertyVetoException e) {

        }
        estado.setText(" Modulo abierto: " + titulo);
    }

    private JInternalFrame buscarVentana(String titulo) {
        for (JInternalFrame ventana : escritorio.getAllFrames()) {
            if (ventana.getTitle().equals(titulo)) {
                return ventana;
            }
        }
        return null;
    }

    private void salir() {
        if (UIUtil.confirmar(this, "¿Cerrar InventaPlus?")) {
            dispose();
            System.exit(0);
        }
    }

    private void acercaDe() {
        JOptionPane.showMessageDialog(this,
                "InventaPlus 1.0\n"
                + "Sistema de inventario y ventas\n"
                + "Minisuper La Economica\n\n"
                + "Proyecto de Programacion Orientada a Objetos\n"
                + "Universidad Tecnologica de Honduras (UTH)\n\n"
                + "Tecnologias: Java Swing, SQLite, JDBC,\n"
                + "HttpClient y Jackson.",
                "Acerca de InventaPlus",
                JOptionPane.INFORMATION_MESSAGE);
    }

}

