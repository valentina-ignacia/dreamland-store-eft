package cl.dreamland.repository;


import cl.dreamland.dao.PersistenciaException;
import cl.dreamland.dao.ProductoDAO;
import cl.dreamland.model.Consola;
import cl.dreamland.model.Estado;
import cl.dreamland.model.Producto;
import cl.dreamland.model.Videojuego;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ProductoRepository {

    //ATRIBUTOS

    //DAO encargado de guardar y recuperar productos
    private final ProductoDAO dao;

    //Con esto se almacenará los productos recuperados desde MySQL
    private final ObservableList<Producto> productos =
            FXCollections.observableArrayList();

    //Cantidad máxima de productos permitidos por tipo R3
    private static final int MAX_VIDEOJUEGOS = 100;
    private static final int MAX_CONSOLAS = 30;

    public ProductoRepository(ProductoDAO dao) {
        //Guarda el DAO recibido para utilizarlo en los métodos
        this.dao = dao;
    }

    //Listar productos
    public void cargar() throws PersistenciaException{
        productos.setAll(dao.obtenerTodos()); // Reemplaza el contenido de la conección observable con el productos recuperados
    }

    public ObservableList<Producto> listar() {
        return productos; // retorna la colección observable que contiene los productos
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

    // VALIDAR REGISTRO
    public void validarRegistro(Producto producto)
            throws PersistenciaException {

        // Comprueba que el código no esté registrado.
        if(buscarPorCodigo(producto.getCodigo()) != null){
            throw new IllegalArgumentException(
                    "El código del producto ya existe"
            );
        }

        // Comprueba que se registre en el primer estado.
        if(producto.getEstado() != Estado.DISPONIBLE){
            throw new IllegalArgumentException(
                    "El producto debe registrarse con stock disponible"
            );
        }

        // Comprueba la capacidad máxima por tipo.
        validarCapacidad(producto);
    }


    // REGISTRAR PRODUCTO
    public void registrar(Producto producto)
            throws PersistenciaException {

        // Comprueba las reglas antes de guardar.
        validarRegistro(producto);

        // El DAO guarda el producto en MySQL.
        this.dao.insertar(producto);

        cargar();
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

        cargar();

    }
    // ELIMINAR PRODUCTO
    public void eliminar(Producto producto) throws PersistenciaException {

        // Comprueba que se haya seleccionado un producto.
        if(producto == null){
            throw new IllegalArgumentException("Debe seleccionar un producto");
        }

        // El DAO elimina el producto utilizando su ID.
        eliminar(producto.getIdProducto());

    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
        cargar();
    }

    // DESCONTINUAR PRODUCTO
    public void descontinuar(Producto producto) throws PersistenciaException {

        // Comprueba que se haya seleccionado un producto.
        if(producto == null){
            throw new IllegalArgumentException("Debe seleccionar un producto");
        }

        // Busca el producto original en la colección
        Producto existente = buscarPorCodigo(producto.getCodigo());

        if(existente == null){
            throw new IllegalArgumentException("El producto no existe");
        }

        // Evita descontinuar un producto que ya lo está.
        if(existente.getEstado() == Estado.DESCONTINUADO){
            throw new IllegalArgumentException("El producto ya está descontinuado");
        }

        // Crea una copia del producto para no modificar el original.
        Producto copia;

        if (existente instanceof Videojuego videojuego) {

            copia = new Videojuego(
                    videojuego.getCodigo(),
                    videojuego.getNombre(),
                    videojuego.getMarca(),
                    videojuego.getCostoCompra(),
                    videojuego.getStock(),
                    videojuego.getProveedor(),
                    videojuego.getPlataforma(),
                    videojuego.getGenero()
            );

        } else {

            Consola consola = (Consola) existente;

            copia = new Consola(
                    consola.getCodigo(),
                    consola.getNombre(),
                    consola.getMarca(),
                    consola.getCostoCompra(),
                    consola.getStock(),
                    consola.getProveedor(),
                    consola.getTipoConsola(),
                    consola.getAlmacenamiento()
            );
        }

        // Conserva el identificador original.
        copia.setIdProducto(existente.getIdProducto());

        // Cambia el estado de la copia.
        copia.descontinuar();

        // Guarda el cambio en MySQL y actualiza la colección.
        actualizar(copia);
    }



    // CONTAR PRODUCTOS REGISTRADOS
    public int contarProductos() throws PersistenciaException {

        // Devuelve la cantidad total de registros.
        return listar().size();
    }

    // CALCULAR VALOR TOTAL
    public double calcularValorTotal() throws PersistenciaException {

        double total = 0;

        // Suma el precio de venta de todos los productos.
        for(Producto producto : listar()){
            total += producto.calcularPrecioVenta();
        }

        return total;
    }
}
