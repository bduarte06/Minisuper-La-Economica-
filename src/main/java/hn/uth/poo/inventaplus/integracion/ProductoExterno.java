package hn.uth.poo.inventaplus.integracion;

public class ProductoExterno {

    private final String codigo;
    private final String nombre;
    private final String marca;
    private final String cantidad;

    public ProductoExterno(String codigo, String nombre, String marca, String cantidad) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.marca = marca;
        this.cantidad = cantidad;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getMarca() {
        return marca;
    }

    public String getCantidad() {
        return cantidad;
    }
}

