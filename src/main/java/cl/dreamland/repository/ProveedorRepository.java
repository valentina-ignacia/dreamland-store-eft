package cl.dreamland.repository;

import cl.dreamland.dao.MySQLProveedorDAO;
import cl.dreamland.dao.PersistenciaException;
import cl.dreamland.dao.ProveedorDAO;
import cl.dreamland.model.Proveedor;

import java.util.List;

public class ProveedorRepository {

    //Atributo
    private final ProveedorDAO dao; // DAO que se utilizará para guardar y recuperar proveedores, no se puede cambiar una vez asignado

    //Constructores
    public ProveedorRepository() { //Se crea DAO de MySQL y se lo entrega al segund constructor
        this(new MySQLProveedorDAO());
    }

    public ProveedorRepository(ProveedorDAO dao){ // Guarda el dao recibido en el atributo de la clase
        this.dao = dao;
    }

    // LISTAR PROVEEDORES
    public List<Proveedor> listar() throws PersistenciaException { // Devuelve una lista con todos los proveedores registrados
        return this.dao.obtenerTodos(); // Le pide al DAO que recupere los proveedores de MySQL
    }

    // REGISTRAR PROVEEDOR
    public void registrar(Proveedor proveedor) throws PersistenciaException { // Recibe el proveedor que queremos registrar
        this.dao.insertar(proveedor); //Le entrega el proveedor al DAO para guardarlo en MySQL
    }



}
