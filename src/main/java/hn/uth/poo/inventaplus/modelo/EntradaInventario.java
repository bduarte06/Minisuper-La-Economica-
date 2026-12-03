package hn.uth.poo.inventaplus.modelo;

import java.time.LocalDate;

public class EntradaInventario {

    private int id;
    private Producto producto;
    private Proveedor proveedor;
    private int cantidad;
    private double costoUnitario;
    private LocalDate fecha;

    public EntradaInventario(int id, Producto producto, Proveedor proveedor,
            int cantidad, double costoUnitario, LocalDate fecha) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }
        if (proveedor == null) {
            throw new IllegalArgumentException("El proveedor es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        if (costoUnitario < 0) {
            throw new IllegalArgumentException("El costo no puede ser negativo.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
        this.id = id;
        this.producto = producto;
        this.proveedor = proveedor;
        this.cantidad = cantidad;
        this.costoUnitario = Dinero.redondear(costoUnitario);
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getTotal() {
        return Dinero.redondear(costoUnitario * cantidad);
    }
}

