package cl.dreamland.dao;

import cl.dreamland.conexion.ConexionBD;
import cl.dreamland.model.Proveedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class MySQLProveedorDAO implements ProveedorDAO {

    // CONSULTAS
    private static final String SELECT_ALL = "SELECT * FROM proveedor";
    private static final String INSERT = "INSERT INTO proveedor (nombre_empresa,telefono,correo_electronico) VALUES (?,?,?)";

    // cONSTRUCTOR VACÍO
    public MySQLProveedorDAO() {}

    // RECUPERA TODOS LOS PROVEEDORES REGISTRADOS
    @Override
    public List<Proveedor> obtenerTodos() throws PersistenciaException {

        List<Proveedor> proveedores = new ArrayList<>();

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_ALL);
                ResultSet rs = ps.executeQuery();
                ){

                while (rs.next()) {
                    proveedores.add(ProveedorMapper.mapear(rs));
                }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener proveedores: " + e.getMessage(),e);
        }

        return proveedores;
    }

    // REGISTRA PROVEEDOR NUEVO
    @Override
    public void insertar(Proveedor proveedor) throws PersistenciaException {

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS); // Solicitda el ID generado automat. por MySQL
        ){
            ps.setString(1, proveedor.getNombreEmpresa());
            ps.setString(2, proveedor.getTelefono());
            ps.setString(3, proveedor.getCorreoElectronico());

            if(ps.executeUpdate() != 1){
                throw new PersistenciaException("No se pudo insertar el proveedor");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) { // Recupera el ID generado
                if (rs.next()) {
                    proveedor.setIdProveedor(rs.getInt(1)); //  Asigna el ID al objeto java || Obtiene el valor de la primera columna del resultado
                } else {
                    throw new PersistenciaException("No se pudo recuperar el ID del proveedor");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar proveedor: " + e.getMessage(),e);
        }

    }
}
