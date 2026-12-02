package ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicacion Dietetica Vida Natural.
 * Configura el Look & Feel Nimbus nativo de Swing y lanza LoginFrame.
 */
public class MainApp {

    public static void main(String[] args) {
        aplicarLookAndFeelNimbus();

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }

    private static void aplicarLookAndFeelNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            // Traducir botones estandar de JOptionPane al espanol en toda la aplicacion
            UIManager.put("OptionPane.yesButtonText", "Sí");
            UIManager.put("OptionPane.noButtonText", "No");
            UIManager.put("OptionPane.cancelButtonText", "Cancelar");
            UIManager.put("OptionPane.okButtonText", "Aceptar");
        } catch (Exception e) {
            System.err.println("No se pudo aplicar Look & Feel Nimbus, se usara el predeterminado: " + e.getMessage());
        }
    }
}
