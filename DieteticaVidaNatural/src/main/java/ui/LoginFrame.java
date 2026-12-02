package ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Usuario;
import service.AuthService;

/**
 * Pantalla de inicio de sesion de Dietetica Vida Natural.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService;

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;

    public LoginFrame() {
        this.authService = new AuthService();
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        setTitle("Iniciar Sesión - Dietética Vida Natural");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 320);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel(new GridBagLayout());
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Titulo
        JLabel lblTitulo = new JLabel("Dietética Vida Natural", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(46, 125, 50));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        panelPrincipal.add(lblTitulo, gbc);

        // Subtitulo
        JLabel lblSubtitulo = new JLabel("Sistema de Gestión de Stock y Ventas", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitulo.setForeground(Color.DARK_GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        panelPrincipal.add(lblSubtitulo, gbc);

        // Usuario
        JLabel lblUsuario = new JLabel("Usuario");
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        panelPrincipal.add(lblUsuario, gbc);

        txtUsuario = new JTextField();
        txtUsuario.setPreferredSize(new Dimension(260, 32));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        panelPrincipal.add(txtUsuario, gbc);

        // Contrasena
        JLabel lblPassword = new JLabel("Contraseña");
        lblPassword.setFont(new Font("SansSerif", Font.BOLD, 12));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        panelPrincipal.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(260, 32));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 18, 0);
        panelPrincipal.add(txtPassword, gbc);

        // Boton ingresar
        btnIngresar = new JButton("Ingresar");
        btnIngresar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnIngresar.setPreferredSize(new Dimension(140, 36));
        btnIngresar.addActionListener(e -> intentarLogin());
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelPrincipal.add(btnIngresar, gbc);

        setContentPane(panelPrincipal);
        getRootPane().setDefaultButton(btnIngresar);
    }

    private void intentarLogin() {
        String username = txtUsuario.getText();
        String password = new String(txtPassword.getPassword());

        try {
            Usuario usuario = authService.login(username, password);
            MainFrame mainFrame = new MainFrame(usuario);
            mainFrame.setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Credenciales inválidas",
                    JOptionPane.WARNING_MESSAGE
            );
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo conectar con la base de datos.\nVerificá que el servicio de MySQL esté iniciado.\n\nDetalle: " + ex.getMessage(),
                    "Error de conexión",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
