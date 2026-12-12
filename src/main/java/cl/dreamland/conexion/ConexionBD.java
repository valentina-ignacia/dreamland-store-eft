package cl.dreamland.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    //Parámetros de conexión
    private static final String URL = "jdbc:mysql://localhost:3306/dreamland_store";
    private static final String USUARIO = "root";
    private static final String CLAVE = "system";

    private ConexionBD() {
    }

    //
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    //Cierra la conexión con la base de datos.
    public static void cerrarConexion(Connection con) throws SQLException {
        if (con != null && !con.isClosed()) {
            con.close();
        }
    }

}
