package vistas;

import config.SesionEmpleado;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import provider.TransferenciaDatosProvider;
import provider.TransferenciaDatosProvider.Analisis;

/** Pantalla escrita a mano; no contiene bloques generados por NetBeans. */
public class TransferenciaDatosDialog extends JDialog {

    private final TransferenciaDatosProvider provider = new TransferenciaDatosProvider();
    private final JButton importar = new JButton("Importar productos");
    private final JButton exportar = new JButton("Exportar productos");
    private final JButton copia = new JButton("Exportar base completa");
    private final JButton reemplazar = new JButton("Reemplazar toda la base");
    private final JButton cerrar = new JButton("Cerrar");
    private final JProgressBar progreso = new JProgressBar();
    private final JLabel estado = new JLabel("Seleccione una operación. Los archivos de origen no se modifican.");

    public TransferenciaDatosDialog(Window parent) {
        super(parent, "Importación y exportación de datos", ModalityType.APPLICATION_MODAL);
        JPanel contenido = new JPanel(new BorderLayout(12, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JTextArea ayuda = texto("Base en uso: " + provider.baseActual() + "\n\n"
                + "Productos: actualiza por código y agrega los nuevos. Incluye rubros, proveedores, marcas "
                + "y otras relaciones disponibles. Conserva ventas, clientes y usuarios.\n"
                + "Base completa: incluye todos los datos y las cuentas de acceso.");
        contenido.add(ayuda, BorderLayout.NORTH);
        JPanel acciones = new JPanel(new GridLayout(2, 2, 12, 12));
        acciones.add(tarjeta(importar, "Desde otra base SQLite. Se crea un respaldo antes de importar."));
        acciones.add(tarjeta(exportar, "Solo productos y los registros relacionados que utilizan."));
        acciones.add(tarjeta(copia, "Una copia completa de la base para guardar o trasladar."));
        acciones.add(tarjeta(reemplazar, "Sustituye todos los datos. Requiere una sesión de administrador."));
        contenido.add(acciones, BorderLayout.CENTER);
        JPanel pie = new JPanel(new BorderLayout(8, 8));
        JPanel avance = new JPanel(new BorderLayout(4, 4));
        avance.add(estado, BorderLayout.NORTH);
        avance.add(progreso, BorderLayout.SOUTH);
        pie.add(avance, BorderLayout.CENTER);
        pie.add(cerrar, BorderLayout.EAST);
        contenido.add(pie, BorderLayout.SOUTH);
        setContentPane(contenido);
        importar.addActionListener(e -> seleccionarImportacion(false));
        reemplazar.addActionListener(e -> seleccionarImportacion(true));
        exportar.addActionListener(e -> seleccionarExportacion(false));
        copia.addActionListener(e -> seleccionarExportacion(true));
        cerrar.addActionListener(e -> dispose());
        reemplazar.setEnabled(esAdministrador());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(760, 420));
        pack();
        setLocationRelativeTo(parent);
    }

    private JPanel tarjeta(JButton boton, String descripcion) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.add(boton, BorderLayout.NORTH);
        panel.add(texto(descripcion), BorderLayout.CENTER);
        return panel;
    }

    private JTextArea texto(String contenido) {
        JTextArea area = new JTextArea(contenido);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setFont(new JLabel().getFont());
        return area;
    }

    private boolean esAdministrador() {
        return SesionEmpleado.isActiva() && SesionEmpleado.getEmpleado().getId_rol() != null
                && "Administrador".equalsIgnoreCase(SesionEmpleado.getEmpleado().getId_rol().getDescripcion());
    }

    private JFileChooser selector(String titulo) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(titulo);
        chooser.setFileFilter(new FileNameExtensionFilter("Base SQLite (*.db, *.sqlite, *.sqlite3)", "db", "sqlite", "sqlite3"));
        return chooser;
    }

    private void seleccionarImportacion(boolean completa) {
        if (completa && !esAdministrador()) {
            JOptionPane.showMessageDialog(this, "Solo un administrador puede reemplazar la base.");
            return;
        }
        JFileChooser chooser = selector(completa ? "Elegir base completa" : "Elegir base de productos");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path archivo = chooser.getSelectedFile().toPath();
        ejecutar("Analizando la base seleccionada…", () -> provider.analizar(archivo, completa),
                analisis -> confirmarImportacion(archivo, completa, analisis));
    }

    private void confirmarImportacion(Path archivo, boolean completa, Analisis analisis) {
        String detalles = "Archivo: " + archivo.toAbsolutePath() + "\nProductos: " + analisis.productos()
                + "\nVersión declarada de origen: " + analisis.versionOrigen()
                + " | actual: " + analisis.versionActual() + "\n(La versión 0 no identifica una versión del sistema.)\n\n"
                + (completa ? "Se reemplazarán productos, ventas, clientes, cajas, configuración y usuarios.\n"
                        + "Luego deberá ingresar con una cuenta de la base importada.\n"
                        + "Se conservarán campos adicionales y se adaptarán campos antiguos compatibles.\n"
                        : "Se actualizarán TODOS los campos presentes de los productos con el mismo código, incluido stock y precios.\n"
                        + "Se agregarán productos nuevos y se conservarán los campos ausentes en el origen.\n"
                        + "Las relaciones se identificarán por CUIT, código, descripción o nombre, sin reutilizar IDs ajenos.\n")
                + "Se creará un respaldo automático antes de modificar datos.\n\nDiferencias de estructura:\n"
                + (analisis.diferencias().isEmpty() ? "No se encontraron diferencias."
                        : String.join("\n", analisis.diferencias()));
        JTextArea vista = texto(detalles);
        JScrollPane scroll = new JScrollPane(vista);
        scroll.setPreferredSize(new Dimension(660, 340));
        if (JOptionPane.showConfirmDialog(this, scroll, completa ? "Reemplazar toda la base" : "Confirmar importación",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        if (completa) {
            String confirmacion = JOptionPane.showInputDialog(this,
                    "Guarde su trabajo. Se cerrarán las pantallas abiertas.\nEscriba REEMPLAZAR para continuar:");
            if (!"REEMPLAZAR".equals(confirmacion) || !esAdministrador()) {
                return;
            }
            ejecutar("Reemplazando la base…", () -> provider.reemplazarCompleta(archivo), respaldo -> {
                JOptionPane.showMessageDialog(this, "Base reemplazada. Respaldo anterior:\n" + respaldo
                        + "\nSe abrirá el inicio de sesión con los datos importados.");
                SesionEmpleado.cerrar();
                for (Window ventana : Window.getWindows()) {
                    ventana.dispose();
                }
                new LoginFrame().setVisible(true);
            });
        } else {
            ejecutar("Importando productos y relaciones…", () -> provider.importarProductos(archivo), resultado -> {
                JOptionPane.showMessageDialog(this, "Importación terminada.\nProductos nuevos: " + resultado.agregados()
                        + "\nProductos actualizados: " + resultado.actualizados() + "\nRelaciones procesadas: " + resultado.relaciones()
                        + "\nRespaldo: " + resultado.respaldo() + "\nVuelva a abrir las pantallas de productos para actualizar las listas.");
            });
        }
    }

    private void seleccionarExportacion(boolean completa) {
        JFileChooser chooser = selector(completa ? "Exportar base completa" : "Exportar productos");
        chooser.setSelectedFile(new java.io.File(completa ? "base-completa.db" : "productos.db"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String nombre = chooser.getSelectedFile().getAbsolutePath();
        if (!nombre.toLowerCase(java.util.Locale.ROOT).matches(".*\\.(db|sqlite|sqlite3)$")) {
            nombre += ".db";
        }
        Path destino = Path.of(nombre);
        ejecutar("Exportando datos…", () -> {
            if (completa) {
                provider.exportarCompleta(destino);
            } else {
                provider.exportarProductos(destino);
            }
            return destino;
        }, archivo -> JOptionPane.showMessageDialog(this, "Exportación terminada:\n" + archivo));
    }

    private void ocupado(boolean valor) {
        for (JButton boton : List.of(importar, exportar, copia, cerrar)) {
            boton.setEnabled(!valor);
        }
        reemplazar.setEnabled(!valor && esAdministrador());
        progreso.setIndeterminate(valor);
        setDefaultCloseOperation(valor ? DO_NOTHING_ON_CLOSE : DISPOSE_ON_CLOSE);
    }

    private <T> void ejecutar(String mensaje, Callable<T> tarea, Consumer<T> alCompletar) {
        ocupado(true);
        estado.setText(mensaje);
        new javax.swing.SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                ocupado(false);
                estado.setText("Operación terminada.");
                try {
                    alCompletar.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    estado.setText("La operación no pudo completarse.");
                    JOptionPane.showMessageDialog(TransferenciaDatosDialog.this, ex.getCause().getMessage(),
                            "Transferencia de datos", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
