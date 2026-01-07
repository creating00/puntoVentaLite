/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vistas;

import com.toedter.calendar.JTextFieldDateEditor;
import config.CommonMethods;
import config.IconosPersonalizados;
import config.JPanelImage;
import config.ValidacionDecimal;
import config.ValidacionEnteros;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.Blob;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.sql.rowset.serial.SerialBlob;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AbstractDocument;
import model.Producto;
import model.Proveedor;
import model.Rubro;
import provider.ProductoProvider;
import provider.ProveedorProvider;
import provider.RubroProvider;

/**
 *
 * @author jonat
 */
public class ModificarProductoFrame extends javax.swing.JFrame {

    /**
     * Creates new form ProductoFrame
     */
    private Producto prodP;
    private Rubro rubroSeleccionar;
    private Proveedor proveedorSeleccionar;
    private ArrayList<Proveedor> proveedors;
    private ArrayList<Rubro> rubros;
    private DefaultComboBoxModel<Proveedor> comboModelProveedor;
    private DefaultComboBoxModel<Rubro> comboModelRubro;
    private DecimalFormat df;
    private File fileImg;
    private JPanelImage jpi;

    AdminProductoFrame lpf;

    public ModificarProductoFrame() {

        initComponents();
        codigoTxt.requestFocus();
        df = new DecimalFormat("#.##");
        setLocationRelativeTo(null);
        unidadJP.setVisible(false);
        tipoprecioJP.setVisible(false);
        stockJP.setVisible(false);
        vencimientoJP.setVisible(false);
        botonesBloqueados();
        id_proveedorCbx.removeAllItems();
        id_rubroCbx.removeAllItems();
        seleccionarItem();
        cargarProveedor();
        cargarRubro();
        formateo();
        cerrar();
    }

    public void setProdP(Producto prodP) {
        this.prodP = prodP;
    }

    private void seleccionarItem() {
        rubroSeleccionar = new Rubro();
        rubroSeleccionar.setId_rubro(0L);
        rubroSeleccionar.setDescripcion("SELECCIONAR");

        proveedorSeleccionar = new Proveedor();
        proveedorSeleccionar.setId_proveedor(0L);
        proveedorSeleccionar.setDescripcion("SELECCIONAR");

    }

    public void CargarProducto() {
        System.out.println("Iva: " + CommonMethods.convertDoubleToString(prodP.getIva()));
        Date dateIngreso = CommonMethods.obtenerFechaJDC(prodP.getFechaCarga());
        Date dateVencimiento = CommonMethods.obtenerFechaJDC(prodP.getFechaVencimiento());

        codigoTxt.setText(prodP.getCodigo());
        descripcionTxt.setText(prodP.getDescripcion());

        precioCostoTxt.setText(String.valueOf(prodP.getPrecioCosto()));
        utilidadTxt.setText(CommonMethods.convertDoubleToString(prodP.getUtilidad()));
        //precioVenta.setText(String.valueOf(prodP.getPrecioVenta()));

        fechaCargaJDchooser.setDate(dateIngreso);
        fechaVencimientoJDchooser.setDate(dateVencimiento);

        stockActualTxt.setText(String.valueOf(prodP.getStockActual()));
        stockMinimoTxt.setText(String.valueOf(prodP.getStockMinimo()));
        stockMaximoTxt.setText(String.valueOf(prodP.getStockMaximo()));

        enOfertaRb.setSelected((prodP.getEnOferta() != 0));
        boolean radio = prodP.getAlertaVencimiento() != 0;
        alertaVencimientoRb.setSelected(radio);
        alertaVencimientoTxt.setText("" + prodP.getAlertaVencimiento());
        alertaVencimientoTxt.setEnabled(radio);
        buscarUnidad();
        buscarTipoPrecio();
        Blob imageBlob = prodP.getImagen();
        if (imageBlob != null) {
            jpi = new JPanelImage(imagenJP, imageBlob);
            imagenJP.removeAll();
            imagenJP.add(jpi).repaint();
        }
    }

    private void buscarUnidad() {
        DefaultComboBoxModel model = (DefaultComboBoxModel) unidadCbx.getModel();
        if (prodP.getUnidad() != null) {
            for (int i = 0; i < model.getSize(); i++) {
                String uni = model.getElementAt(i).toString();
                if (prodP.getUnidad().equalsIgnoreCase(uni)) {
                    unidadCbx.setSelectedIndex(i);
                    break;
                }
            }
        }

        DefaultComboBoxModel<Rubro> modelRubro = (DefaultComboBoxModel<Rubro>) id_rubroCbx.getModel();
        for (int i = 0; i < modelRubro.getSize(); i++) {
            Rubro r = modelRubro.getElementAt(i);

            if (Objects.equals(prodP.getId_rubro().getId_rubro(), r.getId_rubro())) {
                id_rubroCbx.setSelectedIndex(i);
                break;
            }
        }

        DefaultComboBoxModel<Proveedor> modelProveedor = (DefaultComboBoxModel<Proveedor>) id_proveedorCbx.getModel();
        for (int i = 0; i < modelProveedor.getSize(); i++) {
            Proveedor r = modelProveedor.getElementAt(i);

            if (Objects.equals(prodP.getId_proveedor().getId_proveedor(), r.getId_proveedor())) {
                id_proveedorCbx.setSelectedIndex(i);
                break;
            }
        }

    }

    private void buscarTipoPrecio() {
        DefaultComboBoxModel model = (DefaultComboBoxModel) tipoPrecioCbx.getModel();
        if (prodP.getTipoPrecio() != null) {
            for (int i = 0; i < model.getSize(); i++) {
                String uni = model.getElementAt(i).toString();
                if (prodP.getTipoPrecio().equalsIgnoreCase(uni)) {
                    tipoPrecioCbx.setSelectedIndex(i);
                    break;
                }
            }
        }

        DefaultComboBoxModel model1 = (DefaultComboBoxModel) ivaCbx.getModel();

        for (int i = 0; i < model1.getSize(); i++) {
            String uni = model1.getElementAt(i).toString().replace("%", "");
            double buscarIva = Double.parseDouble(uni);
            if (prodP.getIva() == buscarIva) {
                ivaCbx.setSelectedIndex(i);
                break;
            }
        }
    }

    private void formateo() {
        ((AbstractDocument) precioCostoTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        ((AbstractDocument) utilidadTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        ((AbstractDocument) stockActualTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
        ((AbstractDocument) stockMaximoTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
        ((AbstractDocument) stockMinimoTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
        ((AbstractDocument) codigoTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
        JTextFieldDateEditor editor = (JTextFieldDateEditor) fechaVencimientoJDchooser.getDateEditor();
        editor.setEditable(false);
    }

    public void botonesBloqueados() {
        generalBtn.setEnabled(false);
        precioBtn.setEnabled(false);
        stockBtn.setEnabled(false);
        vencimientoBtn.setEnabled(false);
    }

    public void botonesDesbloqueado() {
        guardarBtn.setEnabled(false);
        generalBtn.setEnabled(true);
        precioBtn.setEnabled(true);
        stockBtn.setEnabled(true);
        vencimientoBtn.setEnabled(true);
    }

    private double calcular(String precio, String porcentaje) {
        double percent = Double.parseDouble(porcentaje.replace("%", ""));
        double price = Double.parseDouble(precio);
        double resultado = price + ((percent / 100) * price);
        return resultado;
    }

    private void actualizarCalculo(String precio, String porcentaje, String porcentajeGanancia) {
        double percent = Double.parseDouble(porcentaje.replace("%", ""));

        double price = Double.parseDouble(precio);
        double resultado = 0;
        if (utilidadTxt.getText().isEmpty()) {
            resultado = price + ((percent / 100) * price);
            String roundedValue = df.format(resultado);
            precioVenta.setText(roundedValue.replace(",", "."));
        } else {
            double percentGain = Double.parseDouble(porcentajeGanancia.replace("%", ""));
            double tmp = price + ((percent / 100) * price);
            resultado = tmp + ((percentGain / 100) * tmp);
            String roundedValue = df.format(resultado);
            precioVenta.setText(roundedValue.replace(",", "."));
        }
    }

    private boolean validar() {
        if (codigoTxt.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "<html>El campo " + "<b>" + jLabel1.getText() + "</b>" + " Está vacío</html>", "Alerta", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (descripcionTxt.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "<html>El campo " + "<b>" + jLabel2.getText() + "</b>" + " Está vacío</html>", "Alerta", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    public void cargarProveedor() {
        try {
            ProveedorProvider provP = new ProveedorProvider();
            proveedors = provP.ListaProveedor();
            comboModelProveedor = new DefaultComboBoxModel<>(proveedors.toArray(Proveedor[]::new));
            comboModelProveedor.insertElementAt(proveedorSeleccionar, 0);
            id_proveedorCbx.setModel(comboModelProveedor);
            id_proveedorCbx.setSelectedIndex(0);
        } catch (Exception e) {
        }
    }

    public void cargarRubro() {
        try {
            RubroProvider rubP = new RubroProvider();
            rubros = rubP.ListaRubro();
            comboModelRubro = new DefaultComboBoxModel<>(rubros.toArray(Rubro[]::new));
            comboModelRubro.insertElementAt(rubroSeleccionar, 0);
            id_rubroCbx.setModel(comboModelRubro);
            id_rubroCbx.setSelectedIndex(0);
        } catch (Exception e) {
        }
    }

    private void modificarProductoUnidad() {

        String fechaC;
        fechaC = CommonMethods.obtenerTexto(fechaCargaJDchooser);
        Proveedor tempProveedor = id_proveedorCbx.getItemAt(id_proveedorCbx.getSelectedIndex());
        Rubro tempRubro = id_rubroCbx.getItemAt(id_rubroCbx.getSelectedIndex());

        ProductoProvider pp = new ProductoProvider();
        prodP.setUnidad(unidadCbx.getItemAt(unidadCbx.getSelectedIndex()));

        prodP.setEnOferta((enOfertaRb.isSelected() ? 1 : 0));
        prodP.setId_rubro(tempRubro);
        prodP.setId_proveedor(tempProveedor);
        //Costo?
        prodP.setFechaCarga(fechaC);
        boolean modificar = pp.actualizarProductoUnidad(prodP);
        if (modificar) {
            JOptionPane.showMessageDialog(null, "Los datos se modificaron exitosamente", "General", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
        } else {
            JOptionPane.showMessageDialog(null, "No se pudo modificar", "General - ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificarProductoTipoPrecio() {
        String fecha = CommonMethods.obtenerTexto(fechaActualizacionJDchooser);
        ProductoProvider pp = new ProductoProvider();
        prodP.setTipoPrecio(tipoPrecioCbx.getItemAt(tipoPrecioCbx.getSelectedIndex()));
        prodP.setPrecioCosto(Double.parseDouble(precioCostoTxt.getText().trim()));
        double tempIva = Double.parseDouble(ivaCbx.getItemAt(ivaCbx.getSelectedIndex()).replace("%", ""));
        prodP.setIva(tempIva);
        double utilidad = utilidadTxt.getText().trim().isEmpty() ? 0 : Double.parseDouble(utilidadTxt.getText().trim());
        prodP.setUtilidad(utilidad);
        //prodP.setPrecioVenta(Double.parseDouble(precioVenta.getText().trim()));
        if (tipoPrecioCbx.getSelectedIndex() == 0) {
            prodP.setPrecioMenor(Double.parseDouble(precioVenta.getText().trim()));
        } else {
            prodP.setPrecioMayor(Double.parseDouble(precioVenta.getText().trim()));
        }
        prodP.setFechaVencimiento(fecha);
        boolean modificar = pp.actualizarProductoTipoPrecio(prodP);
        if (modificar) {
            JOptionPane.showMessageDialog(null, "Los datos se modificaron exitosamente", "Precios", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
        } else {
            JOptionPane.showMessageDialog(null, "No se pudo modificar", "Precios - ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificarProductoStock() {
        ProductoProvider pp = new ProductoProvider();
        prodP.setStockActual(Integer.parseInt(stockActualTxt.getText().trim()));
        prodP.setStockMinimo(Integer.parseInt(stockMinimoTxt.getText().trim()));
        prodP.setStockMaximo(Integer.parseInt(stockMaximoTxt.getText().trim()));
        boolean modificar;

        if (prodP.getStockMaximo() < prodP.getStockMinimo() || prodP.getStockMaximo() == prodP.getStockMinimo()) {
            JOptionPane.showMessageDialog(null, "<html>El " + "<b>" + jLabel14.getText() + "</b>"
                    + " no puede ser menor/igual que el " + "<b>" + jLabel13.getText() + "</b>" + "</html>",
                    "Alerta", JOptionPane.WARNING_MESSAGE);

        } else {
            modificar = pp.actualizarProductoStock(prodP);
            if (modificar) {
                JOptionPane.showMessageDialog(null, "Los datos se modificaron exitosamente", "Stock", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo modificar", "Stock - ERROR", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void modificarProductoVencimiento() {
        ProductoProvider pp = new ProductoProvider();
        String fecha = CommonMethods.obtenerTexto(fechaVencimientoJDchooser);
        prodP.setFechaVencimiento(fecha);
        //prodP.setAlertaVencimiento((alertaVencimientoRb.isSelected() ? 1 : 0));
        prodP.setAlertaVencimiento((alertaVencimientoRb.isSelected() ? Integer.parseInt(alertaVencimientoTxt.getText().trim()) : 0));
        boolean modificar;
        modificar = pp.actualizarProductoVencimiento(prodP);
        if (modificar) {
            JOptionPane.showMessageDialog(null, "Los datos se modificaron exitosamente", "Vencimiento", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
        } else {
            JOptionPane.showMessageDialog(null, "No se pudo modificar", "Vencimiento - ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void cerrar() {
        try {
            this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    abrirListaProducto();
                }
            });
        } catch (Exception e) {
        }
    }

    public void abrirListaProducto() {
        lpf = new AdminProductoFrame();
        lpf.setVisible(true);
        //lpf.listaProd();
        this.dispose();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jInternalFrame1 = new javax.swing.JInternalFrame();
        jPanel1 = new javax.swing.JPanel();
        imagenControlJP = new javax.swing.JPanel();
        imagenJP = new javax.swing.JPanel();
        imagenBtn = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        codigoTxt = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        descripcionTxt = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        precioBtn = new javax.swing.JButton();
        stockBtn = new javax.swing.JButton();
        generalBtn = new javax.swing.JButton();
        vencimientoBtn = new javax.swing.JButton();
        guardarBtn = new javax.swing.JButton();
        panelProducto = new javax.swing.JPanel();
        unidadJP = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        unidadCbx = new javax.swing.JComboBox<>();
        enOfertaRb = new javax.swing.JRadioButton();
        jLabel16 = new javax.swing.JLabel();
        id_rubroCbx = new javax.swing.JComboBox<>();
        modificarUnidad = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        fechaCargaJDchooser = new com.toedter.calendar.JDateChooser();
        id_proveedorCbx = new javax.swing.JComboBox<>();
        jLabel19 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        costoTxt = new javax.swing.JTextField();
        tipoprecioJP = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        tipoPrecioCbx = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        precioCostoTxt = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        ivaCbx = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        utilidadTxt = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        precioVenta = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        modificarTipoPrecio = new javax.swing.JButton();
        fechaActualizacionJDchooser = new com.toedter.calendar.JDateChooser();
        stockJP = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        stockActualTxt = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        stockMinimoTxt = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        stockMaximoTxt = new javax.swing.JTextField();
        modifcarStock = new javax.swing.JButton();
        vencimientoJP = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        alertaVencimientoTxt = new javax.swing.JTextField();
        alertaVencimientoRb = new javax.swing.JRadioButton();
        jLabel10 = new javax.swing.JLabel();
        modificarVencieminto = new javax.swing.JButton();
        fechaVencimientoJDchooser = new com.toedter.calendar.JDateChooser();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jInternalFrame1.setTitle("Modificar Producto");
        jInternalFrame1.setVisible(true);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(0, 204, 255), null));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        imagenControlJP.setBackground(new java.awt.Color(255, 255, 255));

        imagenJP.setBackground(new java.awt.Color(255, 255, 255));
        imagenJP.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(0, 204, 255), null));

        javax.swing.GroupLayout imagenJPLayout = new javax.swing.GroupLayout(imagenJP);
        imagenJP.setLayout(imagenJPLayout);
        imagenJPLayout.setHorizontalGroup(
            imagenJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        imagenJPLayout.setVerticalGroup(
            imagenJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        imagenBtn.setText("Cargar Imagen");
        imagenBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                imagenBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout imagenControlJPLayout = new javax.swing.GroupLayout(imagenControlJP);
        imagenControlJP.setLayout(imagenControlJPLayout);
        imagenControlJPLayout.setHorizontalGroup(
            imagenControlJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, imagenControlJPLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(imagenBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(imagenJP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        imagenControlJPLayout.setVerticalGroup(
            imagenControlJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(imagenControlJPLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(imagenControlJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, imagenControlJPLayout.createSequentialGroup()
                        .addComponent(imagenJP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, imagenControlJPLayout.createSequentialGroup()
                        .addComponent(imagenBtn)
                        .addGap(49, 49, 49))))
        );

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel1.setText("Codigo de Barra*");

        codigoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        codigoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                codigoTxtKeyTyped(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel2.setText("Descripcion*");

        descripcionTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(descripcionTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(codigoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(imagenControlJP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(codigoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(descripcionTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(imagenControlJP, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jPanel2.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        precioBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        precioBtn.setText("Precios");
        precioBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                precioBtnActionPerformed(evt);
            }
        });

        stockBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        stockBtn.setText("Stock");
        stockBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                stockBtnActionPerformed(evt);
            }
        });

        generalBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        generalBtn.setText("General");
        generalBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                generalBtnActionPerformed(evt);
            }
        });

        vencimientoBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        vencimientoBtn.setText("Vencimiento");
        vencimientoBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                vencimientoBtnActionPerformed(evt);
            }
        });

        guardarBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        guardarBtn.setText("Modificar Datos");
        guardarBtn.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(0, 204, 255), new java.awt.Color(0, 204, 255)));
        guardarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                guardarBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addComponent(generalBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(precioBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(stockBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(vencimientoBtn)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(guardarBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                .addComponent(generalBtn)
                .addComponent(precioBtn)
                .addComponent(stockBtn)
                .addComponent(vencimientoBtn)
                .addComponent(guardarBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        panelProducto.setBackground(new java.awt.Color(255, 255, 255));
        panelProducto.setBorder(javax.swing.BorderFactory.createEtchedBorder(new java.awt.Color(0, 204, 255), null));

        unidadJP.setBackground(new java.awt.Color(255, 255, 255));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel3.setText("Seleccionar Unidad");

        unidadCbx.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        unidadCbx.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "UNIDAD", "KG" }));

        enOfertaRb.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        enOfertaRb.setText("En Oferta");

        jLabel16.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel16.setText("Rubro");

        id_rubroCbx.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        modificarUnidad.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        modificarUnidad.setText("Modificar");
        modificarUnidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                modificarUnidadActionPerformed(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jLabel18.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel18.setText("Costo Compra $");

        fechaCargaJDchooser.setDateFormatString("yyyy-MM-dd");
        fechaCargaJDchooser.setEnabled(false);

        id_proveedorCbx.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel19.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel19.setText("Fecha de Ingreso");

        jLabel17.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel17.setText("Seleccionar Proveedor");

        costoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        costoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                costoTxtKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(costoTxt)
                    .addComponent(fechaCargaJDchooser, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel17)
                    .addComponent(id_proveedorCbx, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18)
                    .addComponent(jLabel19))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(id_proveedorCbx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(costoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel19)
                .addGap(8, 8, 8)
                .addComponent(fechaCargaJDchooser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        javax.swing.GroupLayout unidadJPLayout = new javax.swing.GroupLayout(unidadJP);
        unidadJP.setLayout(unidadJPLayout);
        unidadJPLayout.setHorizontalGroup(
            unidadJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(unidadJPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(unidadJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(unidadJPLayout.createSequentialGroup()
                        .addComponent(modificarUnidad)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, unidadJPLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(unidadJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(enOfertaRb)
                    .addComponent(unidadCbx, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel16)
                    .addComponent(id_rubroCbx, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19))
        );
        unidadJPLayout.setVerticalGroup(
            unidadJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(unidadJPLayout.createSequentialGroup()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(unidadCbx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(enOfertaRb)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel16)
                .addGap(1, 1, 1)
                .addComponent(id_rubroCbx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(modificarUnidad)
                .addContainerGap())
        );

        tipoprecioJP.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel4.setText("Tipo de Precio");

        tipoPrecioCbx.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tipoPrecioCbx.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Minorista", "Mayorista" }));

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel5.setText("Precio Costo");

        precioCostoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        precioCostoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                precioCostoTxtKeyReleased(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel6.setText("IVA ");

        ivaCbx.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        ivaCbx.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "21%", "10.5%", "0%" }));
        ivaCbx.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ivaCbxActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel7.setText("Utilidad %");

        utilidadTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        utilidadTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                utilidadTxtKeyReleased(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel8.setText("Precio Venta");

        precioVenta.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        precioVenta.setEnabled(false);

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel9.setText("Fecha Actualizacion");

        modificarTipoPrecio.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        modificarTipoPrecio.setText("Modificar");
        modificarTipoPrecio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                modificarTipoPrecioActionPerformed(evt);
            }
        });

        fechaActualizacionJDchooser.setDateFormatString("yyyy-MM-dd");
        fechaActualizacionJDchooser.setEnabled(false);

        javax.swing.GroupLayout tipoprecioJPLayout = new javax.swing.GroupLayout(tipoprecioJP);
        tipoprecioJP.setLayout(tipoprecioJPLayout);
        tipoprecioJPLayout.setHorizontalGroup(
            tipoprecioJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tipoprecioJPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(tipoprecioJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(tipoprecioJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(precioVenta, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(utilidadTxt, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(ivaCbx, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(precioCostoTxt, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(tipoPrecioCbx, javax.swing.GroupLayout.Alignment.LEADING, 0, 140, Short.MAX_VALUE)
                        .addComponent(fechaActualizacionJDchooser, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(modificarTipoPrecio))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        tipoprecioJPLayout.setVerticalGroup(
            tipoprecioJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(tipoprecioJPLayout.createSequentialGroup()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(tipoPrecioCbx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(precioCostoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ivaCbx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(utilidadTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(precioVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fechaActualizacionJDchooser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(modificarTipoPrecio)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        stockJP.setBackground(new java.awt.Color(255, 255, 255));

        jLabel11.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel11.setText("Stock Actual");

        stockActualTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel13.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel13.setText("Stock Minimo");

        stockMinimoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel14.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel14.setText("Stock Maximo");

        stockMaximoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        modifcarStock.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        modifcarStock.setText("Modificar");
        modifcarStock.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                modifcarStockActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout stockJPLayout = new javax.swing.GroupLayout(stockJP);
        stockJP.setLayout(stockJPLayout);
        stockJPLayout.setHorizontalGroup(
            stockJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(stockJPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(stockJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(stockJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(stockMaximoTxt)
                        .addComponent(stockMinimoTxt, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(stockActualTxt, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                        .addComponent(jLabel13, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel14, javax.swing.GroupLayout.Alignment.LEADING))
                    .addComponent(modifcarStock))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        stockJPLayout.setVerticalGroup(
            stockJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(stockJPLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(stockActualTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(stockMinimoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(stockMaximoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(modifcarStock)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        vencimientoJP.setBackground(new java.awt.Color(255, 255, 255));

        jLabel12.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel12.setText("Fecha Vencimiento");

        jLabel15.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel15.setText("Alerta en dias");

        alertaVencimientoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        alertaVencimientoTxt.setEnabled(false);
        alertaVencimientoTxt.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                alertaVencimientoTxtPropertyChange(evt);
            }
        });

        alertaVencimientoRb.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        alertaVencimientoRb.setText("Alerta de Vencimiento");
        alertaVencimientoRb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                alertaVencimientoRbActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel10.setText("Dias Antes");

        modificarVencieminto.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        modificarVencieminto.setText("Modificar");
        modificarVencieminto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                modificarVenciemintoActionPerformed(evt);
            }
        });

        fechaVencimientoJDchooser.setDateFormatString("yyyy-MM-dd");
        fechaVencimientoJDchooser.addPropertyChangeListener(new java.beans.PropertyChangeListener() {
            public void propertyChange(java.beans.PropertyChangeEvent evt) {
                fechaVencimientoJDchooserPropertyChange(evt);
            }
        });

        javax.swing.GroupLayout vencimientoJPLayout = new javax.swing.GroupLayout(vencimientoJP);
        vencimientoJP.setLayout(vencimientoJPLayout);
        vencimientoJPLayout.setHorizontalGroup(
            vencimientoJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(vencimientoJPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(vencimientoJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(vencimientoJPLayout.createSequentialGroup()
                        .addGroup(vencimientoJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(vencimientoJPLayout.createSequentialGroup()
                                .addGroup(vencimientoJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(alertaVencimientoTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel15, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(vencimientoJPLayout.createSequentialGroup()
                                .addGroup(vencimientoJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(alertaVencimientoRb)
                                    .addComponent(jLabel12)
                                    .addComponent(fechaVencimientoJDchooser, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 56, Short.MAX_VALUE)))
                        .addGap(10, 10, 10))
                    .addGroup(vencimientoJPLayout.createSequentialGroup()
                        .addComponent(modificarVencieminto)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        vencimientoJPLayout.setVerticalGroup(
            vencimientoJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(vencimientoJPLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fechaVencimientoJDchooser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(alertaVencimientoRb)
                .addGap(12, 12, 12)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(vencimientoJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(alertaVencimientoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addGap(18, 18, 18)
                .addComponent(modificarVencieminto)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelProductoLayout = new javax.swing.GroupLayout(panelProducto);
        panelProducto.setLayout(panelProductoLayout);
        panelProductoLayout.setHorizontalGroup(
            panelProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProductoLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(unidadJP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tipoprecioJP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(stockJP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(vencimientoJP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelProductoLayout.setVerticalGroup(
            panelProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelProductoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelProductoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(vencimientoJP, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(stockJP, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(tipoprecioJP, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(unidadJP, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout jInternalFrame1Layout = new javax.swing.GroupLayout(jInternalFrame1.getContentPane());
        jInternalFrame1.getContentPane().setLayout(jInternalFrame1Layout);
        jInternalFrame1Layout.setHorizontalGroup(
            jInternalFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jInternalFrame1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jInternalFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelProducto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jInternalFrame1Layout.setVerticalGroup(
            jInternalFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jInternalFrame1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jInternalFrame1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jInternalFrame1)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void generalBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_generalBtnActionPerformed
        unidadJP.setVisible(true);
        stockJP.setVisible(false);
        tipoprecioJP.setVisible(false);
        vencimientoJP.setVisible(false);
        //fechaCargaJDchooser.setDate(new java.util.Date());
    }//GEN-LAST:event_generalBtnActionPerformed

    private void precioBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_precioBtnActionPerformed
        tipoprecioJP.setVisible(true);
        unidadJP.setVisible(false);
        stockJP.setVisible(false);
        vencimientoJP.setVisible(false);
        fechaActualizacionJDchooser.setDate(new java.util.Date());
    }//GEN-LAST:event_precioBtnActionPerformed

    private void stockBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_stockBtnActionPerformed
        stockJP.setVisible(true);
        tipoprecioJP.setVisible(false);
        unidadJP.setVisible(false);
        vencimientoJP.setVisible(false);
    }//GEN-LAST:event_stockBtnActionPerformed

    private void vencimientoBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_vencimientoBtnActionPerformed
        vencimientoJP.setVisible(true);
        stockJP.setVisible(false);
        tipoprecioJP.setVisible(false);
        unidadJP.setVisible(false);
    }//GEN-LAST:event_vencimientoBtnActionPerformed

    private void guardarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_guardarBtnActionPerformed
        boolean guardar;
        ProductoProvider pp = new ProductoProvider();
        if (validar()) {

            if (prodP.getCodigo().equalsIgnoreCase(codigoTxt.getText().trim())) {
                prodP.setDescripcion(descripcionTxt.getText().trim());
                prodP.setImagen(fileImg == null ? prodP.getImagen() : CommonMethods.imagenByte(fileImg));
                guardar = pp.actualizarProducto(prodP);
                if (guardar) {
                    codigoTxt.setEditable(false);
                    descripcionTxt.setEditable(false);
                    imagenBtn.setEnabled(false);
                    botonesDesbloqueado();
                }//VALIDAD SI EXISTE O NO
            } else if (pp.buscarProveedorExistente(prodP) > 0) {
                JOptionPane.showMessageDialog(null, "Ya existe Producto con ese Codigo");
            } else {
                prodP.setCodigo(codigoTxt.getText().trim());
                prodP.setDescripcion(descripcionTxt.getText().trim());
                prodP.setImagen(fileImg == null ? null : CommonMethods.imagenByte(fileImg));
                guardar = pp.actualizarProducto(prodP);
                if (guardar) {
                    codigoTxt.setEditable(false);
                    descripcionTxt.setEditable(false);
                    imagenBtn.setEnabled(false);
                    botonesDesbloqueado();
                }
            }
        }
    }//GEN-LAST:event_guardarBtnActionPerformed

    private void modificarUnidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modificarUnidadActionPerformed
        // TODO add your handling code here:
        modificarProductoUnidad();

    }//GEN-LAST:event_modificarUnidadActionPerformed

    private void modificarTipoPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modificarTipoPrecioActionPerformed
        // TODO add your handling code here:
        modificarProductoTipoPrecio();
    }//GEN-LAST:event_modificarTipoPrecioActionPerformed

    private void precioCostoTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_precioCostoTxtKeyReleased
        // TODO add your handling code here:
        if (precioCostoTxt.getText().isEmpty()) {
            double total = calcular("0", ivaCbx.getSelectedItem().toString());
            String roundedValue = df.format(total);
            precioVenta.setText(roundedValue.replace(",", "."));
        } else {
            double total = calcular(precioCostoTxt.getText().trim(), ivaCbx.getSelectedItem().toString());
            String roundedValue = df.format(total);
            precioVenta.setText(roundedValue.replace(",", "."));
        }
    }//GEN-LAST:event_precioCostoTxtKeyReleased

    private void utilidadTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_utilidadTxtKeyReleased
        // TODO add your handling code here:
        if (!utilidadTxt.getText().isEmpty()) {
            double total = calcular(precioVenta.getText().trim(), utilidadTxt.getText().trim());
            String roundedValue = df.format(total);
            precioVenta.setText(roundedValue.replace(",", "."));
        } else {
            double total = calcular(precioCostoTxt.getText().trim(), ivaCbx.getSelectedItem().toString());
            String roundedValue = df.format(total);
            precioVenta.setText(roundedValue.replace(",", "."));
        }

    }//GEN-LAST:event_utilidadTxtKeyReleased

    private void ivaCbxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ivaCbxActionPerformed
        // TODO add your handling code here:
        actualizarCalculo(precioCostoTxt.getText().trim(), ivaCbx.getSelectedItem().toString(), utilidadTxt.getText().trim());
    }//GEN-LAST:event_ivaCbxActionPerformed

    private void modifcarStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modifcarStockActionPerformed
        // TODO add your handling code here:
        modificarProductoStock();
    }//GEN-LAST:event_modifcarStockActionPerformed

    private void modificarVenciemintoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_modificarVenciemintoActionPerformed
        // TODO add your handling code here:
        modificarProductoVencimiento();
    }//GEN-LAST:event_modificarVenciemintoActionPerformed

    private void fechaVencimientoJDchooserPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_fechaVencimientoJDchooserPropertyChange
        // TODO add your handling code here:
        /*Date jdate = fechaVencimientoJDchooser.getDate();

        if (jdate != null) {
            if (!jdate.toString().isEmpty()) {
                Calendar hoy = Calendar.getInstance();
                hoy.setTime(new Date());
                // Calculo la diferencia en días
                long diferenciaEnMilisegundos = jdate.getTime() - hoy.getTimeInMillis();
                long diasHastaVencimiento = diferenciaEnMilisegundos / (24 * 60 * 60 * 1000);
                if (diasHastaVencimiento < 0) {
                    alertaVencimientoTxt.setText("Vencido");
                } else {
                    alertaVencimientoTxt.setText(String.valueOf(diasHastaVencimiento));
                }

            } else {
                alertaVencimientoTxt.setText(null);
            }
        }*/
    }//GEN-LAST:event_fechaVencimientoJDchooserPropertyChange

    private void alertaVencimientoTxtPropertyChange(java.beans.PropertyChangeEvent evt) {//GEN-FIRST:event_alertaVencimientoTxtPropertyChange
        // TODO add your handling code here
    }//GEN-LAST:event_alertaVencimientoTxtPropertyChange

    private void imagenBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_imagenBtnActionPerformed
        // TODO add your handling code here:
        JFileChooser openImage = new JFileChooser();
        FileNameExtensionFilter filtrado = new FileNameExtensionFilter("JPG, PNG", "jpg", "png");
        openImage.setFileFilter(filtrado);
        int respuesta = openImage.showOpenDialog(this);

        if (respuesta == JFileChooser.APPROVE_OPTION) {
            fileImg = openImage.getSelectedFile();
            jpi = new JPanelImage(imagenJP, fileImg);
            imagenJP.removeAll();
            imagenJP.add(jpi).repaint();
        }
    }//GEN-LAST:event_imagenBtnActionPerformed

    private void costoTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_costoTxtKeyReleased
        precioCostoTxt.setText(costoTxt.getText());
    }//GEN-LAST:event_costoTxtKeyReleased

    private void codigoTxtKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_codigoTxtKeyTyped
        // TODO add your handling code here:
        if (codigoTxt.getText().length() == 12) {
            evt.consume(); // Elimina los caracteres que se introduzcan cuando se alcanza el límite
        }
    }//GEN-LAST:event_codigoTxtKeyTyped

    private void alertaVencimientoRbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_alertaVencimientoRbActionPerformed
        // TODO add your handling code here:
        boolean alerta = alertaVencimientoRb.isSelected();
        if (alerta) {
            alertaVencimientoTxt.setEnabled(alerta);
        } else {
            alertaVencimientoTxt.setEnabled(alerta);
        }
    }//GEN-LAST:event_alertaVencimientoRbActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ModificarProductoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ModificarProductoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ModificarProductoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ModificarProductoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ModificarProductoFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton alertaVencimientoRb;
    private javax.swing.JTextField alertaVencimientoTxt;
    private javax.swing.JTextField codigoTxt;
    private javax.swing.JTextField costoTxt;
    private javax.swing.JTextField descripcionTxt;
    private javax.swing.JRadioButton enOfertaRb;
    private com.toedter.calendar.JDateChooser fechaActualizacionJDchooser;
    private com.toedter.calendar.JDateChooser fechaCargaJDchooser;
    private com.toedter.calendar.JDateChooser fechaVencimientoJDchooser;
    private javax.swing.JButton generalBtn;
    private javax.swing.JButton guardarBtn;
    private javax.swing.JComboBox<Proveedor> id_proveedorCbx;
    private javax.swing.JComboBox<Rubro> id_rubroCbx;
    private javax.swing.JButton imagenBtn;
    private javax.swing.JPanel imagenControlJP;
    private javax.swing.JPanel imagenJP;
    private javax.swing.JComboBox<String> ivaCbx;
    private javax.swing.JInternalFrame jInternalFrame1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JButton modifcarStock;
    private javax.swing.JButton modificarTipoPrecio;
    private javax.swing.JButton modificarUnidad;
    private javax.swing.JButton modificarVencieminto;
    private javax.swing.JPanel panelProducto;
    private javax.swing.JButton precioBtn;
    private javax.swing.JTextField precioCostoTxt;
    private javax.swing.JTextField precioVenta;
    private javax.swing.JTextField stockActualTxt;
    private javax.swing.JButton stockBtn;
    private javax.swing.JPanel stockJP;
    private javax.swing.JTextField stockMaximoTxt;
    private javax.swing.JTextField stockMinimoTxt;
    private javax.swing.JComboBox<String> tipoPrecioCbx;
    private javax.swing.JPanel tipoprecioJP;
    private javax.swing.JComboBox<String> unidadCbx;
    private javax.swing.JPanel unidadJP;
    private javax.swing.JTextField utilidadTxt;
    private javax.swing.JButton vencimientoBtn;
    private javax.swing.JPanel vencimientoJP;
    // End of variables declaration//GEN-END:variables
}
