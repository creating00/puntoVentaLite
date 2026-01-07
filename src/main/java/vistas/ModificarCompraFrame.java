/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vistas;

import com.toedter.calendar.JTextFieldDateEditor;
import config.IconosPersonalizados;
import config.ValidacionDecimal;
import config.ValidacionEnteros;
import java.awt.HeadlessException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import model.Caja;
import model.Compra;
import model.Empleado;
import model.Producto;
import model.Proveedor;
import provider.CajaProvider;
import provider.CompraProvider;
import provider.ProveedorProvider;

/**
 *
 * @author jonat
 */
public class ModificarCompraFrame extends javax.swing.JFrame {

    private Proveedor proveedorSeleccionar;
    private DefaultComboBoxModel<Proveedor> comboModelProveedor;
    private DefaultComboBoxModel<Caja> comboModelCaja;
    private ArrayList<Proveedor> proveedorsList;
    private Producto productoSeleccionar;
    private DefaultComboBoxModel<Producto> comboModelProducto;
    private ArrayList<Producto> productoList;
    private Empleado idEmpleado;
    private Proveedor idproveedor;
    private Compra idCompra;

    /**
     * Creates new form AgregarCompraFrame
     */
    public ModificarCompraFrame() {
        initComponents();
        inicializar();

    }

    private void inicializar() {
        seleccionarItem();
        cargarProveedorCmb();
        cargarProductoCmb();
        cargarCajaCbm();
        cerrar();
        validacionNumerica();
        fechaCompra.getCalendarButton().setEnabled(false);
        fechaCompra.getCalendarButton().setDisabledSelectedIcon(null);

        JTextFieldDateEditor editor = (JTextFieldDateEditor) fechaCompra.getDateEditor();
        editor.setEditable(false);
        nroCompraTxt.requestFocus();
    }

    private void validacionNumerica() {
        //((AbstractDocument) dniTxt.getDocument()).setDocumentFilter(new DecimalFiltro());
        ((AbstractDocument) cantidadTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
        ((AbstractDocument) importeEfectivoTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        ((AbstractDocument) debitoTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        ((AbstractDocument) creditoTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
    }

    public void cerrar() {
        try {
            this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    abrirAdminCompra();
                }
            });
        } catch (Exception e) {
        }
    }

    public void abrirAdminCompra() {
        AdminCompraFrame adminCompraFrame = new AdminCompraFrame();
        adminCompraFrame.setVisible(true);
        this.dispose();
    }

    private void buscarEnComboBoxProveedor() {
        Proveedor objeto;
        for (int i = 0; i < proveedorCmb.getModel().getSize(); i++) {
            objeto = proveedorCmb.getItemAt(i);
            if (Objects.equals(objeto.getId_proveedor(), idCompra.getId_proveedor().getId_proveedor())) {
                proveedorCmb.setSelectedIndex(i);
                break;
            }
        }
    }

    private void buscarEnComboBoxProducto() {
        Producto objeto;
        for (int i = 0; i < productoCmb.getModel().getSize(); i++) {
            objeto = productoCmb.getItemAt(i);
            if (Objects.equals(objeto.getId_producto(), idCompra.getId_producto().getId_producto())) {
                productoCmb.setSelectedIndex(i);
                break;
            }
        }
    }
    
    private void buscarEnComboBoxCaja() {
        Caja objeto;
        for (int i = 0; i < cajaCbm.getModel().getSize(); i++) {
            objeto = cajaCbm.getItemAt(i);
            if (Objects.equals(objeto.getId_caja(), idCompra.getId_caja_abieta().getId_caja())) {
                cajaCbm.setSelectedIndex(i);
                break;
            }
        }
    }

    public void cargarCompra() {
        Date dateIngreso = null;
        try {
            if (idCompra.getFecha() == null) {
                dateIngreso = new Date();
            } else {

                dateIngreso = new SimpleDateFormat("yyyy-MM-dd").parse(idCompra.getFecha());
            }

        } catch (ParseException ex) {
            Logger.getLogger(ModificarClienteFrame.class.getName()).log(Level.SEVERE, null, ex);
        }

        fechaCompra.setDate(dateIngreso);
        buscarEnComboBoxProveedor();
        buscarEnComboBoxProducto();
        buscarEnComboBoxCaja();
        nroCompraTxt.setText(idCompra.getNroCompra());
        cantidadTxt.setText("" + idCompra.getCantidad());

        unidadCmb.setSelectedItem(idCompra.getUnidad());
        importeEfectivoTxt.setText("" + idCompra.getImporte());
        debitoTxt.setText("" + idCompra.getDebito());
        creditoTxt.setText("" + idCompra.getCredito());
        totalTxt.setText("" + idCompra.getTotal());
        tipoCompraCmb.setSelectedItem(idCompra.getTipoCompra());
        detalleTxt.setText(idCompra.getDetalle());
    }

    public void cargarCajaCbm() {
        try {
            ArrayList<Caja> cajas = new CajaProvider().ListaCajaAbierta();
            //comboModelCaja.removeAllElements();
            comboModelCaja = new DefaultComboBoxModel<>(cajas.toArray(Caja[]::new));
            //cajaCbm.insertElementAt(rubroSeleccionar, 0);
            cajaCbm.setModel(comboModelCaja);
            //id_rubroCbx.setSelectedIndex(0);
        } catch (Exception e) {
        }
    }

    private void seleccionarItem() {
        proveedorSeleccionar = new Proveedor();
        proveedorSeleccionar.setId_proveedor(0L);
        proveedorSeleccionar.setDescripcion("SELECCIONAR");

        productoSeleccionar = new Producto();
        productoSeleccionar.setId_producto(0L);
        productoSeleccionar.setDescripcion("SELECCIONAR");

    }

    public void cargarProveedorCmb() {
        try {
            ProveedorProvider provP = new ProveedorProvider();
            proveedorsList = provP.ListaProveedor();
            comboModelProveedor = new DefaultComboBoxModel<>(proveedorsList.toArray(Proveedor[]::new));
            comboModelProveedor.insertElementAt(proveedorSeleccionar, 0);
            proveedorCmb.setModel(comboModelProveedor);
            proveedorCmb.setSelectedIndex(0);
        } catch (Exception e) {
        }
    }

    public void cargarProductoCmb() {
        try {
            CompraProvider compraPv = new CompraProvider();
            productoList = compraPv.ListaProducto(idproveedor);
            comboModelProducto = new DefaultComboBoxModel<>(productoList.toArray(Producto[]::new));
            comboModelProducto.insertElementAt(productoSeleccionar, 0);
            productoCmb.setModel(comboModelProducto);
            productoCmb.setSelectedIndex(0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void calcularTotal() {
        Double t = 0D, ie = 0D, deb = 0D, cred = 0D;
        ie = Double.valueOf(importeEfectivoTxt.getText());
        deb = Double.valueOf(debitoTxt.getText());
        cred = Double.valueOf(creditoTxt.getText());
        t = ie + deb + cred;
        String total = String.valueOf(t);
        totalTxt.setText(total);
    }

    public void limpiar() {
        //proveedorCmb.setSelectedIndex(0);
        //productoCmb.setSelectedIndex(0);
        cargarProveedorCmb();
        cargarProductoCmb();
        cargarCajaCbm();
        unidadCmb.setSelectedIndex(0);
        tipoCompraCmb.setSelectedIndex(0);
        nroCompraTxt.setText("");
        cantidadTxt.setText("");
        importeEfectivoTxt.setText("0");
        debitoTxt.setText("0");
        creditoTxt.setText("0");
        totalTxt.setText("0");
        detalleTxt.setText("");
    }

    public void setIdEmpleado(Empleado idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public void setIdCompra(Compra idCompra) {
        this.idCompra = idCompra;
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
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        debitoTxt = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        creditoTxt = new javax.swing.JTextField();
        importeEfectivoTxt = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        cantidadTxt = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        unidadCmb = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        totalTxt = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        tipoCompraCmb = new javax.swing.JComboBox<>();
        productoCmb = new javax.swing.JComboBox<>();
        proveedorCmb = new javax.swing.JComboBox<>();
        fechaCompra = new com.toedter.calendar.JDateChooser();
        jLabel12 = new javax.swing.JLabel();
        detalleTxt = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        nroCompraTxt = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        cajaCbm = new javax.swing.JComboBox<>();
        cancelarBtn = new javax.swing.JButton();
        guardarBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Modificar Compra");
        jLabel1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel2.setText("Lista Proveedor");

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel3.setText("Lista Productos");

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel4.setText("Fecha Compra");

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel5.setText("Importe Efectivo");

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel6.setText("Importe Debito");

        debitoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        debitoTxt.setText("0");
        debitoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                debitoTxtKeyReleased(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel7.setText("Importe Credito");

        creditoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        creditoTxt.setText("0");
        creditoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                creditoTxtKeyReleased(evt);
            }
        });

        importeEfectivoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        importeEfectivoTxt.setText("0");
        importeEfectivoTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                importeEfectivoTxtActionPerformed(evt);
            }
        });
        importeEfectivoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                importeEfectivoTxtKeyReleased(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel8.setText("Cantidad");

        cantidadTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        cantidadTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cantidadTxtActionPerformed(evt);
            }
        });

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel9.setText("Unidad");

        unidadCmb.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        unidadCmb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "UNIDAD", "KG" }));

        jLabel10.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel10.setText("Total Compra");

        totalTxt.setEditable(false);
        totalTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        totalTxt.setForeground(new java.awt.Color(0, 204, 0));
        totalTxt.setText("0");

        jLabel11.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel11.setText("Tipo Compra");

        tipoCompraCmb.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        tipoCompraCmb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "X MAYOR", "X MENOR" }));

        productoCmb.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        proveedorCmb.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        proveedorCmb.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                proveedorCmbItemStateChanged(evt);
            }
        });

        fechaCompra.setBackground(new java.awt.Color(255, 255, 255));
        fechaCompra.setDateFormatString("yyyy-MM-dd");

        jLabel12.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel12.setText("Detalle");

        jLabel13.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel13.setText("Nro. Compra");

        nroCompraTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        nroCompraTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                nroCompraTxtActionPerformed(evt);
            }
        });

        jLabel14.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel14.setText("Caja Abierta");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 122, Short.MAX_VALUE)
                                .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(37, 37, 37)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nroCompraTxt)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                .addComponent(tipoCompraCmb, 0, 156, Short.MAX_VALUE)
                                                .addComponent(totalTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(creditoTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(debitoTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(importeEfectivoTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(unidadCmb, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(cantidadTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(fechaCompra, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(detalleTxt))
                                            .addComponent(productoCmb, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(cajaCbm, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(0, 0, Short.MAX_VALUE))))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(proveedorCmb, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(70, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(fechaCompra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(nroCompraTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(proveedorCmb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(productoCmb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(cantidadTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(unidadCmb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(importeEfectivoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(debitoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(creditoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(totalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(tipoCompraCmb, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(detalleTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cajaCbm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        cancelarBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        cancelarBtn.setText("Cancelar");
        cancelarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelarBtnActionPerformed(evt);
            }
        });

        guardarBtn.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        guardarBtn.setText("Modificar");
        guardarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                guardarBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(97, 97, 97)
                .addComponent(guardarBtn)
                .addGap(62, 62, 62)
                .addComponent(cancelarBtn)
                .addGap(0, 79, Short.MAX_VALUE))
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cancelarBtn)
                    .addComponent(guardarBtn))
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void importeEfectivoTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_importeEfectivoTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_importeEfectivoTxtActionPerformed

    private void cantidadTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cantidadTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cantidadTxtActionPerformed

    private void guardarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_guardarBtnActionPerformed
        try {
            Compra compra = new Compra();
            CompraProvider compv = new CompraProvider();
            Producto idpro = productoCmb.getItemAt(productoCmb.getSelectedIndex());
            Proveedor idprove = proveedorCmb.getItemAt(proveedorCmb.getSelectedIndex());
            Empleado emp = new Empleado();
            emp.setId_empleado(idCompra.getId_empleado().getId_empleado());
            //emp.setId_empleado(idEmpleado.getId_empleado());
            String fechaCom = ((JTextField) fechaCompra.getDateEditor().getUiComponent()).getText();
            compra.setId_compra(idCompra.getId_compra());
            compra.setId_producto(idpro);
            compra.setId_proveedor(idprove);
            compra.setFecha(fechaCom);
            compra.setImporte(Double.valueOf(importeEfectivoTxt.getText()));
            compra.setTipoCompra(String.valueOf(tipoCompraCmb.getSelectedItem()));
            compra.setDebito(Double.valueOf(debitoTxt.getText()));
            compra.setCredito(Double.valueOf(creditoTxt.getText()));
            compra.setCantidad(Integer.parseInt(cantidadTxt.getText()));
            compra.setUnidad(String.valueOf(unidadCmb.getSelectedItem()));
            compra.setTotal(Double.valueOf(totalTxt.getText()));
            compra.setId_empleado(emp);
            compra.setDetalle(detalleTxt.getText());
            compra.setNroCompra(nroCompraTxt.getText());
            compra.setId_caja_abieta(cajaCbm.getItemAt(cajaCbm.getSelectedIndex()));
            boolean guardar = compv.actualizarCompra(compra);
            if (guardar) {
                JOptionPane.showMessageDialog(null, "Se modificó la Compra Correctamente", "Modificar Compra", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
                limpiar();
                abrirAdminCompra();
                this.dispose();
            }

        } catch (HeadlessException | NumberFormatException e) {
            e.printStackTrace();
        }
    }//GEN-LAST:event_guardarBtnActionPerformed

    private void importeEfectivoTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_importeEfectivoTxtKeyReleased
        calcularTotal();
    }//GEN-LAST:event_importeEfectivoTxtKeyReleased

    private void debitoTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_debitoTxtKeyReleased
        calcularTotal();
    }//GEN-LAST:event_debitoTxtKeyReleased

    private void creditoTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_creditoTxtKeyReleased
        calcularTotal();
    }//GEN-LAST:event_creditoTxtKeyReleased

    private void proveedorCmbItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_proveedorCmbItemStateChanged
        idproveedor = ((Proveedor) proveedorCmb.getItemAt(proveedorCmb.getSelectedIndex()));
        cargarProductoCmb();
    }//GEN-LAST:event_proveedorCmbItemStateChanged

    private void nroCompraTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nroCompraTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_nroCompraTxtActionPerformed

    private void cancelarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarBtnActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_cancelarBtnActionPerformed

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
            java.util.logging.Logger.getLogger(ModificarCompraFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ModificarCompraFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ModificarCompraFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ModificarCompraFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ModificarCompraFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<Caja> cajaCbm;
    private javax.swing.JButton cancelarBtn;
    private javax.swing.JTextField cantidadTxt;
    private javax.swing.JTextField creditoTxt;
    private javax.swing.JTextField debitoTxt;
    private javax.swing.JTextField detalleTxt;
    private com.toedter.calendar.JDateChooser fechaCompra;
    private javax.swing.JButton guardarBtn;
    private javax.swing.JTextField importeEfectivoTxt;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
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
    private javax.swing.JTextField nroCompraTxt;
    private javax.swing.JComboBox<Producto> productoCmb;
    private javax.swing.JComboBox<Proveedor> proveedorCmb;
    private javax.swing.JComboBox<String> tipoCompraCmb;
    private javax.swing.JTextField totalTxt;
    private javax.swing.JComboBox<String> unidadCmb;
    // End of variables declaration//GEN-END:variables
}
