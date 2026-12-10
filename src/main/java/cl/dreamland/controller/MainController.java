package cl.dreamland.controller;

import cl.dreamland.repository.ProductoRepository;
import cl.dreamland.dao.PersistenciaException;
import cl.dreamland.model.Estado;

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

    // Repository encargado de gestionar los productos.
    private final ProductoRepository repository =
            new ProductoRepository();

    // MÉTODOS //

    // Inicializar
    @FXML
    public void initialize() {

        // Configura las opciones del filtro.
        tipoFiltroChoice.getItems().addAll(
                "Todos", "Videojuego", "Consola"
        );

        tipoFiltroChoice.setValue("Todos");

        // Configura las columnas de la tabla.
        configurarTableView();
        configurarEstilosFilas();
        // Actualiza la tabla cuando cambia el texto del buscador.
        buscarField.textProperty().addListener(
                (observable, anterior, nuevo) ->
                        actualizarTableView()
        );

        // Actualiza la tabla cuando cambia el tipo seleccionado.
        tipoFiltroChoice.valueProperty().addListener(
                (observable, anterior, nuevo) ->
                        actualizarTableView()
        );

        // Carga todos los datos al iniciar la aplicación.
        actualizarVista();
    }

    // MOSTRAR ERROR
    private void mostrarError(String mensaje){

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
    // ACTUALIZAR TABLA
    private void actualizarTableView(){

        try{

            // Obtiene el texto y el filtro seleccionado.
            String texto = buscarField.getText();
            String tipo = tipoFiltroChoice.getValue();

            // Busca entre todos los tipos.
            if("Todos".equals(tipo)){

                productosTable.getItems().setAll(
                        repository.buscar(texto)
                );

            }else{

                // Busca aplicando el filtro por tipo.
                productosTable.getItems().setAll(
                        repository.buscar(texto,tipo)
                );
            }

        }catch(PersistenciaException e){
            mostrarError(e.getMessage());
        }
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
    // ACTUALIZAR TODA LA VISTA
    private void actualizarVista(){

        // Recarga los productos de la tabla.
        actualizarTableView();

        // Actualiza los indicadores.
        actualizarIndicadores();
    }

    // Definir las columnas del Tableview (método interno)
    private void configurarTableView() {
        // Define el dato que muestra la columna | Obtiene el objeto "Producto" de la fila | Valores String u otros
        codigoCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        nombreCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        marcaCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getMarca()));
        tipoCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        proveedorCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getProveedor().getNombreEmpresa())); // recorre el proveedor del producto hasta el getter del proveedor
        stockCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper(c.getValue().getStock()));
        estadoCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().toString())); // convierte el enum de estado en un String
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
    @FXML
    // ABRIR FORMULARIO
    private void abrirFormulario(Producto producto){

        try{

            // Carga la vista secundaria.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/dreamland/view/formulario-view.fxml"
                    )
            );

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
            actualizarVista();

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
                actualizarVista();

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
            actualizarVista();

        }catch(IllegalArgumentException | PersistenciaException e){

            mostrarError(e.getMessage());
        }
    }
}
