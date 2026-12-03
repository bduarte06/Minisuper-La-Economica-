package hn.uth.poo.inventaplus.modelo;

import java.util.ArrayList;
import java.util.List;

public class Proveedor {

    private int id;
    private String nombre;
    private String telefono;
    private String correo;
    private String direccion;
    private final List<Producto> productos = new ArrayList<>();

    public Proveedor(int id, String nombre, String telefono, String correo, String direccion) {
        this.id = id;
        setNombre(nombre);
        this.telefono = telefono == null ? "" : telefono.trim();
        this.correo = correo == null ? "" : correo.trim();
        this.direccion = direccion == null ? "" : direccion.trim();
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
            throw new IllegalArgumentException("El nombre del proveedor es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono == null ? "" : telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo == null ? "" : correo.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion == null ? "" : direccion.trim();
    }

    public List<Producto> getProductos() {
        return productos;
    }

    @Override
    public String toString() {
        return nombre;
    }
}

