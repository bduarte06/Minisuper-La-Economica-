package hn.uth.poo.inventaplus.controlador;

import hn.uth.poo.inventaplus.modelo.Categoria;
import hn.uth.poo.inventaplus.modelo.EntradaInventario;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.Proveedor;
import hn.uth.poo.inventaplus.modelo.TipoProducto;
import hn.uth.poo.inventaplus.servicio.CategoriaServicio;
import hn.uth.poo.inventaplus.servicio.EntradaServicio;
import hn.uth.poo.inventaplus.servicio.ProductoServicio;
import hn.uth.poo.inventaplus.servicio.ProveedorServicio;

import java.time.LocalDate;
import java.util.List;

public class ControladorInventario {

    private final CategoriaServicio categoriaServicio;
    private final ProveedorServicio proveedorServicio;
    private final ProductoServicio productoServicio;
    private final EntradaServicio entradaServicio;

    public ControladorInventario(CategoriaServicio categoriaServicio,
            ProveedorServicio proveedorServicio,
            ProductoServicio productoServicio,
            EntradaServicio entradaServicio) {
        this.categoriaServicio = categoriaServicio;
        this.proveedorServicio = proveedorServicio;
        this.productoServicio = productoServicio;
        this.entradaServicio = entradaServicio;
    }

    public List<Categoria> listarCategorias() {
        return categoriaServicio.listar();
    }

    public void guardarCategoria(Categoria categoria) {
        categoriaServicio.guardar(categoria);
    }

    public void eliminarCategoria(int id) {
        categoriaServicio.eliminar(id);
    }

    public List<Proveedor> listarProveedores() {
        return proveedorServicio.listar();
    }

    public void guardarProveedor(Proveedor proveedor) {
        proveedorServicio.guardar(proveedor);
    }

    public void eliminarProveedor(int id) {
        proveedorServicio.eliminar(id);
    }

    public List<Producto> listarProductos() {
        return productoServicio.listar();
    }

    public Producto buscarProducto(int id) {
        return productoServicio.buscarPorId(id);
    }

    public void guardarProducto(Producto producto) {
        productoServicio.guardar(producto);
    }

    public void eliminarProducto(int id) {
        productoServicio.eliminar(id);
    }

    public Producto crearProducto(TipoProducto tipo, int id, String codigo, String nombre,
            String marca, double precio, int existencia, Categoria categoria,
            Proveedor proveedor, LocalDate fechaVencimiento) {
        return ProductoServicio.crearProducto(tipo, id, codigo, nombre, marca, precio,
                existencia, categoria, proveedor, fechaVencimiento);
    }

    public List<EntradaInventario> listarEntradas() {
        return entradaServicio.listarRecientes();
    }

    public int registrarEntrada(int productoId, int proveedorId, int cantidad,
            double costoUnitario, LocalDate fecha) {
        return entradaServicio.registrar(productoId, proveedorId, cantidad, costoUnitario, fecha);
    }
}

