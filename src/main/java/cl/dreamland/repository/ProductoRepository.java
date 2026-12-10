package cl.dreamland.repository;

import cl.dreamland.dao.MySQLProductoDAO;
import cl.dreamland.dao.PersistenciaException;
import cl.dreamland.dao.ProductoDAO;
import cl.dreamland.model.Consola;
import cl.dreamland.model.Estado;
import cl.dreamland.model.Producto;
import cl.dreamland.model.Videojuego;

import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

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
    // ELIMINAR PRODUCTO
    public void eliminar(Producto producto) throws PersistenciaException {

        // Comprueba que se haya seleccionado un producto.
        if(producto == null){
            throw new IllegalArgumentException("Debe seleccionar un producto");
        }

        // El DAO elimina el producto utilizando su ID.
        this.dao.eliminar(producto.getIdProducto());
    }
    // DESCONTINUAR PRODUCTO
    public void descontinuar(Producto producto) throws PersistenciaException {

        // Comprueba que se haya seleccionado un producto.
        if(producto == null){
            throw new IllegalArgumentException("Debe seleccionar un producto");
        }

        // Recupera el producto original desde MySQL.
        Producto existente = buscarPorCodigo(producto.getCodigo());

        if(existente == null){
            throw new IllegalArgumentException("El producto no existe");
        }

        // Evita descontinuar un producto que ya lo está.
        if(existente.getEstado() == Estado.DESCONTINUADO){
            throw new IllegalArgumentException("El producto ya está descontinuado");
        }

        // Cambia el estado del producto.
        existente.descontinuar();

        // Guarda el cambio en MySQL.
        actualizar(existente);
    }
    // BUSCAR PRODUCTOS SIN FILTRAR POR TIPO
    public List<Producto> buscar(String texto) throws PersistenciaException {

        // Busca entre todos los tipos de productos.
        return buscar(texto, "Todos");
    }

    // BUSCAR PRODUCTOS Y FILTRAR POR TIPO
    public List<Producto> buscar(String texto, String tipo)
            throws PersistenciaException {

        // Lista donde guardaremos los productos encontrados.
        List<Producto> resultado = new ArrayList<>();

        // Convierte el texto a minúsculas para facilitar la búsqueda.
        String busqueda = texto.trim().toLowerCase(Locale.ROOT);

        for(Producto producto : listar()){

            // Comprueba si coincide el código del producto.
            boolean coincideCodigo = producto.getCodigo()
                    .toLowerCase(Locale.ROOT).contains(busqueda);

            // Comprueba si coincide el nombre del proveedor.
            boolean coincideProveedor = producto.getProveedor()
                    .getNombreEmpresa()
                    .toLowerCase(Locale.ROOT).contains(busqueda);

            // Comprueba si coincide el tipo seleccionado.
            boolean coincideTipo = "Todos".equals(tipo)
                    || producto.getTipo().equals(tipo);

            // Agrega el producto si cumple la búsqueda y el filtro.
            if((coincideCodigo || coincideProveedor) && coincideTipo){
                resultado.add(producto);
            }
        }

        return resultado;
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
