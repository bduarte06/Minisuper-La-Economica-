package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.dao.ProductoDAO;
import hn.uth.poo.inventaplus.dao.VentaDAO;
import hn.uth.poo.inventaplus.modelo.Producto;
import hn.uth.poo.inventaplus.modelo.ResumenDia;
import hn.uth.poo.inventaplus.modelo.Venta;

import java.time.LocalDate;
import java.util.List;

public class ConsultaServicio {

    private final ProductoDAO productoDAO;
    private final VentaDAO ventaDAO;

    public ConsultaServicio(ProductoDAO productoDAO, VentaDAO ventaDAO) {
        this.productoDAO = productoDAO;
        this.ventaDAO = ventaDAO;
    }

    public List<Venta> ventasDelDia() {
        return ventaDAO.listarDelDia(LocalDate.now());
    }

    public ResumenDia resumenDelDia() {
        return ventaDAO.resumenDelDia(LocalDate.now());
    }

    public List<Producto> productosBajaExistencia(int limite) {
        return productoDAO.listarBajaExistencia(limite);
    }

    public List<Producto> productosProximosAVencer(int dias) {
        return productoDAO.listarProximosAVencer(dias);
    }

    public List<Producto> productosVencidos() {
        return productoDAO.listarVencidos();
    }
}

