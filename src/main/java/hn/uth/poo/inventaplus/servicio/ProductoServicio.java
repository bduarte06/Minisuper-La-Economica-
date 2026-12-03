package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.excepciones.ValidacionException;
import hn.uth.poo.inventaplus.modelo.Categoria;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.ProductoExento;
import hn.uth.poo.inventaplus.modelo.ProductoGravado;
import hn.uth.poo.inventaplus.modelo.ProductoPerecedero;
import hn.uth.poo.inventaplus.modelo.Proveedor;
import hn.uth.poo.inventaplus.modelo.TipoProducto;

import java.time.LocalDate;
import java.util.List;

public class ProductoServicio {

    private final ProductoDAO productoDAO;

    public ProductoServicio(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    public List<Producto> listar() {
        return productoDAO.listar();
    }

    public Producto buscarPorId(int id) {
        return productoDAO.buscarPorId(id);
    }

    public Producto buscarPorCodigo(String codigo) {
        return productoDAO.buscarPorCodigo(codigo);
    }

    public List<Producto> listarBajaExistencia(int limite) {
        return productoDAO.listarBajaExistencia(limite);
    }

    public List<Producto> listarProximosAVencer(int dias) {
        return productoDAO.listarProximosAVencer(dias);
    }

    public List<Producto> listarVencidos() {
        return productoDAO.listarVencidos();
    }

    public void guardar(Producto producto) {
        if (producto == null) {
            throw new ValidacionException("Debe llenar los datos del producto.");
        }
        if (producto.getCodigoBarra() == null || producto.getCodigoBarra().trim().isEmpty()) {
            throw new ValidacionException("El codigo de barras es obligatorio.");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new ValidacionException("El nombre del producto es obligatorio.");
        }
        if (producto.getCategoria() == null || producto.getCategoria().getId() <= 0) {
            throw new ValidacionException("Seleccione una categoria.");
        }
        if (producto.getPrecio() < 0) {
            throw new ValidacionException("El precio no puede ser negativo.");
        }
        if (producto.getExistencia() < 0) {
            throw new ValidacionException("La existencia no puede ser negativa.");
        }
        if (producto.getTipo() == TipoProducto.PERECEDERO && producto.getFechaVencimiento() == null) {
            throw new ValidacionException("La fecha de vencimiento es obligatoria para un producto perecedero.");
        }
        if (productoDAO.existeCodigo(producto.getCodigoBarra(), producto.getId())) {
            throw new ValidacionException("Ya existe un producto con ese codigo de barras.");
        }

        if (producto.getId() <= 0) {
            productoDAO.guardar(producto);
        } else {
            productoDAO.actualizar(producto);
        }
    }

    public void eliminar(int id) {
        Producto producto = productoDAO.buscarPorId(id);
        if (producto == null) {
            throw new ValidacionException("El producto ya no existe.");
        }
        if (productoDAO.contarVentas(id) > 0) {
            throw new ValidacionException("No se puede eliminar el producto porque aparece en una venta.");
        }
        if (productoDAO.contarEntradas(id) > 0) {
            throw new ValidacionException("No se puede eliminar el producto porque aparece en una entrada de mercaderia.");
        }
        productoDAO.eliminar(id);
    }

    public static Producto crearProducto(TipoProducto tipo, int id, String codigo, String nombre,
            String marca, double precio, int existencia, Categoria categoria,
            Proveedor proveedor, LocalDate fechaVencimiento) {
        if (tipo == TipoProducto.PERECEDERO) {
            return new ProductoPerecedero(id, codigo, nombre, marca, precio, existencia,
                    categoria, proveedor, fechaVencimiento);
        }
        if (tipo == TipoProducto.EXENTO) {
            return new ProductoExento(id, codigo, nombre, marca, precio, existencia, categoria, proveedor);
        }
        return new ProductoGravado(id, codigo, nombre, marca, precio, existencia, categoria, proveedor);
    }
}

