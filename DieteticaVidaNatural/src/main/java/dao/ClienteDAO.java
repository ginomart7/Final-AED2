package dao;

import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;

/**
 * Acceso a datos para la tabla clientes.
 */
public class ClienteDAO {

    public List<Cliente> listarTodos() throws SQLException {
        String sql = "SELECT idclientes, nombre, email, telefono, acepta_promociones "
                   + "FROM clientes ORDER BY nombre ASC";
        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        return lista;
    }

    public Cliente buscarPorId(int idCliente) throws SQLException {
        String sql = "SELECT idclientes, nombre, email, telefono, acepta_promociones "
                   + "FROM clientes WHERE idclientes = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        }
        return null;
    }

    public int insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, email, telefono, acepta_promociones) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getEmail());
            ps.setString(3, cliente.getTelefono());
            ps.setBoolean(4, cliente.isAceptaPromociones());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    cliente.setIdCliente(id);
                    return id;
                }
            }
        }
        return -1;
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("idclientes"),
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getString("telefono"),
                rs.getBoolean("acepta_promociones")
        );
    }
}
