package cl.dreamland.dao;

import cl.dreamland.model.*;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductoMapper {

    public static Producto mapear(ResultSet rs) throws SQLException {

        // Atributos Comúnes
        int idProducto = rs.getInt("id_producto");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        String marca = rs.getString("marca");
        double costoCompra = rs.getDouble("costo_compra");
        int stock = rs.getInt("stock");

        Proveedor proveedor = ProveedorMapper.mapear(rs);

        Estado estado = Estado.valueOf(rs.getString("estado"));
        String tipo = rs.getString("tipo_producto");

        Producto producto;

        if (tipo.equals("VIDEOJUEGO")) {

            //Datos videojuego
            String plataforma = rs.getString("plataforma");
            String genero = rs.getString("genero");

            producto = new Videojuego(codigo, nombre, marca,costoCompra,stock,proveedor,plataforma,genero);

        } else if (tipo.equals("CONSOLA")) {

            // Datos Consola
            TipoConsola tipoConsola = TipoConsola.valueOf(rs.getString("tipo_consola"));
            int almacenamiento = rs.getInt("almacenamiento");

            producto = new Consola (codigo,nombre,marca,costoCompra,stock,proveedor,tipoConsola,almacenamiento);

        } else {
            throw new SQLException("Tipo de producto desconocido: "+tipo);
        }

        producto.setIdProducto(idProducto);

        if(estado == Estado.DESCONTINUADO) {
            producto.descontinuar();
        }

        return producto;
    }

}
