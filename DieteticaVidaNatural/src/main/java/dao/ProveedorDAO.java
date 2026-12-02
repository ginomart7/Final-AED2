package dao;

import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Proveedor;

/**
 * Acceso a datos para la tabla proveedores.
 */
public class ProveedorDAO {

    public List<Proveedor> listarActivos() throws SQLException {
        String sql = "SELECT idproveedores, razon_social, cuit, telefono, email, activo "
                   + "FROM proveedores WHERE activo = 1 ORDER BY razon_social ASC";
        List<Proveedor> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearProveedor(rs));
            }
        }
        return lista;
    }

    public Proveedor buscarPorId(int idProveedor) throws SQLException {
        String sql = "SELECT idproveedores, razon_social, cuit, telefono, email, activo "
                   + "FROM proveedores WHERE idproveedores = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProveedor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearProveedor(rs);
                }
            }
        }
        return null;
    }

    public int insertar(Proveedor proveedor) throws SQLException {
        String sql = "INSERT INTO proveedores (razon_social, cuit, telefono, email, activo) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, proveedor.getRazonSocial());
            ps.setString(2, proveedor.getCuit());
            ps.setString(3, proveedor.getTelefono());
            ps.setString(4, proveedor.getEmail());
            ps.setBoolean(5, proveedor.isActivo());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    proveedor.setIdProveedor(id);
                    return id;
                }
            }
        }
        return -1;
    }

    private Proveedor mapearProveedor(ResultSet rs) throws SQLException {
        return new Proveedor(
                rs.getInt("idproveedores"),
                rs.getString("razon_social"),
                rs.getString("cuit"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getBoolean("activo")
        );
    }
}
