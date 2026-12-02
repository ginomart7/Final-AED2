/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package ui;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.Categoria;
import model.Producto;
import model.Proveedor;
import service.ProductoService;

/**
 * Panel de gestion de productos (perfil Administrativo).
 * Permite alta, modificacion, baja logica/reactivacion, busqueda por codigo y listado.
 *
 * @author marte
 */
public class PanelProductos extends javax.swing.JPanel {

    private final ProductoService productoService;
    private DefaultTableModel modeloTabla;
    private List<Producto> productosMostrados = new ArrayList<>();
    private List<Categoria> categoriasDisponibles = new ArrayList<>();
    private List<Proveedor> proveedoresDisponibles = new ArrayList<>();
    private Producto productoSeleccionado;

    /**
     * Creates new form PanelProductos
     */
    public PanelProductos() {
        this.productoService = new ProductoService();
        initComponents();
        configurarInterfaz();
        conectarEventos();
        cargarCombos();
        cargarProductos();
    }

    private void configurarInterfaz() {
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        jPanel2.setBorder(BorderFactory.createTitledBorder("Datos del Producto"));
        jPanel3.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        modeloTabla = new DefaultTableModel(
                new Object[]{"Código", "Descripción", "Categoría", "Proveedor", "Precio ($)", "Stock", "Stock Mín.", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblProductos.setModel(modeloTabla);
        tblProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProductos.setRowHeight(24);
    }

    private void conectarEventos() {
        btnBuscar.addActionListener(e -> buscarPorCodigo());
        txtBuscarCodigo.addActionListener(e -> buscarPorCodigo());
        btnMostrarTodos.addActionListener(e -> {
            txtBuscarCodigo.setText("");
            cargarProductos();
        });
        chkIncluirInactivos.addActionListener(e -> cargarProductos());

        btnModificar.addActionListener(e -> modificarProducto());
        btnBajaLogica.addActionListener(e -> cambiarEstadoProducto());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        tblProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionEnFormulario();
            }
        });
    }

    private void cargarCombos() {
        try {
            categoriasDisponibles = productoService.listarCategorias();
            DefaultComboBoxModel<String> modCat = new DefaultComboBoxModel<>();
            for (Categoria c : categoriasDisponibles) {
                modCat.addElement(c.getNombre());
            }
            cmbCategoria.setModel(modCat);

            proveedoresDisponibles = productoService.listarProveedoresActivos();
            DefaultComboBoxModel<String> modProv = new DefaultComboBoxModel<>();
            modProv.addElement("(Sin proveedor)");
            for (Proveedor p : proveedoresDisponibles) {
                modProv.addElement(p.getRazonSocial());
            }
            cmbProveedores.setModel(modProv);
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudieron cargar categorías o proveedores", ex);
        }
    }

    public void cargarProductos() {
        try {
            boolean incluirInactivos = chkIncluirInactivos.isSelected();
            productosMostrados = incluirInactivos
                    ? productoService.listarTodosLosProductos()
                    : productoService.listarProductosActivos();
            refrescarTabla();
            limpiarFormulario();
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudieron listar los productos", ex);
        }
    }

    private void buscarPorCodigo() {
        String codigo = txtBuscarCodigo.getText().trim();
        if (codigo.isEmpty()) {
            cargarProductos();
            return;
        }
        try {
            Producto encontrado = productoService.buscarPorCodigo(codigo);
            productosMostrados = new ArrayList<>();
            if (encontrado != null) {
                productosMostrados.add(encontrado);
                refrescarTabla();
                tblProductos.setRowSelectionInterval(0, 0);
            } else {
                refrescarTabla();
                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró ningún producto con el código: " + codigo.toUpperCase(),
                        "Sin resultados",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (SQLException ex) {
            mostrarErrorBD("Error al buscar producto", ex);
        }
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        for (Producto p : productosMostrados) {
            modeloTabla.addRow(new Object[]{
                p.getCodigo(),
                p.getDescripcion(),
                p.getCategoria() != null ? p.getCategoria().getNombre() : "-",
                p.getProveedor() != null ? p.getProveedor().getRazonSocial() : "-",
                String.format("%.2f", p.getPrecioUnitario()),
                p.getStockActual(),
                p.getStockMinimo(),
                p.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    private void cargarSeleccionEnFormulario() {
        int fila = tblProductos.getSelectedRow();
        if (fila < 0 || fila >= productosMostrados.size()) {
            return;
        }
        productoSeleccionado = productosMostrados.get(fila);
        txtCodigo.setText(productoSeleccionado.getCodigo());
        txtDescripcion.setText(productoSeleccionado.getDescripcion());
        txtPrecio.setText(String.valueOf(productoSeleccionado.getPrecioUnitario()));
        txtStockActual.setText(String.valueOf(productoSeleccionado.getStockActual()));
        txtStockMinimo.setText(String.valueOf(productoSeleccionado.getStockMinimo()));

        // Seleccionar categoria correspondiente
        if (productoSeleccionado.getCategoria() != null) {
            for (int i = 0; i < categoriasDisponibles.size(); i++) {
                if (categoriasDisponibles.get(i).getIdCategoria() == productoSeleccionado.getCategoria().getIdCategoria()) {
                    cmbCategoria.setSelectedIndex(i);
                    break;
                }
            }
        }

        // Seleccionar proveedor correspondiente (indice 0 = Sin proveedor)
        if (productoSeleccionado.getProveedor() == null) {
            cmbProveedores.setSelectedIndex(0);
        } else {
            int idxProv = 0;
            for (int i = 0; i < proveedoresDisponibles.size(); i++) {
                if (proveedoresDisponibles.get(i).getIdProveedor() == productoSeleccionado.getProveedor().getIdProveedor()) {
                    idxProv = i + 1;
                    break;
                }
            }
            cmbProveedores.setSelectedIndex(idxProv);
        }

        btnBajaLogica.setText(productoSeleccionado.isActivo() ? "Dar de Baja" : "Reactivar");
    }

    private Producto leerFormulario() {
        Producto p = new Producto();
        if (productoSeleccionado != null) {
            p.setIdProducto(productoSeleccionado.getIdProducto());
            p.setActivo(productoSeleccionado.isActivo());
        }
        p.setCodigo(txtCodigo.getText().trim());
        p.setDescripcion(txtDescripcion.getText().trim());

        try {
            p.setPrecioUnitario(Double.parseDouble(txtPrecio.getText().trim().replace(",", ".")));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El precio unitario debe ser un número válido (ej: 2450.50).");
        }

        try {
            p.setStockActual(Integer.parseInt(txtStockActual.getText().trim()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El stock actual debe ser un número entero.");
        }

        try {
            p.setStockMinimo(Integer.parseInt(txtStockMinimo.getText().trim()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El stock mínimo debe ser un número entero.");
        }

        int idxCat = cmbCategoria.getSelectedIndex();
        if (idxCat >= 0 && idxCat < categoriasDisponibles.size()) {
            p.setCategoria(categoriasDisponibles.get(idxCat));
        }

        int idxProv = cmbProveedores.getSelectedIndex();
        if (idxProv > 0 && (idxProv - 1) < proveedoresDisponibles.size()) {
            p.setProveedor(proveedoresDisponibles.get(idxProv - 1));
        } else {
            p.setProveedor(null);
        }

        return p;
    }

    private void registrarProducto() {
        try {
            Producto nuevo = leerFormulario();
            nuevo.setIdProducto(0);
            nuevo.setActivo(true);
            productoService.registrarProducto(nuevo);
            JOptionPane.showMessageDialog(this, "Producto registrado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarProductos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo registrar el producto", ex);
        }
    }

    private void modificarProducto() {
        if (productoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná primero un producto de la tabla para modificar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Producto actualizado = leerFormulario();
            productoService.modificarProducto(actualizado);
            JOptionPane.showMessageDialog(this, "Producto modificado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarProductos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo modificar el producto", ex);
        }
    }

    private void cambiarEstadoProducto() {
        if (productoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccioná primero un producto de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean darDeBaja = productoSeleccionado.isActivo();
        String accion = darDeBaja ? "dar de baja lógica" : "reactivar";
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Confirmás " + accion + " el producto \"" + productoSeleccionado.getDescripcion() + "\"?",
                "Confirmar acción",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (darDeBaja) {
                productoService.darDeBajaProducto(productoSeleccionado.getIdProducto());
            } else {
                productoService.reactivarProducto(productoSeleccionado.getIdProducto());
            }
            JOptionPane.showMessageDialog(this, "Estado del producto actualizado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarProductos();
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo cambiar el estado del producto", ex);
        }
    }

    private void limpiarFormulario() {
        productoSeleccionado = null;
        tblProductos.clearSelection();
        txtCodigo.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStockActual.setText("");
        txtStockMinimo.setText("");
        if (cmbCategoria.getItemCount() > 0) {
            cmbCategoria.setSelectedIndex(0);
        }
        if (cmbProveedores.getItemCount() > 0) {
            cmbProveedores.setSelectedIndex(0);
        }
        btnBajaLogica.setText("Dar de Baja");
        txtCodigo.requestFocusInWindow();
    }

    private void mostrarErrorBD(String mensaje, SQLException ex) {
        JOptionPane.showMessageDialog(this, mensaje + ":\n" + ex.getMessage(), "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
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
        txtBuscarCodigo = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnMostrarTodos = new javax.swing.JButton();
        chkIncluirInactivos = new javax.swing.JCheckBox();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductos = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        label = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jlabel = new javax.swing.JLabel();
        txtDescripcion = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        cmbCategoria = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cmbProveedores = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtStockActual = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtStockMinimo = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnBajaLogica = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        jLabel1.setText("Buscar por codigo:");
        jPanel1.add(jLabel1);

        txtBuscarCodigo.setColumns(12);
        jPanel1.add(txtBuscarCodigo);

        btnBuscar.setText("Buscar");
        jPanel1.add(btnBuscar);

        btnMostrarTodos.setText("Mostrar Todos");
        jPanel1.add(btnMostrarTodos);

        chkIncluirInactivos.setText("Ver inactivos");
        jPanel1.add(chkIncluirInactivos);

        add(jPanel1, java.awt.BorderLayout.NORTH);

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblProductos);

        add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel3.setLayout(new java.awt.GridLayout(4, 4, 10, 8));

        label.setText("Codigo:");
        jPanel3.add(label);
        jPanel3.add(txtCodigo);

        jlabel.setText("Descripcion:");
        jPanel3.add(jlabel);
        jPanel3.add(txtDescripcion);

        jLabel2.setText("Categoria:");
        jPanel3.add(jLabel2);

        cmbCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(cmbCategoria);

        jLabel3.setText("Proveedores:");
        jPanel3.add(jLabel3);

        cmbProveedores.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbProveedores.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbProveedoresActionPerformed(evt);
            }
        });
        jPanel3.add(cmbProveedores);

        jLabel4.setText("Precio Unitario:");
        jPanel3.add(jLabel4);
        jPanel3.add(txtPrecio);

        jLabel5.setText("Stock Actual:");
        jPanel3.add(jLabel5);
        jPanel3.add(txtStockActual);

        jLabel6.setText("Stock Minimo:");
        jPanel3.add(jLabel6);
        jPanel3.add(txtStockMinimo);

        jPanel2.add(jPanel3, java.awt.BorderLayout.CENTER);

        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        jPanel4.add(btnRegistrar);

        btnModificar.setText("Modificar");
        jPanel4.add(btnModificar);

        btnBajaLogica.setText("Dar de Baja");
        jPanel4.add(btnBajaLogica);

        btnLimpiar.setText("Limpiar");
        jPanel4.add(btnLimpiar);

        jPanel2.add(jPanel4, java.awt.BorderLayout.SOUTH);

        add(jPanel2, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void cmbProveedoresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbProveedoresActionPerformed
        // Sin accion directa: el proveedor se lee al registrar/modificar
    }//GEN-LAST:event_cmbProveedoresActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        registrarProducto();
    }//GEN-LAST:event_btnRegistrarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBajaLogica;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnMostrarTodos;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JCheckBox chkIncluirInactivos;
    private javax.swing.JComboBox<String> cmbCategoria;
    private javax.swing.JComboBox<String> cmbProveedores;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel jlabel;
    private javax.swing.JLabel label;
    private javax.swing.JTable tblProductos;
    private javax.swing.JTextField txtBuscarCodigo;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtStockActual;
    private javax.swing.JTextField txtStockMinimo;
    // End of variables declaration//GEN-END:variables
}
