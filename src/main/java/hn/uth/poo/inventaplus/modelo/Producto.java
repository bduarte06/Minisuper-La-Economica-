package hn.uth.poo.inventaplus.modelo;

import java.time.LocalDate;
import java.util.Objects;

public abstract class Producto implements Facturable {

    private int id;
    private String codigoBarra;
    private String nombre;
    private String marca;
    private double precio;
    private int existencia;
    private Categoria categoria;
    private Proveedor proveedor;

    protected Producto(int id, String codigoBarra, String nombre, String marca,
            double precio, int existencia, Categoria categoria, Proveedor proveedor) {
        this.id = id;
        setCodigoBarra(codigoBarra);
        setNombre(nombre);
        setMarca(marca);
        setPrecio(precio);
        setExistencia(existencia);
        setCategoria(categoria);
        setProveedor(proveedor);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoBarra() {
        return codigoBarra;
    }

    public final void setCodigoBarra(String codigoBarra) {
        if (codigoBarra == null || codigoBarra.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo de barras es obligatorio.");
        }
        this.codigoBarra = codigoBarra.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) {
        this.marca = marca == null ? "" : marca.trim();
    }

    public double getPrecio() {
        return precio;
    }

    public final void setPrecio(double precio) {
        if (precio < 0 || Double.isNaN(precio) || Double.isInfinite(precio)) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        this.precio = Dinero.redondear(precio);
    }

    public int getExistencia() {
        return existencia;
    }

    public final void setExistencia(int existencia) {
        if (existencia < 0) {
            throw new IllegalArgumentException("La existencia no puede ser negativa.");
        }
        this.existencia = existencia;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public final void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoria es obligatoria.");
        }
        this.categoria = categoria;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public final void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public abstract TipoProducto getTipo();

    public LocalDate getFechaVencimiento() {
        return null;
    }

    public Long getDiasParaVencer() {
        return null;
    }

    public boolean estaVencido() {
        return false;
    }

    public String getEstadoVencimiento() {
        return "";
    }

    @Override
    public String toString() {
        return nombre + " (" + codigoBarra + ")";
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Producto)) {
            return false;
        }
        Producto producto = (Producto) otro;
        if (id > 0 && producto.id > 0) {
            return id == producto.id;
        }
        return codigoBarra.equalsIgnoreCase(producto.codigoBarra);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoBarra.toLowerCase());
    }
}

