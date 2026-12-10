package cl.dreamland.dao;

import cl.dreamland.model.Proveedor;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ProveedorMapper {

    public static Proveedor mapear(ResultSet rs) throws SQLException {

        //Datos
        int idProveedor = rs.getInt("id_proveedor");
        String nombreEmpresa = rs.getString("nombre_empresa");
        String telefono = rs.getString("telefono");
        String correoElectronico = rs.getString("correo_electronico");

        Proveedor proveedor = new Proveedor(nombreEmpresa, telefono, correoElectronico);

        proveedor.setIdProveedor(idProveedor);

        return proveedor;
    }

}
