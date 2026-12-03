package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.dao.EntradaInventarioDAO;
import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.dao.ProveedorDAO;
import hn.uth.poo.inventaplus.excepciones.ValidacionException;
import hn.uth.poo.inventaplus.modelo.EntradaInventario;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.Proveedor;

import java.time.LocalDate;
import java.util.List;

public class EntradaServicio {

    private final EntradaInventarioDAO entradaDAO;
    private final ProductoDAO productoDAO;
    private final ProveedorDAO proveedorDAO;

    public EntradaServicio(EntradaInventarioDAO entradaDAO, ProductoDAO productoDAO, ProveedorDAO proveedorDAO) {
        this.entradaDAO = entradaDAO;
        this.productoDAO = productoDAO;
        this.proveedorDAO = proveedorDAO;
    }

    public List<EntradaInventario> listarRecientes() {
        return entradaDAO.listarRecientes(100);
    }

    public int registrar(int productoId, int proveedorId, int cantidad, double costoUnitario, LocalDate fecha) {
        Producto producto = productoDAO.buscarPorId(productoId);
        if (producto == null) {
            throw new ValidacionException("Seleccione un producto valido.");
        }
        Proveedor proveedor = proveedorDAO.buscarPorId(proveedorId);
        if (proveedor == null) {
            throw new ValidacionException("Seleccione un proveedor valido.");
        }
        if (cantidad <= 0) {
            throw new ValidacionException("La cantidad debe ser mayor que cero.");
        }
        if (costoUnitario < 0) {
            throw new ValidacionException("El costo unitario no puede ser negativo.");
        }
        if (fecha == null) {
            throw new ValidacionException("La fecha de la entrada es obligatoria.");
        }

        EntradaInventario entrada = new EntradaInventario(0, producto, proveedor, cantidad, costoUnitario, fecha);
        return entradaDAO.registrar(entrada);
    }
}

