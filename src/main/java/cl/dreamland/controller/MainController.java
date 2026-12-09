package cl.dreamland.controller;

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
    @FXML private TableView productosTable;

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

    // MÉTODOS //

    // Inicializar
    @FXML
    public void initialize() {

        // Agrega las opciones al choicebox de tipo producto
        tipoFiltroChoice.getItems().addAll("Todos","Videojuego","Consola");
        // Establece la opcion que aparecerá al abrir la app
        tipoFiltroChoice.setValue("Todos");

        configurarTableView();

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

    // Configuración para que se abra la vista del formulario al presionar Registrar
    @FXML
    private void onRegistrar() {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/dreamland/view/formulario-view.fxml")); // Carga el formulario secundario

            Parent root = loader.load(); // Carga los componentes gráficos del formulario, también ejecuta su initialize()

            Stage ventana = new Stage(); //Crea una nueva ventana independiente
            ventana.setTitle("Registrar producto"); //Establece el titulo de la ventana
            ventana.setScene(new Scene(root)); // Crea una escena con los componentes que cargamos y la asigna a la ventan

            ventana.initOwner(registrarButton.getScene().getWindow()); // Establece la ventana principal como propietaria ed la secundaria
            ventana.initModality(Modality.WINDOW_MODAL); // Impide interactuar con la ventana principal mientras que la secundaria esté abierta
            ventana.setResizable(false); // Impide que se cambien las dimensiones del formulario

            // Efecto para oscurecer la ventana principal
            ColorAdjust efecto = new ColorAdjust(); // crear objeto que modifica visualmente el brillo de uncomponente
            efecto.setBrightness(-0.4); //Disminuye el brillo y oscurece la interfaz

            Parent principal = registrarButton.getScene().getRoot(); // obtiene el anchorpane que contiene la interfaz
            principal.setEffect(efecto); // aplica el efecto de oscurecimiento a la vista principal

            try {
                ventana.showAndWait(); // muestra el formulario y espera hasta que el usuario lo cierre antes de continuar ejecutando el efecto
            } finally {
                principal.setEffect(null); // elimina el efecto
            }

        } catch (IOException e) { // Error que podria ocurrir al cargar formulario
            Alert alerta = new Alert(Alert.AlertType.ERROR); // Crea una interfaz gráfica para el tipo de error
            alerta.setContentText("Error al abrir el formulario: " + e.getMessage());
            alerta.showAndWait(); // muestra alerta y espera a que el usuario lo cierre
        }

    }


}
