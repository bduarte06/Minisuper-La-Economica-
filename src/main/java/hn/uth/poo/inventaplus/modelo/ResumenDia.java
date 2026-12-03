package hn.uth.poo.inventaplus.modelo;

import java.time.LocalDate;

public class ResumenDia {

    private final LocalDate fecha;
    private final int ventas;
    private final int unidades;
    private final double subtotal;
    private final double descuento;
    private final double impuesto;
    private final double total;

    public ResumenDia(LocalDate fecha, int ventas, int unidades,
            double subtotal, double descuento, double impuesto, double total) {
        this.fecha = fecha;
        this.ventas = ventas;
        this.unidades = unidades;
        this.subtotal = Dinero.redondear(subtotal);
        this.descuento = Dinero.redondear(descuento);
        this.impuesto = Dinero.redondear(impuesto);
        this.total = Dinero.redondear(total);
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getVentas() {
        return ventas;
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

    public boolean estaVacio() {
        return ventas == 0;
    }
}

