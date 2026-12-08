package cl.dreamland.model;

public class Consola extends Producto implements Garantizable {

    // Atributos propios de la consola
    private TipoConsola tipoConsola; // listado de enum (portátil, híbrida o de sobremesa)
    private int almacenamiento; //en GB

    // Constructor
    public Consola(String codigo, String nombre, String marca, double costoCompra,
                   int stock, Proveedor proveedor, TipoConsola tipoConsola, int almacenamiento) {

        // Atributos heredados de Producto
        super(codigo, nombre, marca, costoCompra, stock, proveedor);

        // Validación del código según el formato de consola
        validarCodigo(codigo);

        // Atributos propios
        setTipoConsola(tipoConsola);
        setAlmacenamiento(almacenamiento);
    }

    // Getters
    public TipoConsola getTipoConsola() {
        return tipoConsola;
    }

    public int getAlmacenamiento() {
        return almacenamiento;
    }

    // Setters
    public void setTipoConsola(TipoConsola tipoConsola) {

        if (tipoConsola == null) {
            throw new IllegalArgumentException("El tipo de consola es obligatorio");
        }

        this.tipoConsola = tipoConsola;
    }

    public void setAlmacenamiento(int almacenamiento) {

        if (almacenamiento <= 0) {
            throw new IllegalArgumentException("El almacenamiento debe ser mayor a cero");
        }

        this.almacenamiento = almacenamiento;
    }

    // Método para validar el formato del código
    private void validarCodigo(String codigo) {

        if (!codigo.matches("CON-[0-9]{4}")) { // .matches() comprueba que un texto cumpla con un determinado formato
            throw new IllegalArgumentException("El código de la consola debe tener formato CON-0000");
        }
    }

    // Métodos heredados
    @Override
    public String getTipo() {
        return "Consola";
    }

    @Override
    public double calcularPrecioVenta() {
        return getCostoCompra() * 1.20;
    }

    // Método de la interfaz
    @Override
    public int obtenerMesesGarantia() {
        return 12;
    }

}