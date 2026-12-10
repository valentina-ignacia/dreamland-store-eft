package cl.dreamland.model;

public class Proveedor {

    // Atributos
    private int idProveedor;
    private String nombreEmpresa;
    private String telefono;
    private String correoElectronico;

    // Constructor
    public Proveedor(String nombreEmpresa, String telefono, String correoElectronico) {
        setNombreEmpresa(nombreEmpresa);
        setTelefono(telefono);
        setCorreoElectronico(correoElectronico);
    }

    // Setters
    public void setIdProveedor(int idProveedor) {
        if (idProveedor <= 0) {
            throw new IllegalArgumentException("El ID del proveedor debe ser mayor a cero");
        }

        this.idProveedor = idProveedor;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        if (nombreEmpresa == null || nombreEmpresa.isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio");
        }

        this.nombreEmpresa = nombreEmpresa;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("[29][0-9]{8}")) { // Asegura que empiece con 2 o 9, que continúe con 8 dígitos más
            throw new IllegalArgumentException("El teléfono debe contener 9 dígitos con su prefijo");
        }

        this.telefono = telefono;
    }

    public void setCorreoElectronico(String correoElectronico){
        if (correoElectronico == null || correoElectronico.isBlank() // Asegura que no esté vacío, que contenga "@", "." y que no contenga espacios
            || !correoElectronico.contains("@")
            || !correoElectronico.contains(".")
            || correoElectronico.contains(" ")){
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido");
        }

        this.correoElectronico = correoElectronico;
    }

    //Getters
    public int getIdProveedor() {
        return idProveedor;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    // Devuelve el nombre que se mostrará en el ChoiceBox.
    @Override
    public String toString(){
        return nombreEmpresa;
    }
}
