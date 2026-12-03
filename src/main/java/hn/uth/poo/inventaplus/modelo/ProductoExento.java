package hn.uth.poo.inventaplus.modelo;

public class ProductoExento extends Producto {

    public ProductoExento(int id, String codigoBarra, String nombre, String marca,
            double precio, int existencia, Categoria categoria, Proveedor proveedor) {
        super(id, codigoBarra, nombre, marca, precio, existencia, categoria, proveedor);
    }

    @Override
    public TipoProducto getTipo() {
        return TipoProducto.EXENTO;
    }

    @Override
    public double calcularDescuento() {
        return 0.0;
    }

    @Override
    public double calcularImpuesto() {
        return 0.0;
    }

    @Override
    public double calcularPrecioFinal() {
        return Dinero.redondear(getPrecio());
    }

    @Override
    public String toString() {
        return super.toString() + " - Exento";
    }
}

