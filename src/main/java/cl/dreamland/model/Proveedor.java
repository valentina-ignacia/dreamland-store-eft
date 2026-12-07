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
    public void setNombreEmpresa(String nombreEmpresa) {
        if (nombreEmpresa == null || nombreEmpresa.isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio");
        }

        this.nombreEmpresa = nombreEmpresa;
    }
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\+56[2-9]\\d{8}")) {
            throw new IllegalArgumentException("El teléfono debe tener un formato chileno válido (+56 y 9 dígitos)");
        }

        this.telefono = telefono;
    }
    public void setCorreoElectronico(String correoElectronico){
        if (correoElectronico == null || correoElectronico.isBlank()
            || !correoElectronico.contains("@")
            || !correoElectronico.contains(".")
            || correoElectronico.contains(" ")){
            throw new IllegalArgumentException("El coreo electronico no tiene un formato valido");
        }
        this.correoElectronico = correoElectronico;
    }

}
