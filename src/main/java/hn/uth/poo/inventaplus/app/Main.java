package hn.uth.poo.inventaplus.app;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.controlador.ControladorInventario;
import hn.uth.poo.inventaplus.controlador.ControladorRest;
import hn.uth.poo.inventaplus.controlador.ControladorVentas;
import hn.uth.poo.inventaplus.dao.CategoriaDAO;
import hn.uth.poo.inventaplus.dao.EntradaInventarioDAO;
import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.dao.ProveedorDAO;
import hn.uth.poo.inventaplus.dao.VentaDAO;
import hn.uth.poo.inventaplus.excepciones.InventaPlusException;
import hn.uth.poo.inventaplus.integracion.ClienteHttp;
import hn.uth.poo.inventaplus.integracion.JsonPlaceholderCliente;
import hn.uth.poo.inventaplus.integracion.OpenFoodFactsCliente;
import hn.uth.poo.inventaplus.servicio.CategoriaServicio;
import hn.uth.poo.inventaplus.servicio.ConsultaServicio;
import hn.uth.poo.inventaplus.servicio.EntradaServicio;
import hn.uth.poo.inventaplus.servicio.ProductoServicio;
import hn.uth.poo.inventaplus.servicio.ProveedorServicio;
import hn.uth.poo.inventaplus.servicio.VentaServicio;
import hn.uth.poo.inventaplus.vista.MainFrame;
import hn.uth.poo.inventaplus.vista.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.Locale;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Locale.setDefault(new Locale("es", "HN"));
        Tema.instalar();

        try {
            ConexionSQLite.inicializar();

            CategoriaDAO categoriaDAO = new CategoriaDAO();
            ProveedorDAO proveedorDAO = new ProveedorDAO();
            ProductoDAO productoDAO = new ProductoDAO();
            EntradaInventarioDAO entradaDAO = new EntradaInventarioDAO();
            VentaDAO ventaDAO = new VentaDAO();

            CategoriaServicio categoriaServicio = new CategoriaServicio(categoriaDAO);
            ProveedorServicio proveedorServicio = new ProveedorServicio(proveedorDAO);
            ProductoServicio productoServicio = new ProductoServicio(productoDAO);
            EntradaServicio entradaServicio = new EntradaServicio(entradaDAO, productoDAO, proveedorDAO);
            VentaServicio ventaServicio = new VentaServicio(productoDAO, ventaDAO);
            ConsultaServicio consultaServicio = new ConsultaServicio(productoDAO, ventaDAO);

            ClienteHttp clienteHttp = new ClienteHttp();
            OpenFoodFactsCliente openFoodFacts = new OpenFoodFactsCliente(clienteHttp);
            JsonPlaceholderCliente jsonPlaceholder = new JsonPlaceholderCliente(clienteHttp);

            ControladorInventario controladorInventario = new ControladorInventario(
                    categoriaServicio, proveedorServicio, productoServicio, entradaServicio);
            ControladorVentas controladorVentas = new ControladorVentas(ventaServicio, consultaServicio);
            ControladorRest controladorRest = new ControladorRest(openFoodFacts, jsonPlaceholder);

            SwingUtilities.invokeLater(() -> {
                MainFrame ventana = new MainFrame(controladorInventario, controladorVentas, controladorRest);
                ventana.setVisible(true);
            });
        } catch (InventaPlusException e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo iniciar InventaPlus:\n" + e.getMessage(),
                    "InventaPlus - Error al iniciar",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Ocurrio un error inesperado al iniciar:\n" + e.getMessage(),
                    "InventaPlus - Error",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}

