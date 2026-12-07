module cl.dreamland {

    requires javafx.controls; // componentes gráficos de JavaFX
    requires javafx.fxml; // cargar archivos FXML y vincularlos con controladores
    requires java.sql; // trabajar con bases de datos mediante JDBC

    // opens cl.dreamland.controller to javafx.fxml;

    exports cl.dreamland;

}