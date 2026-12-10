package cl.dreamland.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection con = ConexionBD.getConnection()) {

            System.out.println("Conexión exitosa a DreamLand Store");

        } catch (SQLException e) {

            System.out.println("Error de conexión: " + e.getMessage());
        }
    }
}