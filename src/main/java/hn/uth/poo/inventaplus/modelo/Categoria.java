package hn.uth.poo.inventaplus.modelo;

import java.util.ArrayList;
import java.util.List;

public class Categoria {

    private int id;
    private String nombre;
    private String descripcion;
    private final List<Producto> productos = new ArrayList<>();

    public Categoria(int id, String nombre, String descripcion) {
        this.id = id;
        setNombre(nombre);
        this.descripcion = descripcion == null ? "" : descripcion.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoria es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion == null ? "" : descripcion.trim();
    }

    public List<Producto> getProductos() {
        return productos;
    }

    @Override
    public String toString() {
        return nombre;
    }
}

