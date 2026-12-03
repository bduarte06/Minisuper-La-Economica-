package hn.uth.poo.inventaplus.dao;

import hn.uth.poo.inventaplus.conexion.ConexionSQLite;
import hn.uth.poo.inventaplus.excepciones.PersistenciaException;
import hn.uth.poo.inventaplus.modelo.Categoria;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.ProductoPerecedero;
import hn.uth.poo.inventaplus.modelo.Proveedor;
import hn.uth.poo.inventaplus.modelo.TipoProducto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductoDAOTest {

    @TempDir
    Path carpeta;

    private ProductoDAO dao;
    private Categoria categoria;
    private Proveedor proveedor;

    @BeforeEach
    void prepararBase() {
        ConexionSQLite.configurarRuta(carpeta.resolve("productos.db").toString());
        ConexionSQLite.inicializar();
        dao = new ProductoDAO();
        categoria = new CategoriaDAO().buscarPorId(1);
        proveedor = new ProveedorDAO().buscarPorId(1);
    }

    @Test
    void buscaElProductoDeEjemploPorCodigoDeBarras() {
        Producto producto = dao.buscarPorCodigo("7501000111111");
        assertNotNull(producto);
        assertEquals("Arroz 1 kg", producto.getNombre());
        assertEquals(TipoProducto.GRAVADO, producto.getTipo());
    }

    @Test
    void guardaUnProductoPerecederoYLoVuelveABuscar() {
        ProductoPerecedero nuevo = new ProductoPerecedero(0, "9999999999999", "Gelatina",
                "La Económica", 22.50, 7, categoria, proveedor, LocalDate.now().plusDays(2));
        dao.guardar(nuevo);

        Producto guardado = dao.buscarPorId(nuevo.getId());
        assertNotNull(guardado);
        assertEquals("Gelatina", guardado.getNombre());
        assertTrue(guardado.getTipo() == TipoProducto.PERECEDERO);
        assertEquals(2, guardado.getDiasParaVencer().longValue());
    }

    @Test
    void actualizaPrecioYExistencia() {
        Producto producto = dao.buscarPorCodigo("7501000111111");
        producto.setPrecio(27.75);
        producto.setExistencia(30);
        dao.actualizar(producto);

        Producto actualizado = dao.buscarPorId(producto.getId());
        assertEquals(27.75, actualizado.getPrecio(), 0.001);
        assertEquals(30, actualizado.getExistencia());
    }

    @Test
    void consultaBajaExistencia() {
        List<Producto> productos = dao.listarBajaExistencia(5);
        assertTrue(productos.size() >= 2);
        assertTrue(productos.stream().allMatch(p -> p.getExistencia() <= 5));
        assertTrue(productos.stream().anyMatch(p -> p.getNombre().contains("Frijol")));
    }

    @Test
    void consultaProximosAVencerSinIncluirVencidos() {
        List<Producto> productos = dao.listarProximosAVencer(3);
        assertTrue(productos.stream().anyMatch(p -> p.getNombre().contains("Yogurt natural")));
        assertTrue(productos.stream().noneMatch(Producto::estaVencido));
    }

    @Test
    void consultaProductosVencidos() {
        List<Producto> vencidos = dao.listarVencidos();
        assertTrue(vencidos.stream().anyMatch(p -> p.getNombre().contains("Yogurt griego")));
    }

    @Test
    void noPermiteEliminarUnProductoQueApareceEnUnaVenta() {
        Producto producto = dao.buscarPorCodigo("7501000111111");
        PersistenciaException error = assertThrows(PersistenciaException.class,
                () -> dao.eliminar(producto.getId()));
        assertTrue(error.getMessage().toLowerCase().contains("venta")
                || error.getMessage().toLowerCase().contains("entrada"));
    }

    @Test
    void noPermiteRepetirElCodigoDeBarras() {
        Producto repetido = new ProductoPerecedero(0, "7501000111111", "Repetido",
                "Marca", 10, 1, categoria, proveedor, LocalDate.now().plusDays(5));
        PersistenciaException error = assertThrows(PersistenciaException.class, () -> dao.guardar(repetido));
        assertTrue(error.getMessage().toLowerCase().contains("codigo"));
    }
}

