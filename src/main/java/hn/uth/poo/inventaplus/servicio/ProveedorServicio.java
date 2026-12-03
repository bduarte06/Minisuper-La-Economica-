package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.dao.ProveedorDAO;
import hn.uth.poo.inventaplus.excepciones.ValidacionException;
import hn.uth.poo.inventaplus.modelo.Proveedor;

import java.util.List;

public class ProveedorServicio {

    private final ProveedorDAO proveedorDAO;

    public ProveedorServicio(ProveedorDAO proveedorDAO) {
        this.proveedorDAO = proveedorDAO;
    }

    public List<Proveedor> listar() {
        return proveedorDAO.listar();
    }

    public Proveedor buscarPorId(int id) {
        return proveedorDAO.buscarPorId(id);
    }

    public void guardar(Proveedor proveedor) {
        if (proveedor == null) {
            throw new ValidacionException("El proveedor es obligatorio.");
        }
        if (proveedor.getNombre() == null || proveedor.getNombre().trim().isEmpty()) {
            throw new ValidacionException("Escriba el nombre del proveedor.");
        }
        if (proveedorDAO.existeNombre(proveedor.getNombre(), proveedor.getId())) {
            throw new ValidacionException("Ya existe un proveedor con ese nombre.");
        }
        if (proveedor.getId() <= 0) {
            proveedorDAO.guardar(proveedor);
        } else {
            proveedorDAO.actualizar(proveedor);
        }
    }

    public void eliminar(int id) {
        Proveedor proveedor = proveedorDAO.buscarPorId(id);
        if (proveedor == null) {
            throw new ValidacionException("El proveedor ya no existe.");
        }
        if (proveedorDAO.contarProductos(id) > 0) {
            throw new ValidacionException("No se puede eliminar el proveedor porque tiene productos asociados.");
        }
        proveedorDAO.eliminar(id);
    }
}

