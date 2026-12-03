package hn.uth.poo.inventaplus.controlador;

import hn.uth.poo.inventaplus.modelo.DetalleVenta;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.ResumenDia;
import hn.uth.poo.inventaplus.modelo.Venta;
import hn.uth.poo.inventaplus.servicio.ConsultaServicio;
import hn.uth.poo.inventaplus.servicio.VentaServicio;

import java.util.List;

public class ControladorVentas {

    private final VentaServicio ventaServicio;
    private final ConsultaServicio consultaServicio;

    public ControladorVentas(VentaServicio ventaServicio, ConsultaServicio consultaServicio) {
        this.ventaServicio = ventaServicio;
        this.consultaServicio = consultaServicio;
    }

    public List<Producto> listarProductos() {
        return ventaServicio.listarProductos();
    }

    public Venta registrarVenta(List<DetalleVenta> carrito) {
        return ventaServicio.registrarVenta(carrito);
    }

    public List<Venta> ventasDelDia() {
        return consultaServicio.ventasDelDia();
    }

    public ResumenDia resumenDelDia() {
        return consultaServicio.resumenDelDia();
    }

    public List<Producto> productosBajaExistencia(int limite) {
        return consultaServicio.productosBajaExistencia(limite);
    }

    public List<Producto> productosProximosAVencer(int dias) {
        return consultaServicio.productosProximosAVencer(dias);
    }

    public List<Producto> productosVencidos() {
        return consultaServicio.productosVencidos();
    }
}

