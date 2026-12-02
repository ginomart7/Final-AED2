package dao;

import config.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Categoria;
import model.Cliente;
import model.DetalleVenta;
import model.Producto;
import model.Rol;
import model.Usuario;
import model.Venta;

/**
 * Acceso a datos para las tablas ventas y detalle_ventas.
 */
public class VentaDAO {

    /**
     * Inserta la cabecera de la venta dentro de una transaccion JDBC activa.
     */
    public int insertarVenta(Connection conn, Venta venta) throws SQLException {
        String sql = "INSERT INTO ventas (fecha_hora, total, idusuarios, idclientes) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            LocalDateTime fecha = venta.getFechaHora() != null ? venta.getFechaHora() : LocalDateTime.now();
            venta.setFechaHora(fecha);

            ps.setTimestamp(1, Timestamp.valueOf(fecha));
            ps.setDouble(2, venta.getTotal());
            ps.setInt(3, venta.getUsuario().getIdUsuario());
            if (venta.getCliente() != null && venta.getCliente().getIdCliente() > 0) {
                ps.setInt(4, venta.getCliente().getIdCliente());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    venta.setIdVenta(id);
                    return id;
                }
            }
        }
        return -1;
    }

    /**
     * Inserta una linea de detalle de venta dentro de una transaccion JDBC activa.
     */
    public int insertarDetalle(Connection conn, int idVenta, DetalleVenta detalle) throws SQLException {
        String sql = "INSERT INTO detalle_ventas (cantidad, precio_unitario, subtotal, idventas, idproductos) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detalle.getCantidad());
            ps.setDouble(2, detalle.getPrecioUnitario());
            ps.setDouble(3, detalle.getSubtotal());
            ps.setInt(4, idVenta);
            ps.setInt(5, detalle.getProducto().getIdProducto());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    detalle.setIdDetalleVenta(id);
                    return id;
                }
            }
        }
        return -1;
    }

    /**
     * Devuelve el monto total historico recaudado por todas las ventas.
     */
    public double obtenerTotalRecaudado() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) AS recaudado FROM ventas";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("recaudado");
            }
        }
        return 0.0;
    }

    /**
     * Devuelve el monto total recaudado entre dos fechas (ambas inclusive).
     */
    public double obtenerTotalRecaudadoEntreFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total), 0) AS recaudado "
                   + "FROM ventas "
                   + "WHERE fecha_hora >= ? AND fecha_hora < ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(desde.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("recaudado");
                }
            }
        }
        return 0.0;
    }

    /**
     * Lista las ventas realizadas en un rango de fechas (ambas inclusive).
     */
    public List<Venta> listarVentasEntreFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT v.idventas, v.fecha_hora, v.total, "
                   + "       u.idusuarios, u.nombre AS usr_nombre, u.username, u.activo AS usr_activo, "
                   + "       r.idroles, r.nombre AS rol_nombre, "
                   + "       c.idclientes, c.nombre AS cli_nombre, c.email AS cli_email, "
                   + "       c.telefono AS cli_tel, c.acepta_promociones "
                   + "FROM ventas v "
                   + "INNER JOIN usuarios u ON v.idusuarios = u.idusuarios "
                   + "INNER JOIN roles r ON u.idroles = r.idroles "
                   + "LEFT JOIN clientes c ON v.idclientes = c.idclientes "
                   + "WHERE v.fecha_hora >= ? AND v.fecha_hora < ? "
                   + "ORDER BY v.fecha_hora DESC";
        List<Venta> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(desde.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVenta(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Lista todas las ventas registradas, ordenadas de la mas reciente a la mas antigua.
     */
    public List<Venta> listarTodas() throws SQLException {
        String sql = "SELECT v.idventas, v.fecha_hora, v.total, "
                   + "       u.idusuarios, u.nombre AS usr_nombre, u.username, u.activo AS usr_activo, "
                   + "       r.idroles, r.nombre AS rol_nombre, "
                   + "       c.idclientes, c.nombre AS cli_nombre, c.email AS cli_email, "
                   + "       c.telefono AS cli_tel, c.acepta_promociones "
                   + "FROM ventas v "
                   + "INNER JOIN usuarios u ON v.idusuarios = u.idusuarios "
                   + "INNER JOIN roles r ON u.idroles = r.idroles "
                   + "LEFT JOIN clientes c ON v.idclientes = c.idclientes "
                   + "ORDER BY v.fecha_hora DESC";
        List<Venta> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearVenta(rs));
            }
        }
        return lista;
    }

    /**
     * Recupera los renglones de detalle correspondientes a una venta puntual.
     */
    public List<DetalleVenta> listarDetallesPorVenta(int idVenta) throws SQLException {
        String sql = "SELECT d.iddetalle_ventas, d.cantidad, d.precio_unitario, d.subtotal, "
                   + "       p.idproductos, p.codigo, p.descripcion, p.precio_unitario AS prod_precio, "
                   + "       p.stock_actual, p.stock_minimo, p.activo AS prod_activo, "
                   + "       c.idcategorias, c.nombre AS cat_nombre "
                   + "FROM detalle_ventas d "
                   + "INNER JOIN productos p ON d.idproductos = p.idproductos "
                   + "INNER JOIN categorias c ON p.idcategorias = c.idcategorias "
                   + "WHERE d.idventas = ? "
                   + "ORDER BY d.iddetalle_ventas ASC";
        List<DetalleVenta> detalles = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Categoria cat = new Categoria(rs.getInt("idcategorias"), rs.getString("cat_nombre"));
                    Producto prod = new Producto(
                            rs.getInt("idproductos"),
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getDouble("prod_precio"),
                            rs.getInt("stock_actual"),
                            rs.getInt("stock_minimo"),
                            rs.getBoolean("prod_activo"),
                            cat,
                            null
                    );

                    DetalleVenta dv = new DetalleVenta();
                    dv.setIdDetalleVenta(rs.getInt("iddetalle_ventas"));
                    dv.setProducto(prod);
                    dv.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    dv.setCantidad(rs.getInt("cantidad"));
                    dv.setSubtotal(rs.getDouble("subtotal"));
                    detalles.add(dv);
                }
            }
        }
        return detalles;
    }

    private Venta mapearVenta(ResultSet rs) throws SQLException {
        Rol rol = new Rol(rs.getInt("idroles"), rs.getString("rol_nombre"));
        Usuario usuario = new Usuario(
                rs.getInt("idusuarios"),
                rs.getString("usr_nombre"),
                rs.getString("username"),
                null,
                rs.getBoolean("usr_activo"),
                rol
        );

        Cliente cliente = null;
        int idCliente = rs.getInt("idclientes");
        if (!rs.wasNull()) {
            cliente = new Cliente(
                    idCliente,
                    rs.getString("cli_nombre"),
                    rs.getString("cli_email"),
                    rs.getString("cli_tel"),
                    rs.getBoolean("acepta_promociones")
            );
        }

        Venta venta = new Venta();
        venta.setIdVenta(rs.getInt("idventas"));
        Timestamp ts = rs.getTimestamp("fecha_hora");
        if (ts != null) {
            venta.setFechaHora(ts.toLocalDateTime());
        }
        venta.setTotal(rs.getDouble("total"));
        venta.setUsuario(usuario);
        venta.setCliente(cliente);
        return venta;
    }
}
