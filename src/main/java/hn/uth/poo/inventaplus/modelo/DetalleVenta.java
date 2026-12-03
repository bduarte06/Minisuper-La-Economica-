package hn.uth.poo.inventaplus.modelo;

public class DetalleVenta {

    private final Producto producto;
    private final int cantidad;
    private final double precioUnitario;
    private final double subtotal;
    private final double descuento;
    private final double impuesto;
    private final double total;

    public DetalleVenta(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.producto = producto;
        this.cantidad = cantidad;

        Facturable facturable = producto;
        this.precioUnitario = Dinero.redondear(facturable.calcularPrecioFinal());
        this.subtotal = Dinero.redondear(producto.getPrecio() * cantidad);
        this.descuento = Dinero.redondear(facturable.calcularDescuento() * cantidad);
        this.impuesto = Dinero.redondear(facturable.calcularImpuesto() * cantidad);
        this.total = Dinero.redondear(facturable.calcularPrecioFinal() * cantidad);
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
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
}

