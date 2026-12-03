package hn.uth.poo.inventaplus.dao;

import java.util.List;

public interface Repositorio<T, ID> {

    List<T> listar();

    T buscarPorId(ID id);

    void guardar(T entidad);

    void actualizar(T entidad);

    void eliminar(ID id);
}

