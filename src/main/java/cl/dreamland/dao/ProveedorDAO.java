package cl.dreamland.dao;

import cl.dreamland.model.Producto;
import cl.dreamland.model.Proveedor;
import java.util.List;

public interface ProveedorDAO {

    // Retorno de todos los proveedores almacenados
    List<Proveedor> obtenerTodos() throws PersistenciaException; //SELECT

    // Guarda un proveedor nuevo con todos sus datos
    void insertar(Proveedor proveedor) throws PersistenciaException; //INSERT

    // No se añade UPDATE y DELETE porque no lo requiere la app

}
