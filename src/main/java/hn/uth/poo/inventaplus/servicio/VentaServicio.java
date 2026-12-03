package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.dao.VentaDAO;
import hn.uth.poo.inventaplus.excepciones.ValidacionException;
import hn.uth.poo.inventaplus.modelo.DetalleVenta;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.ResumenDia;
import hn.uth.poo.inventaplus.modelo.Venta;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VentaServicio {

    private final ProductoDAO productoDAO;
    private final VentaDAO ventaDAO;

    public VentaServicio(ProductoDAO productoDAO, VentaDAO ventaDAO) {
        this.productoDAO = productoDAO;
        this.ventaDAO = ventaDAO;
    }

    public List<Producto> listarProductos() {
        return productoDAO.listar();
    }

    public Venta registrarVenta(List<DetalleVenta> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            throw new ValidacionException("Agregue al menos un producto a la venta.");
        }

        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (DetalleVenta detalle : carrito) {
            if (detalle == null || detalle.getProducto() == null) {
                throw new ValidacionException("Hay un producto invalido en la venta.");
            }
            if (detalle.getCantidad() <= 0) {
                throw new ValidacionException("La cantidad de " + detalle.getProducto().getNombre() + " debe ser mayor que cero.");
            }
            int id = detalle.getProducto().getId();
            Integer anterior = cantidades.get(id);
            cantidades.put(id, (anterior == null ? 0 : anterior) + detalle.getCantidad());
        }

        Venta venta = new Venta(LocalDateTime.now());
        for (Map.Entry<Integer, Integer> item : cantidades.entrySet()) {
            Producto producto = productoDAO.buscarPorId(item.getKey());
            if (producto == null) {
                throw new ValidacionException("Uno de los productos ya no existe.");
            }
            if (producto.estaVencido()) {
                throw new ValidacionException("El producto " + producto.getNombre()
                        + " esta vencido (" + producto.getEstadoVencimiento()
                        + "). No se puede vender.");
            }
            if (producto.getExistencia() < item.getValue()) {
                throw new ValidacionException("No hay existencia suficiente de " + producto.getNombre()
                        + ". Disponible: " + producto.getExistencia()
                        + ", solicitado: " + item.getValue() + ".");
            }
            venta.agregarDetalle(new DetalleVenta(producto, item.getValue()));
        }

        ventaDAO.guardar(venta);
        return venta;
    }

    public List<Venta> ventasDelDia(LocalDate fecha) {
        return ventaDAO.listarDelDia(fecha);
    }

    public ResumenDia resumenDelDia(LocalDate fecha) {
        return ventaDAO.resumenDelDia(fecha);
    }
}

