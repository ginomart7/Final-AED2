/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.DetalleVenta;
import model.Venta;
import service.VentaService;

/**
 * Panel de recaudacion y consulta de ventas (perfil Gerente).
 * Permite ver lo recaudado en total o filtrado entre fechas, y hacer doble clic
 * en cualquier venta para consultar su comprobante detallado.
 *
 * @author marte
 */
public class PanelRecaudacion extends javax.swing.JPanel {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final VentaService ventaService;
    private DefaultTableModel modeloTabla;
    private List<Venta> ventasMostradas = new ArrayList<>();

    /**
     * Creates new form PanelRecaudacion
     */
    public PanelRecaudacion() {
        this.ventaService = new VentaService();
        initComponents();
        configurarInterfaz();
        conectarEventos();
        cargarTodasLasVentas();
    }

    private void configurarInterfaz() {
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        // Prellenar fechas del mes actual como guia
        LocalDate hoy = LocalDate.now();
        txtFechaDesde.setText(hoy.withDayOfMonth(1).format(FMT_FECHA));
        txtFechaHasta.setText(hoy.format(FMT_FECHA));

        modeloTabla = new DefaultTableModel(
                new Object[]{"Nro. Factura", "Fecha y Hora", "Vendedor", "Cliente", "Total ($)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblVentas.setModel(modeloTabla);
        tblVentas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblVentas.setRowHeight(24);
        tblVentas.setToolTipText("Hacé doble clic en una venta para ver el comprobante detallado");
    }

    private void conectarEventos() {
        btnFiltrar.addActionListener(e -> filtrarEntreFechas());
        txtFechaDesde.addActionListener(e -> filtrarEntreFechas());
        txtFechaHasta.addActionListener(e -> filtrarEntreFechas());
        btnVerTodo.addActionListener(e -> cargarTodasLasVentas());

        tblVentas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    verDetalleVentaSeleccionada();
                }
            }
        });
    }

    public void cargarTodasLasVentas() {
        try {
            ventasMostradas = ventaService.listarTodasLasVentas();
            double total = ventaService.obtenerTotalRecaudado();
            refrescarTabla(total);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar las ventas:\n" + ex.getMessage(),
                    "Error de Base de Datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void filtrarEntreFechas() {
        LocalDate desde;
        LocalDate hasta;
        try {
            desde = LocalDate.parse(txtFechaDesde.getText().trim(), FMT_FECHA);
            hasta = LocalDate.parse(txtFechaHasta.getText().trim(), FMT_FECHA);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingresá fechas válidas con el formato dd/MM/yyyy (por ejemplo: 20/11/2026).",
                    "Formato de fecha inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            ventasMostradas = ventaService.listarVentasEntreFechas(desde, hasta);
            double total = ventaService.obtenerTotalRecaudadoEntreFechas(desde, hasta);
            refrescarTabla(total);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Rango inválido", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo consultar la recaudación:\n" + ex.getMessage(),
                    "Error de Base de Datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void verDetalleVentaSeleccionada() {
        int fila = tblVentas.getSelectedRow();
        if (fila < 0 || fila >= ventasMostradas.size()) {
            return;
        }
        Venta venta = ventasMostradas.get(fila);
        try {
            List<DetalleVenta> detalles = ventaService.obtenerDetallesDeVenta(venta.getIdVenta());
            venta.setDetalles(detalles);
            String comprobante = ventaService.generarComprobanteTexto(venta);

            JTextArea area = new JTextArea(comprobante, 18, 50);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Detalle de Factura #" + venta.getIdVenta(),
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cargar el detalle de la venta:\n" + ex.getMessage(),
                    "Error de Base de Datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void refrescarTabla(double totalRecaudado) {
        modeloTabla.setRowCount(0);
        for (Venta v : ventasMostradas) {
            modeloTabla.addRow(new Object[]{
                String.format("#%06d", v.getIdVenta()),
                v.getFechaHora() != null ? v.getFechaHora().format(FMT_FECHA_HORA) : "-",
                v.getUsuario() != null ? v.getUsuario().getNombre() : "-",
                v.getCliente() != null ? v.getCliente().getNombre() : "Consumidor Final",
                String.format("%.2f", v.getTotal())
            });
        }
        lblTotalRecaudado.setText(String.format("TOTAL RECAUDADO: $ %.2f", totalRecaudado));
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
        txtFechaDesde = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtFechaHasta = new javax.swing.JTextField();
        btnFiltrar = new javax.swing.JButton();
        btnVerTodo = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVentas = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        lblTotalRecaudado = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());

        jLabel1.setText("Desde (dd/MM/yyyy):");
        jPanel1.add(jLabel1);

        txtFechaDesde.setColumns(10);
        jPanel1.add(txtFechaDesde);

        jLabel2.setText("Hasta (dd/MM/yyyy):");
        jPanel1.add(jLabel2);

        txtFechaHasta.setColumns(10);
        jPanel1.add(txtFechaHasta);

        btnFiltrar.setText("Filtrar");
        jPanel1.add(btnFiltrar);

        btnVerTodo.setText("Ver Todo");
        jPanel1.add(btnVerTodo);

        add(jPanel1, java.awt.BorderLayout.NORTH);

        tblVentas.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblVentas);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        lblTotalRecaudado.setFont(new java.awt.Font("sansserif", 1, 18)); // NOI18N
        lblTotalRecaudado.setText("TOTAL RECAUDADO: $ 0.00");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 960, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblTotalRecaudado)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(lblTotalRecaudado)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        add(jPanel2, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnVerTodo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTotalRecaudado;
    private javax.swing.JTable tblVentas;
    private javax.swing.JTextField txtFechaDesde;
    private javax.swing.JTextField txtFechaHasta;
    // End of variables declaration//GEN-END:variables
}
