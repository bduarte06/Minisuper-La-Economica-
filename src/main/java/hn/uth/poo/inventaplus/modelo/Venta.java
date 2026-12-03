package hn.uth.poo.inventaplus.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Venta {

    private int numero;
    private LocalDateTime fecha;
    private final List<DetalleVenta> detalles = new ArrayList<>();
    private int unidades;
    private double subtotal;
    private double descuento;
    private double impuesto;
    private double total;

    public Venta(LocalDateTime fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la venta es obligatoria.");
        }
        this.fecha = fecha;
    }

    public Venta(int numero, LocalDateTime fecha, int unidades,
            double subtotal, double descuento, double impuesto, double total) {
        this(fecha);
        this.numero = numero;
        this.unidades = unidades;
        this.subtotal = Dinero.redondear(subtotal);
        this.descuento = Dinero.redondear(descuento);
        this.impuesto = Dinero.redondear(impuesto);
        this.total = Dinero.redondear(total);
    }

    public void agregarDetalle(DetalleVenta detalle) {
        if (detalle == null) {
            throw new IllegalArgumentException("El detalle no puede ser nulo.");
        }
        detalles.add(detalle);
        recalcularTotales();
    }

    private void recalcularTotales() {
        int nuevasUnidades = 0;
        double nuevoSubtotal = 0;
        double nuevoDescuento = 0;
        double nuevoImpuesto = 0;
        double nuevoTotal = 0;
        for (DetalleVenta detalle : detalles) {
            nuevasUnidades += detalle.getCantidad();
            nuevoSubtotal += detalle.getSubtotal();
            nuevoDescuento += detalle.getDescuento();
            nuevoImpuesto += detalle.getImpuesto();
            nuevoTotal += detalle.getTotal();
        }
        this.unidades = nuevasUnidades;
        this.subtotal = Dinero.redondear(nuevoSubtotal);
        this.descuento = Dinero.redondear(nuevoDescuento);
        this.impuesto = Dinero.redondear(nuevoImpuesto);
        this.total = Dinero.redondear(nuevoTotal);
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<DetalleVenta> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    public int getUnidades() {
        return unidades;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDescuento() {
        return descuento;
    }

    public double getImpuesto() {
        return impuesto;
    }

    public double getTotal() {
        return total;
    }

    public int getCantidadLineas() {
        return detalles.size();
    }
}

