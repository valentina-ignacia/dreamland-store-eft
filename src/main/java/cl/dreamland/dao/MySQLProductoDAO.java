package cl.dreamland.dao;

import cl.dreamland.conexion.ConexionBD;
import cl.dreamland.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLProductoDAO implements ProductoDAO {

    //Consultas
    private static final String SELECT_ALL = "SELECT producto.*, proveedor.nombre_empresa, proveedor.telefono, proveedor.correo_electronico FROM producto INNER JOIN proveedor ON producto.id_proveedor = proveedor.id_proveedor";
    private static final String INSERT_VIDEOJUEGO = "INSERT INTO producto (tipo_producto, codigo, nombre, marca, costo_compra, stock, estado, id_proveedor, plataforma, genero) VALUES ('VIDEOJUEGO',?,?,?,?,?,?,?,?,?)";
    private static final String INSERT_CONSOLA = "INSERT INTO producto (tipo_producto, codigo, nombre, marca, costo_compra, stock, estado, id_proveedor, tipo_consola, almacenamiento) VALUES ('CONSOLA',?,?,?,?,?,?,?,?,?)";
    private static final String UPDATE_VIDEOJUEGO = "UPDATE producto SET nombre = ?, marca = ?, costo_compra = ?, stock = ?, estado = ?, id_proveedor = ?, plataforma = ?, genero = ? WHERE id_producto = ?";
    private static final String UPDATE_CONSOLA = "UPDATE producto SET nombre = ?, marca = ?, costo_compra = ?, stock = ?, estado = ?, id_proveedor = ?, tipo_consola = ?, almacenamiento = ? WHERE id_producto = ?";
    private static final String DELETE = "DELETE FROM producto WHERE id_producto = ?";

    // Constructor vacío
    public MySQLProductoDAO() {}


    //Recuperar todos los productos registrados
    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {

        List<Producto> productos = new ArrayList<>();

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_ALL);
                ResultSet rs = ps.executeQuery();
        ){
            while (rs.next()) {
                productos.add(ProductoMapper.mapear(rs));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener productos: " + e.getMessage(),e);
        }

        return productos;

    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {

        String sql = (producto instanceof Videojuego ? INSERT_VIDEOJUEGO : INSERT_CONSOLA);

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
        ){
            // ATRIBUTOS COMUNES
            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getNombre());
            ps.setString(3, producto.getMarca());
            ps.setDouble(4, producto.getCostoCompra());
            ps.setInt(5, producto.getStock());
            ps.setString(6, producto.getEstado().name());
            ps.setInt(7, producto.getProveedor().getIdProveedor());

            // ATRIBUTOS ESPECÍFICOS
            if (producto instanceof Videojuego) {
                // Videojuegos
                Videojuego videojuego = (Videojuego) producto;
                ps.setString(8, videojuego.getPlataforma());
                ps.setString(9, videojuego.getGenero());
            } else {
                // Consola
                Consola consola = (Consola) producto;
                ps.setString(8, consola.getTipoConsola().name());
                ps.setInt(9, consola.getAlmacenamiento());
            }

            if(ps.executeUpdate() != 1){
                throw new PersistenciaException("No se pudo insertar el producto");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar producto: " + e.getMessage(),e);
        }
    }


    @Override
    public void actualizar(Producto producto) throws PersistenciaException {

        String sql = (producto instanceof Videojuego ? UPDATE_VIDEOJUEGO : UPDATE_CONSOLA);

        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
        ){
            // ATRIBUTOS COMUNES
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getMarca());
            ps.setDouble(3, producto.getCostoCompra());
            ps.setInt(4, producto.getStock());
            ps.setString(5, producto.getEstado().name());
            ps.setInt(6, producto.getProveedor().getIdProveedor());

            // ATRIBUTOS ESPECÍFICOS
            if (producto instanceof Videojuego) {
                // Videojuegos
                Videojuego videojuego = (Videojuego) producto;
                ps.setString(7, videojuego.getPlataforma());
                ps.setString(8, videojuego.getGenero());
            } else {
                // Consola
                Consola consola = (Consola) producto;
                ps.setString(7, consola.getTipoConsola().name());
                ps.setInt(8, consola.getAlmacenamiento());
            }

            ps.setInt(9,producto.getIdProducto());

            if(ps.executeUpdate() != 1){
                throw new PersistenciaException("No se pudo actualizar el producto");
            }


        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar producto: " + e.getMessage(),e);
        }

    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try(Connection con = ConexionBD.getConnection();
            PreparedStatement ps = con.prepareStatement(DELETE);
        ){
            ps.setInt(1,id);
            if(ps.executeUpdate() != 1){
                throw new PersistenciaException("No se pudo eliminar el producto");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar producto: " + e.getMessage(), e);
        }
    }
}
