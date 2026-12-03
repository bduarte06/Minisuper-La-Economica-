package hn.uth.poo.inventaplus.servicio;

import hn.uth.poo.inventaplus.dao.CategoriaDAO;
import hn.uth.poo.inventaplus.excepciones.ValidacionException;
import hn.uth.poo.inventaplus.modelo.Categoria;

import java.util.List;

public class CategoriaServicio {

    private final CategoriaDAO categoriaDAO;

    public CategoriaServicio(CategoriaDAO categoriaDAO) {
        this.categoriaDAO = categoriaDAO;
    }

    public List<Categoria> listar() {
        return categoriaDAO.listar();
    }

    public Categoria buscarPorId(int id) {
        return categoriaDAO.buscarPorId(id);
    }

    public void guardar(Categoria categoria) {
        if (categoria == null) {
            throw new ValidacionException("La categoria es obligatoria.");
        }
        if (categoria.getNombre() == null || categoria.getNombre().trim().isEmpty()) {
            throw new ValidacionException("Escriba el nombre de la categoria.");
        }
        if (categoriaDAO.existeNombre(categoria.getNombre(), categoria.getId())) {
            throw new ValidacionException("Ya existe una categoria con ese nombre.");
        }
        if (categoria.getId() <= 0) {
            categoriaDAO.guardar(categoria);
        } else {
            categoriaDAO.actualizar(categoria);
        }
    }

    public void eliminar(int id) {
        Categoria categoria = categoriaDAO.buscarPorId(id);
        if (categoria == null) {
            throw new ValidacionException("La categoria ya no existe.");
        }
        if (categoriaDAO.contarProductos(id) > 0) {
            throw new ValidacionException("No se puede eliminar la categoria porque tiene productos asociados.");
        }
        categoriaDAO.eliminar(id);
    }
}

