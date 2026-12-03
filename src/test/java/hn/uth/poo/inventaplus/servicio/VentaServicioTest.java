package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.dao.VentaDAO;
import hn.uth.poo.inventaplus.excepciones.ValidacionException;
import hn.uth.poo.inventaplus.modelo.DetalleVenta;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.Venta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VentaServicioTest {

    @TempDir
    Path carpeta;

    private ProductoDAO productoDAO;
    private VentaServicio servicio;

    @BeforeEach
    void prepararBase() {
        ConexionSQLite.configurarRuta(carpeta.resolve("ventas.db").toString());
        ConexionSQLite.inicializar();
        productoDAO = new ProductoDAO();
        servicio = new VentaServicio(productoDAO, new VentaDAO());
    }

    @Test
    void registraVentaYDescuentaLaExistencia() {
        Producto arroz = productoDAO.buscarPorId(1);
        List<DetalleVenta> carrito = new ArrayList<>();
        carrito.add(new DetalleVenta(arroz, 2));

        Venta venta = servicio.registrarVenta(carrito);

        assertTrue(venta.getNumero() > 0);
        assertEquals(57.50, venta.getTotal(), 0.001);
        assertEquals(7.50, venta.getImpuesto(), 0.001);
        assertEquals(26, productoDAO.buscarPorId(1).getExistencia());
        assertTrue(servicio.ventasDelDia(java.time.LocalDate.now()).stream()
                .anyMatch(v -> v.getNumero() == venta.getNumero()));
    }

    @Test
    void noVendeMasDeLoQueHayEnExistencia() {
        Producto frijol = productoDAO.buscarPorId(2);
        List<DetalleVenta> carrito = new ArrayList<>();
        carrito.add(new DetalleVenta(frijol, 5));

        ValidacionException error = assertThrows(ValidacionException.class,
                () -> servicio.registrarVenta(carrito));

        assertTrue(error.getMessage().contains("existencia"));
        assertEquals(4, productoDAO.buscarPorId(2).getExistencia());
    }

    @Test
    void noVendeUnProductoVencido() {
        Producto vencido = productoDAO.buscarPorId(12);
        List<DetalleVenta> carrito = new ArrayList<>();
        carrito.add(new DetalleVenta(vencido, 1));

        ValidacionException error = assertThrows(ValidacionException.class,
                () -> servicio.registrarVenta(carrito));

        assertTrue(error.getMessage().contains("vencido"));
        assertEquals(5, productoDAO.buscarPorId(12).getExistencia());
    }

    @Test
    void aplicaDescuentoDePerecederoCercanoAVencer() {
        Producto yogurt = productoDAO.buscarPorId(7);
        List<DetalleVenta> carrito = new ArrayList<>();
        carrito.add(new DetalleVenta(yogurt, 1));

        Venta venta = servicio.registrarVenta(carrito);

        assertEquals(6.40, venta.getDescuento(), 0.001);
        assertEquals(3.84, venta.getImpuesto(), 0.001);
        assertEquals(29.44, venta.getTotal(), 0.001);
    }

    @Test
    void noAceptaUnCarritoVacio() {
        assertThrows(ValidacionException.class, () -> servicio.registrarVenta(new ArrayList<>()));
        assertThrows(ValidacionException.class, () -> servicio.registrarVenta(null));
    }

    @Test
    void juntaDosLineasDelMismoProductoAntesDeValidar() {
        Producto frijol = productoDAO.buscarPorId(2);
        List<DetalleVenta> carrito = Arrays.asList(
                new DetalleVenta(frijol, 3),
                new DetalleVenta(frijol, 3));

        ValidacionException error = assertThrows(ValidacionException.class,
                () -> servicio.registrarVenta(carrito));

        assertTrue(error.getMessage().contains("6"));
        assertEquals(4, productoDAO.buscarPorId(2).getExistencia());
    }
}

