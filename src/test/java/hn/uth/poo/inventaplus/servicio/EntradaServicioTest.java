package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.dao.EntradaInventarioDAO;
import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.dao.ProveedorDAO;
import hn.uth.poo.inventaplus.excepciones.ValidacionException;
import hn.uth.poo.inventaplus.modelo.EntradaInventario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntradaServicioTest {

    @TempDir
    Path carpeta;

    private ProductoDAO productoDAO;
    private EntradaServicio servicio;

    @BeforeEach
    void prepararBase() {
        ConexionSQLite.configurarRuta(carpeta.resolve("entradas.db").toString());
        ConexionSQLite.inicializar();
        productoDAO = new ProductoDAO();
        servicio = new EntradaServicio(new EntradaInventarioDAO(), productoDAO, new ProveedorDAO());
    }

    @Test
    void registraEntradaYAumentaLaExistencia() {
        int antes = productoDAO.buscarPorId(2).getExistencia();

        int nueva = servicio.registrar(2, 1, 5, 30.50, LocalDate.now());

        assertEquals(antes + 5, nueva);
        assertEquals(antes + 5, productoDAO.buscarPorId(2).getExistencia());
    }

    @Test
    void guardaLaEntradaEnElHistorial() {
        servicio.registrar(2, 1, 5, 30.50, LocalDate.now());
        List<EntradaInventario> entradas = servicio.listarRecientes();

        assertTrue(entradas.size() >= 4);
        assertEquals(2, entradas.get(0).getProducto().getId());
        assertEquals(5, entradas.get(0).getCantidad());
    }

    @Test
    void noAceptaCantidadCero() {
        int antes = productoDAO.buscarPorId(2).getExistencia();
        assertThrows(ValidacionException.class,
                () -> servicio.registrar(2, 1, 0, 30.50, LocalDate.now()));
        assertEquals(antes, productoDAO.buscarPorId(2).getExistencia());
    }

    @Test
    void noAceptaProductoInexistente() {
        assertThrows(ValidacionException.class,
                () -> servicio.registrar(999999, 1, 3, 10.00, LocalDate.now()));
    }

    @Test
    void noAceptaProveedorInexistente() {
        assertThrows(ValidacionException.class,
                () -> servicio.registrar(2, 999999, 3, 10.00, LocalDate.now()));
    }
}

