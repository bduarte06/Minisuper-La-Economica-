package hn.uth.poo.inventaplus.modelo;

public class ProductoGravado extends Producto {

    public static final double TASA_ISV = 0.15;

    public ProductoGravado(int id, String codigoBarra, String nombre, String marca,
            double precio, int existencia, Categoria categoria, Proveedor proveedor) {
        super(id, codigoBarra, nombre, marca, precio, existencia, categoria, proveedor);
    }

    @Override
    public TipoProducto getTipo() {
        return TipoProducto.GRAVADO;
    }

    @Override
    public double calcularDescuento() {
        return 0.0;
    }

    @Override
    public double calcularImpuesto() {
        return Dinero.redondear(getPrecio() * TASA_ISV);
    }

    @Override
    public double calcularPrecioFinal() {
        return Dinero.redondear(getPrecio() + calcularImpuesto());
    }

    @Override
    public String toString() {
        return super.toString() + " - Gravado";
    }
}

