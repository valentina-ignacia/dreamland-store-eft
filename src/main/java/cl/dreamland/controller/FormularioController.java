package cl.dreamland.controller;

import cl.dreamland.model.Proveedor;
import cl.dreamland.model.TipoConsola;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import cl.dreamland.model.Producto;
import cl.dreamland.model.Videojuego;
import cl.dreamland.model.Consola;
import cl.dreamland.model.Estado;

import cl.dreamland.repository.ProductoRepository;
import cl.dreamland.repository.ProveedorRepository;
import cl.dreamland.dao.PersistenciaException;

import javafx.stage.Stage;

public class FormularioController {

    // ATRIBUTOS //

    // Header
    @FXML private Label tituloFormularioLabel;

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

    // REPOSITORIES

    // Controla las operaciones de productos.
    private final ProductoRepository productoRepository;

    private final ProveedorRepository proveedorRepository;

    // Guarda el producto original cuando estamos editando.
    private Producto productoOriginal;

    // Constructor
    public FormularioController (ProductoRepository productoRepository, ProveedorRepository proveedorRepository) {
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
    }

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
        // Carga los proveedores registrados al abrir el formulario.
        cargarProveedores();
    }
    // OBTENER PROVEEDOR
    private Proveedor obtenerProveedor(){

        // Si seleccionó nuevo proveedor, crea el objeto.
        if(nuevoProveedorRadio.isSelected()){

            String empresa = empresaField.getText().trim();
            String telefono = telefonoField.getText().trim();
            String correo = correoField.getText().trim();

            return new Proveedor(empresa,telefono,correo);
        }

        // Si seleccionó proveedor existente, obtiene el seleccionado.
        Proveedor proveedor = proveedorChoice.getValue();

        if(proveedor == null){
            throw new IllegalArgumentException(
                    "Debe seleccionar un proveedor"
            );
        }

        return proveedor;
    }
    // CONSTRUIR PRODUCTO
    private Producto construirProducto(Proveedor proveedor){

        // Recupera los atributos comunes del formulario.
        String tipo = tipoChoice.getValue();
        String codigo = codigoField.getText().trim();
        String nombre = nombreField.getText().trim();
        String marca = marcaField.getText().trim();

        // Convierte los textos a valores numéricos.
        double costoCompra = Double.parseDouble(
                costoCompraField.getText().trim()
        );

        int stock = Integer.parseInt(
                stockField.getText().trim()
        );

        Producto producto;

        if("Videojuego".equals(tipo)){

            // Recupera los atributos específicos del videojuego.
            String plataforma = plataformaField.getText().trim();
            String genero = generoField.getText().trim();

            producto = new Videojuego(
                    codigo,nombre,marca,costoCompra,stock,
                    proveedor,plataforma,genero
            );

        }else if("Consola".equals(tipo)){

            // Recupera los atributos específicos de la consola.
            TipoConsola tipoConsola = tipoConsolaChoice.getValue();

            int almacenamiento = Integer.parseInt(
                    almacenamientoField.getText().trim()
            );

            producto = new Consola(
                    codigo,nombre,marca,costoCompra,stock,
                    proveedor,tipoConsola,almacenamiento
            );

        }else{
            throw new IllegalArgumentException(
                    "Debe seleccionar un tipo de producto"
            );
        }

        return producto;
    }
    // CARGAR PRODUCTO PARA EDITAR
    public void cargarProducto(Producto producto){

        // Guarda el producto original.
        this.productoOriginal = producto;

        // Cambia el título del formulario.
        tituloFormularioLabel.setText("Editar producto");

        // Carga los datos comunes.
        tipoChoice.setValue(producto.getTipo());
        codigoField.setText(producto.getCodigo());
        nombreField.setText(producto.getNombre());
        marcaField.setText(producto.getMarca());

        costoCompraField.setText(
                String.valueOf(producto.getCostoCompra())
        );

        stockField.setText(
                String.valueOf(producto.getStock())
        );

        // Impide modificar el código y el tipo.
        codigoField.setDisable(true);// Deshabilita el código para impedir su modificación durante la edición.
        tipoChoice.setDisable(true);

        // Carga los datos específicos.
        if(producto instanceof Videojuego){

            Videojuego videojuego = (Videojuego) producto;

            plataformaField.setText(videojuego.getPlataforma());
            generoField.setText(videojuego.getGenero());

        }else{

            Consola consola = (Consola) producto;

            tipoConsolaChoice.setValue(consola.getTipoConsola());

            almacenamientoField.setText(
                    String.valueOf(consola.getAlmacenamiento())
            );
        }

        // Selecciona el proveedor asociado al producto.
        for(Proveedor proveedor : proveedorChoice.getItems()){

            if(proveedor.getIdProveedor() ==
                    producto.getProveedor().getIdProveedor()){

                proveedorChoice.setValue(proveedor);
                break;
            }
        }

        // Selecciona la opción de proveedor existente.
        proveedorExistenteRadio.setSelected(true);

        // Habilita los campos correspondientes.
        onSeleccionarTipo();
        onSeleccionarProveedor();
    }
    // GUARDAR PRODUCTO
    @FXML
    private void onGuardar(){

        try{

            // Obtiene el proveedor y construye el producto.
            Proveedor proveedor = obtenerProveedor();
            Producto producto = construirProducto(proveedor);

            if(productoOriginal == null){

                // Comprueba las reglas antes de registrar un proveedor.
                productoRepository.validarRegistro(producto);

                // Registra el proveedor si todavía no tiene ID.
                if(proveedor.getIdProveedor() == 0){
                    proveedorRepository.registrar(proveedor);
                }

                // Guarda el producto nuevo.
                productoRepository.registrar(producto);

            }else{

                // Conserva el ID del producto que estamos editando.
                producto.setIdProducto(productoOriginal.getIdProducto());

                // Conserva el estado descontinuado.
                if(productoOriginal.getEstado() == Estado.DESCONTINUADO){

                    // Impide aumentar el stock de un descontinuado.
                    if(producto.getStock() > productoOriginal.getStock()){

                        throw new IllegalArgumentException(
                                "No se puede aumentar el stock de un producto descontinuado"
                        );
                    }

                    producto.descontinuar();
                }

                // Registra el proveedor si es nuevo.
                if(proveedor.getIdProveedor() == 0){
                    proveedorRepository.registrar(proveedor);
                }

                // Guarda las modificaciones.
                productoRepository.actualizar(producto);
            }

            // Cierra el formulario si se guardó correctamente.
            cerrarVentana();

        }catch(NumberFormatException e){

            mostrarError("Debe ingresar valores numéricos válidos");

        }catch(IllegalArgumentException | IllegalStateException
               | PersistenciaException e){

            mostrarError(e.getMessage());
        }
    }
    // CANCELAR FORMULARIO
    @FXML
    private void onCancelar(){

        cerrarVentana();
    }


    // CERRAR VENTANA SECUNDARIA
    private void cerrarVentana(){

        // Obtiene la ventana a la que pertenece el botón.
        Stage ventana = (Stage) guardarButton
                .getScene().getWindow();

        // Cierra la ventana.
        ventana.close();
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
    // MOSTRAR ERROR
    private void mostrarError(String mensaje){

        // Crea una alerta para informar el error al usuario.
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
    // CARGAR PROVEEDORES
    private void cargarProveedores(){

        try{

            // Recupera los proveedores y los muestra en el ChoiceBox.
            proveedorChoice.getItems().setAll(
                    proveedorRepository.listar()
            );

        }catch(PersistenciaException e){
            mostrarError(e.getMessage());
        }
    }


}
