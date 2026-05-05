import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicación.
 *
 * Lanza la VentanaPrincipal en el hilo de eventos de Swing (EDT)
 * que es lo correcto para cualquier aplicación Swing.
 */
public class Main {
    public static void main(String[] args) {
        // Look & Feel del sistema (se ve más nativo)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si falla, se usa el L&F por defecto - no pasa nada
        }

        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal v = new VentanaPrincipal();
            v.setVisible(true);
        });
    }
}
