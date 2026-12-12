package cl.dreamland;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage; // ventana de la aplicación
import cl.dreamland.controller.MainController;
import cl.dreamland.dao.MySQLProductoDAO;
import cl.dreamland.dao.MySQLProveedorDAO;
import cl.dreamland.repository.ProductoRepository;
import cl.dreamland.repository.ProveedorRepository;

import java.net.URL;

public class App extends Application {

    private static final String VISTA_PRINCIPAL = "/cl/dreamland/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource(VISTA_PRINCIPAL); // Localiza el archivo FXML

        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        ProductoRepository productoRepository = new ProductoRepository(new MySQLProductoDAO());
        ProveedorRepository proveedorRepository = new ProveedorRepository(new MySQLProveedorDAO());
        FXMLLoader loader = new FXMLLoader(vista);
        loader.setControllerFactory(clase -> new MainController (productoRepository, proveedorRepository));
        Parent root = loader.load();
        stage.setTitle("DreamLand Store"); // Título de la ventana
        stage.setScene(new Scene(root)); // Asigna la interfaz a la ventana
        stage.show(); // Despliega la ventana
    }

}