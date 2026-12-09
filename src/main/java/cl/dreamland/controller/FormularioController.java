package cl.dreamland.controller;

import cl.dreamland.model.Proveedor;
import cl.dreamland.model.TipoConsola;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class FormularioController {

    // ATRIBUTOS //

    // Header
    @FXML private Label titutoFormularioLabel;

    //Datos generales
    @FXML private ChoiceBox<String> tipoChoice;
    @FXML private TextField codigoField;
    @FXML private TextField nombreField;
    @FXML private TextField marcaField;
    @FXML private TextField costoCompraField;
    @FXML private TextField stockField;

    //Datos videojuegos
    @FXML private VBox videojuegoVBox;
    @FXML private TextField plataformaField;
    @FXML private TextField generoField;

    //Datos consola
    @FXML private VBox consolaVBox;
    @FXML private ChoiceBox<TipoConsola> tipoConsolaChoice;
    @FXML private TextField almacenamientoField;

    //Selección del proveedor
    @FXML private RadioButton proveedorExistenteRadio;
    @FXML private RadioButton nuevoProveedorRadio;
    @FXML private ChoiceBox<Proveedor> proveedorChoice;

    //Nuevo proveedor
    @FXML private VBox nuevoProveedorVBox;
    @FXML private TextField empresaField;
    @FXML private TextField telefonoField;
    @FXML private TextField correoField;

    //Botones
    @FXML private Button cancelarButton;
    @FXML private Button guardarButton;

    // MÉTODOS //

    @FXML
    public void initialize(){

        //Opciones de tipo de producto
        tipoChoice.getItems().addAll("Videojuego","Consola");

        //Opciones de tipo de consola
        tipoConsolaChoice.getItems().addAll(TipoConsola.values()); // Añade los enums de los tipos de consola al choicebox

        //Deshabilitar datos específicos al inicial
        videojuegoVBox.setDisable(true);
        consolaVBox.setDisable(true);

        //Configurar selección de proveedor
        ToggleGroup proveedorGrupo = new ToggleGroup(); // se crea un grupo de selección exclusiva

        //Asociar los radiobutton al mismo grupo proveedor
        proveedorExistenteRadio.setToggleGroup(proveedorGrupo);
        nuevoProveedorRadio.setToggleGroup(proveedorGrupo);

        //Configurar como se mostrarán inicialmente los radiobutton
        proveedorExistenteRadio.setSelected(true); // Indica que debe estar marcado al iniciar
        nuevoProveedorVBox.setDisable(true); // Indica que estará deshabilitado inicialmente

    }

    // Habilitar o deshabilitar opción de tipo de producto
    @FXML
    private void onSeleccionarTipo() {

        // Toma el tipo seleccionado
        String tipo = tipoChoice.getValue();

        videojuegoVBox.setDisable(!"Videojuego".equals(tipo)); // Se deshabilita si el tipo no es igual a "Videojuego"
        consolaVBox.setDisable(!"Consola".equals(tipo)); // Se deshabilita si el tipo no es igual a "Consola"
    }

    // Habilita o deshabilita opción de proveedor
    @FXML
    private void onSeleccionarProveedor() {

        // Toma si el radio de nuevo proveedor esta seleccionado o no
        boolean nuevo = nuevoProveedorRadio.isSelected();

        nuevoProveedorVBox.setDisable(!nuevo); //Si el nuevo proveedor no está seleccionado entonces se deshabilita la casilla
        proveedorChoice.setDisable(nuevo); // Se deshabilita el proveedor existente si nuevo proveedor está seleccionado

    }

}
