package cl.dreamland.model;

public abstract class Producto { // No queremos crear productos genéricos

    // Atributos datos comúnes
    private final String codigo;
    private String nombre;
    private String marca;
    private double costoCompra;
    private int stock;
    private Proveedor proveedor;
    private Estado estado;
    //protegemos los atributos mediante private aplicando encapsulamiento

    // Constructor
    public Producto (String codigo, String nombre, String marca, double costoCompra, int stock, Proveedor proveedor) {

        // Validador de codigo directamente en el constructor, ya que no se puede modificar a futuro
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo del producto es obligatorio");
        }
        this.codigo = codigo;

        // Otros setters
        setNombre(nombre);
        setMarca(marca);
        setCostoCompra(costoCompra);

        // El producto debe registrarse con al menos una unidad de stock para que siempre se inicialice con el primer estado "DISPONIBLE"
        if (stock <= 0) {
            throw new IllegalArgumentException("El stock inicial debe ser mayor a 0");
        }
        this.estado = Estado.DISPONIBLE;

        setStock(stock);
        setProveedor(proveedor);
    }

    //Getters
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getMarca() {
        return marca;
    }

    public double getCostoCompra() {
        return costoCompra;
    }

    public int getStock() {
        return stock;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public Estado getEstado() {
        return estado;
    }

    //Setters

    // El identificador no debe modificarse, por lo que no le creamos un setter


    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) { // Evita recibir valores nulos o vacíos
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }

        this.nombre = nombre;
    }

    public void setMarca(String marca) {

        if (marca == null || marca.isBlank()) { // Evita recibir valores nulos o vacíos
            throw new IllegalArgumentException("La marca del producto es obligatoria");
        }

        this.marca = marca;
    }

    public void setCostoCompra(double costoCompra) {

        if (costoCompra <= 0) { // Evita recibir costos negativos o iguales a cero
            throw new IllegalArgumentException("El costo de compra debe ser mayor a cero");
        }

        this.costoCompra = costoCompra;
    }

    public void setStock(int stock) {

        if (stock < 0) { // Evita recibir cantidades negativas
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }

        if (this.estado == Estado.DESCONTINUADO && stock > this.stock) { // Evita modificar un producto descontinuado ya estando en 0 de stock
            throw new IllegalStateException("No se puede aumentar el stock de un producto descontinuado");
        }

        this.stock = stock;

        //Actualiza el estado según la cantidad de stock
        if (this.estado != Estado.DESCONTINUADO) {
            this.estado = (stock > 0) ? Estado.DISPONIBLE : Estado.SIN_STOCK;
        }
    }

    public void setProveedor(Proveedor proveedor) {

        if (proveedor == null) { // Evita que el producto quede sin proveedor
            throw new IllegalArgumentException("El proveedor es obligatorio");
        }

        this.proveedor = proveedor;
    }

    // Método propio

    public void descontinuar() {
        this.estado = Estado.DESCONTINUADO;
    }

    //Métodos abstractos
    public abstract String getTipo(); // Devuelve el tipo según subtipo

    public abstract double calcularPrecioVenta(); // calcula el precio de la venta según porcentaje adicional dependiendo del tipo de producto


}
