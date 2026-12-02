/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Cliente;
import model.DetalleVenta;
import model.Producto;
import model.Usuario;
import model.Venta;
import service.ProductoService;
import service.VentaService;

/**
 * Panel de registro de ventas (perfil Administrativo).
 * Permite cargar productos por codigo y cantidad validando stock, calcular subtotales/total
 * y confirmar la venta en una transaccion JDBC que descuenta stock automaticamente.
 *
 * @author marte
 */
public class PanelVentas extends javax.swing.JPanel {

    private final ProductoService productoService;
    private final VentaService ventaService;
    private final Usuario usuarioActual;
    private final Runnable onVentaConfirmada;

    private DefaultTableModel modeloCarrito;
    private List<Cliente> clientesDisponibles = new ArrayList<>();
    private Venta ventaActual;

    /**
     * Constructor por defecto (para compatibilidad con el disenador de NetBeans).
     */
    public PanelVentas() {
        this(null, null);
    }

    /**
     * Constructor principal usado desde MainFrame con el usuario autenticado.
     */
    public PanelVentas(Usuario usuarioActual, Runnable onVentaConfirmada) {
        this.productoService = new ProductoService();
        this.ventaService = new VentaService();
        this.usuarioActual = usuarioActual;
        this.onVentaConfirmada = onVentaConfirmada;
        initComponents();
        configurarInterfaz();
        conectarEventos();
        cargarClientes();
        iniciarNuevaVenta();
    }

    private void configurarInterfaz() {
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jPanel2.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        modeloCarrito = new DefaultTableModel(
                new Object[]{"Código", "Descripción", "Precio Unit. ($)", "Cantidad", "Subtotal ($)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCarrito.setModel(modeloCarrito);
        tblCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblCarrito.setRowHeight(24);
    }

    private void conectarEventos() {
        btnAgregarItem.addActionListener(e -> agregarItemAlCarrito());
        txtCodigoProducto.addActionListener(e -> {
            txtCantidad.requestFocusInWindow();
            txtCantidad.selectAll();
        });
        txtCantidad.addActionListener(e -> agregarItemAlCarrito());
        jButton1.addActionListener(e -> quitarItemSeleccionado()); // Boton "Quitar seleccion"
        jButton2.addActionListener(e -> confirmarVenta());         // Boton "Confirmar Venta"
    }

    private void cargarClientes() {
        try {
            clientesDisponibles = ventaService.listarClientes();
            DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
            modelo.addElement("(Consumidor Final)");
            for (Cliente c : clientesDisponibles) {
                modelo.addElement(c.getNombre());
            }
            cmbCliente.setModel(modelo);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar los clientes:\n" + ex.getMessage(),
                    "Error de Base de Datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void iniciarNuevaVenta() {
        ventaActual = new Venta(usuarioActual, null);
        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }
        txtCodigoProducto.setText("");
        txtCantidad.setText("1");
        refrescarCarrito();
    }

    private void agregarItemAlCarrito() {
        String codigo = txtCodigoProducto.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresá el código del producto.", "Dato requerido", JOptionPane.WARNING_MESSAGE);
            txtCodigoProducto.requestFocusInWindow();
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero mayor a cero.", "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
            txtCantidad.requestFocusInWindow();
            return;
        }

        try {
            Producto producto = productoService.buscarPorCodigo(codigo);
            if (producto == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "No existe ningún producto con el código: " + codigo.toUpperCase(),
                        "Producto no encontrado",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Venta.agregarDetalle valida producto activo, acumula si ya existe y verifica stock suficiente
            ventaActual.agregarDetalle(producto, cantidad);
            refrescarCarrito();

            txtCodigoProducto.setText("");
            txtCantidad.setText("1");
            txtCodigoProducto.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock insuficiente / Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al consultar el producto:\n" + ex.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void quitarItemSeleccionado() {
        int fila = tblCarrito.getSelectedRow();
        if (fila < 0 || fila >= ventaActual.getDetalles().size()) {
            JOptionPane.showMessageDialog(this, "Seleccioná una fila del carrito para quitar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DetalleVenta detalle = ventaActual.getDetalles().get(fila);
        ventaActual.quitarDetalle(detalle.getProducto().getIdProducto());
        refrescarCarrito();
    }

    private void confirmarVenta() {
        if (ventaActual.getDetalles().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregá al menos un producto antes de confirmar la venta.", "Carrito vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idxCliente = cmbCliente.getSelectedIndex();
        if (idxCliente > 0 && (idxCliente - 1) < clientesDisponibles.size()) {
            ventaActual.setCliente(clientesDisponibles.get(idxCliente - 1));
        } else {
            ventaActual.setCliente(null);
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                String.format("¿Confirmar la venta por un total de $ %.2f?", ventaActual.getTotal()),
                "Confirmar Venta",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Venta ventaRegistrada = ventaService.registrarVenta(ventaActual);
            String comprobante = ventaService.generarComprobanteTexto(ventaRegistrada);

            JTextArea area = new JTextArea(comprobante, 18, 50);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Venta registrada - Factura #" + ventaRegistrada.getIdVenta(),
                    JOptionPane.INFORMATION_MESSAGE
            );

            iniciarNuevaVenta();

            // Notificar a PanelProductos para que actualice el stock en pantalla
            if (onVentaConfirmada != null) {
                onVentaConfirmada.run();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo completar la venta", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error al registrar la venta:\n" + ex.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescarCarrito() {
        modeloCarrito.setRowCount(0);
        for (DetalleVenta d : ventaActual.getDetalles()) {
            modeloCarrito.addRow(new Object[]{
                d.getProducto().getCodigo(),
                d.getProducto().getDescripcion(),
                String.format("%.2f", d.getPrecioUnitario()),
                d.getCantidad(),
                String.format("%.2f", d.getSubtotal())
            });
        }
        lblTotal.setText(String.format("TOTAL: $ %.2f", ventaActual.getTotal()));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtCodigoProducto = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtCantidad = new javax.swing.JTextField();
        btnAgregarItem = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        cmbCliente = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCarrito = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        lblTotal = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        jLabel1.setText("Codigo:");
        jPanel1.add(jLabel1);

        txtCodigoProducto.setColumns(10);
        jPanel1.add(txtCodigoProducto);

        jLabel2.setText("Cantidad:");
        jPanel1.add(jLabel2);

        txtCantidad.setColumns(5);
        jPanel1.add(txtCantidad);

        btnAgregarItem.setText("Agregar");
        jPanel1.add(btnAgregarItem);

        jButton1.setText("Quitar seleccion");
        jPanel1.add(jButton1);

        jLabel3.setText("Cliente (opcional)");
        jPanel1.add(jLabel3);

        cmbCliente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel1.add(cmbCliente);

        add(jPanel1, java.awt.BorderLayout.NORTH);

        tblCarrito.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblCarrito);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel2.setLayout(new java.awt.BorderLayout());

        lblTotal.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        lblTotal.setText("TOTAL: $ 0.00");
        jPanel2.add(lblTotal, java.awt.BorderLayout.WEST);

        jButton2.setFont(new java.awt.Font("sansserif", 1, 14)); // NOI18N
        jButton2.setText("Confirmar Venta");
        jPanel2.add(jButton2, java.awt.BorderLayout.EAST);

        add(jPanel2, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregarItem;
    private javax.swing.JComboBox<String> cmbCliente;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblCarrito;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtCodigoProducto;
    // End of variables declaration//GEN-END:variables
}
