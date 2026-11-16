package config;

import java.awt.GraphicsEnvironment;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import vistas.LoginFrame;

/** Prepara los datos antes de abrir cualquier pantalla. */
public final class Inicio {

    private Inicio() {
    }

    public static void main(String[] args) {
        try {
            BaseDatos.inicializar();
        } catch (BaseDatos.ErrorInicializacion ex) {
            System.err.println(ex.getMessage());
            if (!GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "No se pudo iniciar PuntoVenta", JOptionPane.ERROR_MESSAGE);
            }
            System.exit(1);
            return;
        }
        if (args.length == 1 && "--comprobar-base".equals(args[0])) {
            System.out.println("Base SQLite preparada: " + BaseDatos.ruta());
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                new LoginFrame().setVisible(true);
            } catch (BaseDatos.ErrorInicializacion ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "No se pudo iniciar PuntoVenta", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
