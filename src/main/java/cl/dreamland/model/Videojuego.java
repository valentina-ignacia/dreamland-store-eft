package cl.dreamland.model;

public class Videojuego extends Producto implements Garantizable{

    // Atributos videojuego
    private String plataforma;
    private String genero;

    // Constructor
    public Videojuego(String codigo, String nombre, String marca, double costoCompra,
                      int stock, Proveedor proveedor, String plataforma, String genero) {
        //atributos superclase
        super(codigo, nombre, marca, costoCompra, stock, proveedor);

        //validación de código según formato específico
        validarCodigo(codigo);

        //atributos propios
        setPlataforma(plataforma);
        setGenero(genero);
    }

    //Getters
    public String getPlataforma() {
        return plataforma;
    }

    public String getGenero() {
        return genero;
    }

    //Setters
    public void setPlataforma(String plataforma) {

        if (plataforma == null || plataforma.isBlank()) { //Impide que se asigne una plataforma vacía
            throw new IllegalArgumentException("La plataforma es obligatoria");
        }

        this.plataforma = plataforma;
    }

    public void setGenero(String genero) {

        if (genero == null || genero.isBlank()) { //Impide que se asigne un género vacío
            throw new IllegalArgumentException("El género es obligatorio");
        }

        this.genero = genero;
    }

    //Método para validar el formato del código
    private void validarCodigo(String codigo) {
        if (!codigo.startsWith("VID-") || codigo.length() != 8) { //Verifica que el codigo empiece con "VID-" y que tenga 8 carácteres
            throw new IllegalArgumentException("El código del videojuego debe tener formato VID-0000");
        }
    }

    //Métodos heredados
    @Override
    public String getTipo() {
        return "Videojuego";
    }

    @Override
    public double calcularPrecioVenta() {
        return getCostoCompra() * 1.30;
    }

    //Método Interfaz
    @Override
    public int obtenerMesesGarantia() {
        return 6;
    }



}
