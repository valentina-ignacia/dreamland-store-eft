package cl.dreamland.repository;

import cl.dreamland.dao.MySQLProductoDAO;
import cl.dreamland.dao.PersistenciaException;
import cl.dreamland.dao.ProductoDAO;
import cl.dreamland.model.Consola;
import cl.dreamland.model.Estado;
import cl.dreamland.model.Producto;
import cl.dreamland.model.Videojuego;

import java.util.List;

public class ProductoRepository {

    //ATRIBUTOS

    //DAO encargado de guardar y recuperar productos
    private final ProductoDAO dao;

    //Cantidad máxima de productos permitidos por tipo R3
    private static final int MAX_VIDEOJUEGOS = 100;
    private static final int MAX_CONSOLAS = 30;

    //Constructoreees
    public ProductoRepository() {
        //Se crea el DAO de MySQL y llama al segundo constructor
        this(new MySQLProductoDAO());
    }

    public ProductoRepository(ProductoDAO dao) {
        //Guarda el DAO recibido para utilizarlo en los métodos
        this.dao = dao;
    }

    //Listar productos
    public List<Producto> listar() throws PersistenciaException {
        // Solicita al DAO todos los productos registrados en MySQL
        return this.dao.obtenerTodos();
    }

    //BUSCAR PRODUCTO POR CÓDIGO
    public Producto buscarPorCodigo(String codigo) throws PersistenciaException {

        //Recorre todos los productos registrados
        for (Producto producto : listar()) {
            //comprueba si el código coincide con el que buscamos
            if (producto.getCodigo().equalsIgnoreCase(codigo)) {
                return producto;
            }
        }

        return null; // Si no encuentra el producto, devuelve null
    }

    //registrar producto
    public void registrar (Producto producto) throws PersistenciaException {

        //Comprueba que el código no esté registrado
        if(buscarPorCodigo(producto.getCodigo()) != null) {
            throw new IllegalArgumentException("El código del producto ya existe");
        }

        //Comprueba que el producto se registre en el primer estado.
        if (producto.getEstado() != Estado.DISPONIBLE) {
            throw new IllegalArgumentException("El producto debe registrarse con stock disponible");
        }

        //Comprueba que exista capacidad para registrar el producto (R3)
        validarCapacidad(producto);

        // Si supera todas las validaciones, el DAO guarda el producto
        this.dao.insertar(producto);

    }

    //validar capacidad por tipo (R3)
    private void validarCapacidad(Producto producto) throws PersistenciaException {

        //Contadores de productos no descontinuados
        int cantidadVideojuegos = 0;
        int cantidadConsolas = 0;

        //Recorre todos lo sproductos registrados.
        for (Producto p: listar()) {
            //Solo cuenta los productos que no están descontinuados
            if (p.getEstado() != Estado.DESCONTINUADO) {
                if (p instanceof Videojuego){
                    cantidadVideojuegos++;
                } else if (p instanceof Consola){
                    cantidadConsolas++;
                }
            }
        }
        //comprueba si se alcanzó el límite de videojuegos
        if (producto instanceof Videojuego && cantidadVideojuegos >= MAX_VIDEOJUEGOS) {
            throw new IllegalArgumentException("Se alcanzó el máximo de 100 videojuegos");
        }

        //comprueba si se alcanzó el límite de consolas
        if (producto instanceof Consola && cantidadConsolas >= MAX_CONSOLAS) {
            throw new IllegalArgumentException("Se alcanzó el máximo de 30 consolas");
        }

    }

    //ACTUALIZAR PRODUCTO
    public void actualizar(Producto producto) throws PersistenciaException {

        //Busca el producto original mediante su código
        Producto existente = buscarPorCodigo(producto.getCodigo());

        //Comprueba que el producto exista
        if (existente == null) {
            throw new IllegalArgumentException("El producto no existe");
        }

        //Comprueba que corresponda el mismo producto registrado
        if (existente.getIdProducto() != producto.getIdProducto()) {
            throw new IllegalArgumentException("El identificador del producto no coincide");
        }

        //Impide cambiar el tipo del producto
        if (!existente.getClass().equals(producto.getClass())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo de producto");
        }

        //Impide reactivar un producto descontinuado
        if (existente.getEstado() == Estado.DESCONTINUADO && producto.getEstado() != Estado.DESCONTINUADO) {
            throw new IllegalArgumentException("No se puede reactivar un producto descontinuado");
        }

        //Le entrega el producto al DAO para actualizarlo en MySQL
        this.dao.actualizar(producto);

    }


}
