package cl.dreamland;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane; // contenedor
import javafx.stage.Stage; // ventana de la aplicación

public class App extends Application {

    @Override
    public void start(Stage stage) {

        AnchorPane root = new AnchorPane(); // contenedor inicial

        Scene scene = new Scene(root, 800, 600); // crear escena

        stage.setTitle("DreamLand Store"); // título ventana
        stage.setScene(scene);
        stage.show(); // hace visible la ventana
    }

    // Stage: Ventana completa
    // Scene: Contenido de la ventana
    // AnchorPane: Contenedor de compos gráficos
}