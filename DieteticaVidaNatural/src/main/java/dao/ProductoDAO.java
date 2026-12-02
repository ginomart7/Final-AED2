package dao;

import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Categoria;
import model.Producto;
import model.Proveedor;

/**
 * Acceso a datos para la tabla productos (con categoria y proveedor opcional).
 */
public class ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT p.idproductos, p.codigo, p.descripcion, p.precio_unitario, "
          + "       p.stock_actual, p.stock_minimo, p.activo, "
          + "       c.idcategorias, c.nombre AS categoria_nombre, "
          + "       pr.idproveedores, pr.razon_social, pr.cuit, pr.telefono AS prov_tel, "
          + "       pr.email AS prov_email, pr.activo AS prov_activo "
          + "FROM productos p "
          + "INNER JOIN categorias c ON p.idcategorias = c.idcategorias "
          + "LEFT JOIN proveedores pr ON p.idproveedores = pr.idproveedores ";

    public int insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos "
                   + "(codigo, descripcion, precio_unitario, stock_actual, stock_minimo, activo, idcategorias, idproveedores) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecioUnitario());
            ps.setInt(4, producto.getStockActual());
            ps.setInt(5, producto.getStockMinimo());
            ps.setBoolean(6, producto.isActivo());
            ps.setInt(7, producto.getCategoria().getIdCategoria());
            if (producto.getProveedor() != null && producto.getProveedor().getIdProveedor() > 0) {
                ps.setInt(8, producto.getProveedor().getIdProveedor());
            } else {
                ps.setNull(8, Types.INTEGER);
            }

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    producto.setIdProducto(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE productos "
                   + "SET codigo = ?, descripcion = ?, precio_unitario = ?, "
                   + "    stock_actual = ?, stock_minimo = ?, activo = ?, "
                   + "    idcategorias = ?, idproveedores = ? "
                   + "WHERE idproductos = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, producto.getCodigo());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecioUnitario());
            ps.setInt(4, producto.getStockActual());
            ps.setInt(5, producto.getStockMinimo());
            ps.setBoolean(6, producto.isActivo());
            ps.setInt(7, producto.getCategoria().getIdCategoria());
            if (producto.getProveedor() != null && producto.getProveedor().getIdProveedor() > 0) {
                ps.setInt(8, producto.getProveedor().getIdProveedor());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            ps.setInt(9, producto.getIdProducto());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean bajaLogica(int idProducto) throws SQLException {
        String sql = "UPDATE productos SET activo = 0 WHERE idproductos = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean reactivar(int idProducto) throws SQLException {
        String sql = "UPDATE productos SET activo = 1 WHERE idproductos = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;
        }
    }

    public Producto buscarPorCodigo(String codigo) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }

    public Producto buscarPorId(int idProducto) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.idproductos = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProducto(rs);
                }
            }
        }
        return null;
    }

    public List<Producto> listar(boolean soloActivos) throws SQLException {
        String sql = SELECT_BASE
                   + (soloActivos ? "WHERE p.activo = 1 " : "")
                   + "ORDER BY p.descripcion ASC";
        List<Producto> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    /**
     * Reporte de productos activos cuyo stock actual es inferior o igual al stock minimo.
     */
    public List<Producto> listarBajoStock() throws SQLException {
        String sql = SELECT_BASE
                   + "WHERE p.activo = 1 AND p.stock_actual <= p.stock_minimo "
                   + "ORDER BY (p.stock_actual - p.stock_minimo) ASC, p.descripcion ASC";
        List<Producto> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    /**
     * Descuenta stock de forma atomica dentro de una transaccion activa.
     * Devuelve false si el producto no existe, esta inactivo o no tiene stock suficiente.
     */
    public boolean descontarStock(Connection conn, int idProducto, int cantidad) throws SQLException {
        String sql = "UPDATE productos "
                   + "SET stock_actual = stock_actual - ? "
                   + "WHERE idproductos = ? AND activo = 1 AND stock_actual >= ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            return ps.executeUpdate() == 1;
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria(
                rs.getInt("idcategorias"),
                rs.getString("categoria_nombre")
        );

        Proveedor proveedor = null;
        int idProv = rs.getInt("idproveedores");
        if (!rs.wasNull()) {
            proveedor = new Proveedor(
                    idProv,
                    rs.getString("razon_social"),
                    rs.getString("cuit"),
                    rs.getString("prov_tel"),
                    rs.getString("prov_email"),
                    rs.getBoolean("prov_activo")
            );
        }

        return new Producto(
                rs.getInt("idproductos"),
                rs.getString("codigo"),
                rs.getString("descripcion"),
                rs.getDouble("precio_unitario"),
                rs.getInt("stock_actual"),
                rs.getInt("stock_minimo"),
                rs.getBoolean("activo"),
                categoria,
                proveedor
        );
    }
}
