package dao;

import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Rol;
import model.Usuario;

/**
 * Acceso a datos para la tabla usuarios (con su rol asociado).
 */
public class UsuarioDAO {

    private static final String SELECT_BASE =
            "SELECT u.idusuarios, u.nombre, u.username, u.password, u.activo, "
          + "       r.idroles, r.nombre AS rol_nombre "
          + "FROM usuarios u "
          + "INNER JOIN roles r ON u.idroles = r.idroles ";

    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = SELECT_BASE + "WHERE u.username = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = SELECT_BASE + "WHERE u.idusuarios = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
        }
        return null;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Rol rol = new Rol(
                rs.getInt("idroles"),
                rs.getString("rol_nombre")
        );
        return new Usuario(
                rs.getInt("idusuarios"),
                rs.getString("nombre"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getBoolean("activo"),
                rol
        );
    }
}
