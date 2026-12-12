package cl.dreamland.controller;

import cl.dreamland.repository.ProductoRepository;
import cl.dreamland.dao.PersistenciaException;
import cl.dreamland.model.Estado;
import cl.dreamland.repository.ProveedorRepository;

import java.util.Optional;
import java.util.Locale;
import java.text.NumberFormat;

import cl.dreamland.model.Producto;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.effect.ColorAdjust;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;


import java.io.IOException;

public class MainController {

    // ATRIBUTOS //

    // Buscador y filtro
    @FXML private TextField buscarField;
    @FXML private ChoiceBox<String> tipoFiltroChoice;

    // Tabla
    @FXML private TableView<Producto> productosTable;

    // Columnas
    @FXML private TableColumn<Producto, String> codigoCol;
    @FXML private TableColumn<Producto, String> nombreCol;
    @FXML private TableColumn<Producto, String> marcaCol;
    @FXML private TableColumn<Producto, String> tipoCol;
    @FXML private TableColumn<Producto, String> proveedorCol;
    @FXML private TableColumn<Producto, Integer> stockCol;
    @FXML private TableColumn<Producto, String> estadoCol;
    @FXML private TableColumn<Producto, Double> precioVentaCol;

    //Botones
    @FXML private Button registrarButton;
    @FXML private Button editarButton;
    @FXML private Button descontinuarButton;
    @FXML private Button eliminarButton;

    // Indicadores
    @FXML private Label totalProductosLabel;
    @FXML private Label valorTotalLabel;

    private final ProductoRepository repository;
    private final ProveedorRepository proveedorRepository;

    //Lista para filtrar los productos
    private FilteredList<Producto> filtrados; // permite buscar productos por codigo, proveedor y tipo
    //Lista para ordenas los productos de la tabla
    private SortedList<Producto> ordenados; // permite ordenas los productos mediante las columnas de la tabla

    //Constructor
    public MainController(ProductoRepository repository,
                          ProveedorRepository proveedorRepository) {

        this.repository = repository;
        this.proveedorRepository = proveedorRepository;
    }

    // MÉTODOS //

    // Inicializar
    @FXML
    public void initialize() {

        tipoFiltroChoice.getItems().setAll("Todos","Videojuego","Consola");
        tipoFiltroChoice.setValue("Todos");

        configurarTableView();
        configurarEstilosFilas();
        configurarColecciones();

        buscarField.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarFiltro());

        tipoFiltroChoice.valueProperty().addListener(
                (obs, anterior, nuevo) -> actualizarFiltro());

        actualizarVista();
    }

    //
    private void configurarColecciones() { // //configura las colecciones para filtrar y odenar los productos de la tabla
        filtrados = new FilteredList<>(repository.listar(),producto -> true); // obtiene la observablelist del repo y permite filtrar sus productos
        ordenados= new SortedList<>(filtrados); // permite ordenar los productos que estan en la coleccion filtrada
        ordenados.comparatorProperty().bind(productosTable.comparatorProperty()); //Ordena los productos al presionar los encabezados delas columnas
        productosTable.setItems(ordenados); // establece la soleccion que usara la tableview para mostrar los productos
    }

    private void actualizarFiltro() { // Filtra los productos por código, proveedor y tipo seleccionado
        String texto = buscarField.getText().trim().toLowerCase();
        String tipo = tipoFiltroChoice.getValue();

        filtrados.setPredicate(producto -> {
            boolean coincideTexto = texto.isEmpty()
                    || producto.getCodigo().toLowerCase().contains(texto)
                    || producto.getNombre().toLowerCase().contains(texto)
                    || producto.getMarca().toLowerCase().contains(texto)
                    || producto.getProveedor().getNombreEmpresa().toLowerCase().contains(texto);

            boolean coincideTipo = tipo == null
                    || tipo.equals("Todos")
                    || producto.getTipo().equals(tipo);

            return coincideTexto && coincideTipo;
        });
    }

    // MOSTRAR ERROR
    private void mostrarError(String mensaje){

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // ACTUALIZAR INDICADORES
    private void actualizarIndicadores(){

        try{

            // Muestra la cantidad total de productos.
            totalProductosLabel.setText(
                    String.valueOf(repository.contarProductos())
            );

            // Formatea el valor utilizando pesos chilenos.
            NumberFormat moneda = NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("es-CL")
            );

            // Muestra la suma de los precios de venta.
            valorTotalLabel.setText(
                    moneda.format(repository.calcularValorTotal())
            );

        }catch(PersistenciaException e){
            mostrarError(e.getMessage());
        }
    }
    // Carga los productos desde MySQL y actualiza los indicadores
    private void actualizarVista(){

        try {
            repository.cargar();
            actualizarIndicadores();
        } catch (PersistenciaException e){
            mostrarError(e.getMessage());
        }
    }

    // Definir las columnas del Tableview (método interno)
    private void configurarTableView() {
        // Define el dato que muestra la columna | Obtiene el objeto "Producto" de la fila | Valores String u otros
        codigoCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        nombreCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        marcaCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getMarca()));
        tipoCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        proveedorCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getProveedor().getNombreEmpresa())); // recorre el proveedor del producto hasta el getter del proveedor
        stockCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStock()));
        estadoCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().name().replace("_", " "))); // convierte el enum de estado en un String
        precioVentaCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularPrecioVenta()));
    }
    // CONFIGURAR COLORES SEGÚN ESTADO
    private void configurarEstilosFilas(){

        productosTable.setRowFactory(tabla -> new TableRow<Producto>(){

            @Override
            protected void updateItem(Producto producto, boolean empty){

                super.updateItem(producto,empty);

                // Elimina los estilos anteriores.
                getStyleClass().removeAll(
                        "disponible",
                        "sin-stock",
                        "descontinuado"
                );

                // Aplica un color si la fila contiene un producto.
                if(!empty && producto != null){

                    if(producto.getEstado() == Estado.DISPONIBLE){

                        getStyleClass().add("disponible");

                    }else if(producto.getEstado() == Estado.SIN_STOCK){

                        getStyleClass().add("sin-stock");

                    }else{

                        getStyleClass().add("descontinuado");
                    }
                }
            }
        });
    }

    // Configuración para que se abra la vista del formulario al presionar Registrar
    private void abrirFormulario(Producto producto){

        try{

            // Carga la vista secundaria.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/dreamland/view/formulario-view.fxml"
                    )
            );

            loader.setControllerFactory (clase -> new FormularioController(repository, proveedorRepository));

            Parent root = loader.load();

            // Obtiene el controlador del formulario.
            FormularioController controller = loader.getController();

            // Si existe un producto, carga sus datos para editarlo.
            if(producto != null){
                controller.cargarProducto(producto);
            }

            // Crea la ventana secundaria.
            Stage ventana = new Stage();

            // Cambia el título según la operación.
            ventana.setTitle(
                    producto == null
                            ? "Registrar producto"
                            : "Editar producto"
            );

            ventana.setScene(new Scene(root));

            // Configura la ventana modal.
            ventana.initOwner(
                    registrarButton.getScene().getWindow()
            );

            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setResizable(false);

            // Oscurece la ventana principal.
            ColorAdjust efecto = new ColorAdjust();
            efecto.setBrightness(-0.4);

            Parent principal = registrarButton
                    .getScene().getRoot();

            principal.setEffect(efecto);

            try{

                // Espera hasta que se cierre el formulario.
                ventana.showAndWait();

            }finally{

                // Elimina el efecto de oscurecimiento.
                principal.setEffect(null);
            }

            // Recarga los productos e indicadores.
            actualizarIndicadores();

        }catch(IOException e){

            mostrarError(
                    "Error al abrir el formulario: " + e.getMessage()
            );
        }
    }
    // REGISTRAR PRODUCTO
    @FXML
    private void onRegistrar(){

        // Abre el formulario vacío.
        abrirFormulario(null);
    }
    // EDITAR PRODUCTO
    @FXML
    private void onEditar(){

        // Obtiene el producto seleccionado en la tabla.
        Producto producto = productosTable
                .getSelectionModel().getSelectedItem();

        // Comprueba que exista una selección.
        if(producto == null){

            mostrarError("Debe seleccionar un producto");
            return;
        }

        // Abre el formulario con los datos del producto.
        abrirFormulario(producto);
    }
    // ELIMINAR PRODUCTO
    @FXML
    private void onEliminar(){

        // Obtiene el producto seleccionado.
        Producto producto = productosTable
                .getSelectionModel().getSelectedItem();

        if(producto == null){

            mostrarError("Debe seleccionar un producto");
            return;
        }

        // Crea una alerta para confirmar la eliminación.
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);

        alerta.setTitle("Eliminar producto");
        alerta.setHeaderText("¿Desea eliminar este producto?");
        alerta.setContentText(producto.getNombre());

        // Obtiene la respuesta del usuario.
        Optional<ButtonType> respuesta = alerta.showAndWait();

        // Elimina solamente si el usuario confirma.
        if(respuesta.isPresent() && respuesta.get() == ButtonType.OK){

            try{

                repository.eliminar(producto);

                // Actualiza la tabla y los indicadores.
                actualizarIndicadores();

            }catch(IllegalArgumentException | PersistenciaException e){

                mostrarError(e.getMessage());
            }
        }
    }
    // DESCONTINUAR PRODUCTO
    @FXML
    private void onDescontinuar(){

        // Obtiene el producto seleccionado.
        Producto producto = productosTable
                .getSelectionModel().getSelectedItem();

        if(producto == null){

            mostrarError("Debe seleccionar un producto");
            return;
        }

        try{

            // Solicita al Repository cambiar el estado.
            repository.descontinuar(producto);

            // Actualiza la tabla y los indicadores.
            actualizarIndicadores();

        }catch(IllegalArgumentException | PersistenciaException e){

            mostrarError(e.getMessage());
        }
    }
}
