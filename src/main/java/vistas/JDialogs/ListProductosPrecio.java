package vistas.JDialogs;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.regex.Pattern;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Producto;
import provider.ProductoProvider;
import vistas.MenuFrame;

/**
 *
 * @author Kevin
 */
public class ListProductosPrecio extends javax.swing.JDialog {

    private DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // No editable
        }
    };

    private Object[] objetos = new Object[3];
    private TableRowSorter trsFiltro;
    // Variable para controlar el tiempo de espera (debounce)
    private Timer timerDebounce;

    public ListProductosPrecio(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        resetFocus();
        cargarProds();
        inicializarFiltros();
    }

    private void resetFocus() {
        buscarTxt.requestFocusInWindow();
    }

    public void cargarProds() {
        // 1. Inicializamos el modelo
        inicializarModeloTabla();

        // 2. Cargar los productos en segundo plano
        cargarProductosEnSegundoPlano();
    }

    // Método que inicializa el modelo de la tabla
    private void inicializarModeloTabla() {
        modelo.setRowCount(0); // Limpiar las filas del modelo
        modelo.setColumnCount(0); // Limpiar las columnas del modelo

        // Definir las columnas
        modelo.addColumn("ID");
        modelo.addColumn("N°");
        modelo.addColumn("CODIGO");
        modelo.addColumn("DESCRIPCION");
        modelo.addColumn("PRECIO MENOR");
        modelo.addColumn("PRECIO MAYOR");

        // Asignar el modelo a la tabla
        tableProducto.setModel(modelo);
        tableProducto.getColumnModel().getColumn(0).setMinWidth(0);
        tableProducto.getColumnModel().getColumn(0).setMaxWidth(0);
    }

    // Método que inicia un hilo para cargar los productos en segundo plano
    private void cargarProductosEnSegundoPlano() {
        new Thread(() -> {
            try {
                ArrayList<Producto> productos = obtenerProductos(); // Obtener los productos

                // Comprobar si la lista está vacía
                if (productos == null || productos.isEmpty()) {
                    System.out.println("No se encontraron productos");
                    return;
                }

                int num = 1; // Contador para enumerar los productos
                for (Producto producto : productos) {
                    final int currentNum = num++; // Guardar el número actual del producto

                    // Actualizar la tabla en el hilo EDT
                    SwingUtilities.invokeLater(() -> agregarFila(producto, currentNum));
                }
            } catch (Exception e) {
                e.printStackTrace(); // Mostrar detalles del error
            }
        }).start(); // Iniciar el hilo
    }

    // Método que obtiene la lista de productos desde el proveedor
    private ArrayList<Producto> obtenerProductos() {
        return new ProductoProvider().ListaProducto();
    }

    // Método que agrega una fila al modelo de la tabla
    private void agregarFila(Producto producto, int numero) {
        // Evitar valores nulos o cero en los precios
        Object precioMenor = producto.getPrecioMenor() != 0 ? producto.getPrecioMenor() : "N/A";
        Object precioMayor = producto.getPrecioMayor() != 0 ? producto.getPrecioMayor() : "N/A";

        // Añadir la fila al modelo
        modelo.addRow(new Object[]{
            producto.getId_producto(),
            numero,
            producto.getCodigo(),
            producto.getDescripcion(),
            precioMenor,
            precioMayor
        });
    }

    private void inicializarFiltros() {
        // Inicializar el TableRowSorter una vez
        trsFiltro = new TableRowSorter<>(modelo);
        tableProducto.setRowSorter(trsFiltro);

        // Asignar el KeyListener para buscar
        buscarTxt.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(final KeyEvent e) {
                filtro(); // Llamar al método filtro aquí
            }
        });
    }

    public void filtro() {
        int columnaABuscar = 2; // Buscar en la columna de "CODIGO"

        // Inicializar el TableRowSorter si no está ya creado
        if (trsFiltro == null) {
            trsFiltro = new TableRowSorter<>(modelo);
            tableProducto.setRowSorter(trsFiltro); // Asignar el TableRowSorter a la tabla
        }

        // Detener el temporizador anterior si está corriendo
        if (timerDebounce != null) {
            timerDebounce.stop();
        }

        // Crear un nuevo temporizador para aplicar el filtro después de 300 ms
        timerDebounce = new Timer(300, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                String textoBusqueda = buscarTxt.getText().trim(); // Limpiar espacios innecesarios
                if (textoBusqueda.length() == 0) {
                    trsFiltro.setRowFilter(null); // Si no hay texto, no aplicar filtro
                } else {
                    trsFiltro.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(textoBusqueda), columnaABuscar));
                }
                timerDebounce.stop(); // Detener el temporizador tras aplicar el filtro
            }
        });

        timerDebounce.setRepeats(false); // El temporizador se ejecuta solo una vez tras la pausa
        timerDebounce.start(); // Iniciar el temporizador para aplicar el filtro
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
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tableProducto = new javax.swing.JTable();
        buscarTxt = new javax.swing.JTextField();
        enviarBtn = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel2.setText("Lista de Productos");

        tableProducto.setModel(new javax.swing.table.DefaultTableModel(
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
        tableProducto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableProductoMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tableProducto);

        buscarTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        buscarTxt.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                buscarTxtFocusLost(evt);
            }
        });
        buscarTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buscarTxtActionPerformed(evt);
            }
        });

        enviarBtn.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        enviarBtn.setText("Enviar");
        enviarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                enviarBtnActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("     Código de Barras");
        jLabel1.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(51, 204, 255), null));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 651, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(enviarBtn)))
                .addContainerGap())
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(buscarTxt)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 259, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(buscarTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 327, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(enviarBtn)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(12, 12, 12)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void enviarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_enviarBtnActionPerformed
        int filaSeleccionada = tableProducto.getSelectedRow();
        if (filaSeleccionada != -1) {
            // Convertir el índice de la fila seleccionada en la vista al índice del modelo real
            int filaReal = tableProducto.convertRowIndexToModel(filaSeleccionada);

            // Ahora obtener los valores del modelo real usando el índice filaReal
            objetos[0] = modelo.getValueAt(filaReal, 0);
            objetos[1] = modelo.getValueAt(filaReal, 3);
            objetos[2] = modelo.getValueAt(filaReal, 4);

            System.out.println("Valor de la columna 0 (fila en el modelo real): " + objetos[0]);

            // Pasar los datos a la función recibirDatosTablaListaProd
            ((MenuFrame) getParent()).recibirDatosTablaListaProd(objetos);

            this.dispose();
        }
    }//GEN-LAST:event_enviarBtnActionPerformed

    private void tableProductoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableProductoMouseClicked
        // Obtener la fila seleccionada
        int filaSeleccionada = tableProducto.getSelectedRow();

        // Convertir el índice de la fila según el sorter, si hay un filtro activo
        int filaReal = tableProducto.convertRowIndexToModel(filaSeleccionada);

        // Obtener el valor de la columna 0
        Object valorColumna0 = tableProducto.getModel().getValueAt(filaReal, 0);

        // Imprimir o utilizar el valor de la columna 0
        System.out.println("Valor de la columna 0: " + valorColumna0);
    }//GEN-LAST:event_tableProductoMouseClicked

    private void buscarTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buscarTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_buscarTxtActionPerformed

    private void buscarTxtFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_buscarTxtFocusLost
        resetFocus();
    }//GEN-LAST:event_buscarTxtFocusLost

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField buscarTxt;
    private javax.swing.JButton enviarBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tableProducto;
    // End of variables declaration//GEN-END:variables
}
