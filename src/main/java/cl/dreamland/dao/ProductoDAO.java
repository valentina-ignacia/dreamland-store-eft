package cl.dreamland.dao;

import cl.dreamland.model.Producto;
import java.util.List;

// operaciones de almacenamiento

public interface ProductoDAO {

    // Retorno de todos lo sproductos almacenados
    List<Producto> obtenerTodos() throws PersistenciaException;

    // Guarda un producto nuevo con todos sus datos
    void insertar(Producto producto) throws PersistenciaException;

    // Modifica todos los datos del producto
    void actualizar(Producto producto) throws PersistenciaException;

    // Elimina un producto con el id indicado
    void eliminar(int id) throws PersistenciaException;

}
