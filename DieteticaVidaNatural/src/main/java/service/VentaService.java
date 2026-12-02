package service;

import config.ConexionBD;
import dao.ClienteDAO;
import dao.ProductoDAO;
import dao.VentaDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.Cliente;
import model.DetalleVenta;
import model.Producto;
import model.Venta;

/**
 * Logica de negocio para ventas, control transaccional de stock y reportes de recaudacion.
 */
public class VentaService {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final VentaDAO ventaDAO;
    private final ProductoDAO productoDAO;
    private final ClienteDAO clienteDAO;

    public VentaService() {
        this.ventaDAO = new VentaDAO();
        this.productoDAO = new ProductoDAO();
        this.clienteDAO = new ClienteDAO();
    }

    /**
     * Registra una venta completa dentro de una transaccion JDBC atomica:
     * 1) Descuenta el stock de cada producto vendido (validando stock real en BD).
     * 2) Inserta la cabecera en ventas.
     * 3) Inserta cada renglon en detalle_ventas.
     * Si cualquier paso falla, ejecuta rollback para mantener la consistencia de datos.
     */
    public Venta registrarVenta(Venta venta) throws SQLException {
        validarVenta(venta);

        venta.setFechaHora(LocalDateTime.now());
        venta.setTotal(venta.calcularTotal());

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Descontar stock de cada producto de forma atomica
                for (DetalleVenta detalle : venta.getDetalles()) {
                    Producto prod = detalle.getProducto();
                    boolean descontado = productoDAO.descontarStock(conn, prod.getIdProducto(), detalle.getCantidad());
                    if (!descontado) {
                        throw new IllegalStateException(
                                "No hay stock suficiente en la base de datos para: " + prod.getDescripcion()
                        );
                    }
                }

                // 2. Insertar cabecera de venta
                int idVenta = ventaDAO.insertarVenta(conn, venta);
                if (idVenta <= 0) {
                    throw new SQLException("No se pudo obtener el ID generado de la venta.");
                }

                // 3. Insertar detalles de la venta
                for (DetalleVenta detalle : venta.getDetalles()) {
                    ventaDAO.insertarDetalle(conn, idVenta, detalle);
                }

                conn.commit();

                // Actualizar el stock en memoria de los objetos Producto ya vendidos
                for (DetalleVenta detalle : venta.getDetalles()) {
                    detalle.getProducto().descontarStock(detalle.getCantidad());
                }

                return venta;
            } catch (SQLException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Genera un comprobante / factura legible en texto plano para mostrar en pantalla.
     */
    public String generarComprobanteTexto(Venta venta) {
        StringBuilder sb = new StringBuilder();
        sb.append("================================================\n");
        sb.append("           DIETETICA VIDA NATURAL               \n");
        sb.append("             COMPROBANTE DE VENTA               \n");
        sb.append("================================================\n");
        sb.append(String.format("Factura Nro : #%06d%n", venta.getIdVenta()));
        sb.append("Fecha       : ").append(venta.getFechaHora() != null ? venta.getFechaHora().format(FORMATO_FECHA) : "-").append("\n");
        sb.append("Vendedor    : ").append(venta.getUsuario() != null ? venta.getUsuario().getNombre() : "-").append("\n");
        if (venta.getCliente() != null) {
            sb.append("Cliente     : ").append(venta.getCliente().getNombre()).append("\n");
        }
        sb.append("------------------------------------------------\n");
        sb.append(String.format("%-8s %-18s %4s %9s %10s%n", "COD", "PRODUCTO", "CANT", "P.UNIT", "SUBTOTAL"));
        sb.append("------------------------------------------------\n");

        for (DetalleVenta d : venta.getDetalles()) {
            String cod = d.getProducto() != null ? d.getProducto().getCodigo() : "-";
            String desc = d.getProducto() != null ? d.getProducto().getDescripcion() : "-";
            if (desc.length() > 18) {
                desc = desc.substring(0, 15) + "...";
            }
            sb.append(String.format("%-8s %-18s %4d %9.2f %10.2f%n",
                    cod, desc, d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()));
        }

        sb.append("------------------------------------------------\n");
        sb.append(String.format("TOTAL A PAGAR: $ %.2f%n", venta.getTotal()));
        sb.append("================================================\n");
        sb.append("         Gracias por su compra!                 \n");
        return sb.toString();
    }

    public double obtenerTotalRecaudado() throws SQLException {
        return ventaDAO.obtenerTotalRecaudado();
    }

    public double obtenerTotalRecaudadoEntreFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return ventaDAO.obtenerTotalRecaudadoEntreFechas(desde, hasta);
    }

    public List<Venta> listarVentasEntreFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        validarRangoFechas(desde, hasta);
        return ventaDAO.listarVentasEntreFechas(desde, hasta);
    }

    public List<Venta> listarTodasLasVentas() throws SQLException {
        return ventaDAO.listarTodas();
    }

    public List<DetalleVenta> obtenerDetallesDeVenta(int idVenta) throws SQLException {
        return ventaDAO.listarDetallesPorVenta(idVenta);
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    private void validarVenta(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula.");
        }
        if (venta.getUsuario() == null || venta.getUsuario().getIdUsuario() <= 0) {
            throw new IllegalArgumentException("La venta debe tener un usuario responsable.");
        }
        if (!venta.getUsuario().esAdministrativo()) {
            throw new IllegalArgumentException("Solo un usuario con perfil Administrativo puede registrar ventas.");
        }
        if (venta.getDetalles() == null || venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("Debe incorporar al menos un producto a la venta.");
        }
    }

    private void validarRangoFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Debe indicar las fechas 'desde' y 'hasta'.");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'.");
        }
    }
}
