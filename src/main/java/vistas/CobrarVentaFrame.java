/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vistas;

import config.Afip_Conn;
import config.CommonMethods;
import config.IconosPersonalizados;
import config.JasperReportPDF;
import config.ValidacionDecimal;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import model.AfipDatos;
import model.CarritoVenta;
import model.Configuracion;
import model.DatosFactura;
import model.Producto;
import model.Venta;
import provider.ConfiguracionProvider;
import provider.ProductoProvider;
import provider.VentaProvider;
import java.text.NumberFormat;
import java.util.Locale;

/**
 *
 * @author jonat
 */
public class CobrarVentaFrame extends javax.swing.JFrame {

    /**
     * Creates new form VentaRapidaFrame
     */
    private Venta venta;
    private MenuFrame parent;
    private String cambioString;
    private DatosFactura datosFactura;
    private ArrayList<CarritoVenta> listaC;

    public CobrarVentaFrame() {
        initComponents();
        importeTxt.requestFocus();
        ((AbstractDocument) recargoTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        ((AbstractDocument) importeTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        ((AbstractDocument) crediTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        ((AbstractDocument) debiTxt.getDocument()).setDocumentFilter(new ValidacionDecimal());
        morePane.setVisible(false);
        pack();
        NumberFormat formatoAR = NumberFormat.getNumberInstance(new Locale("es", "AR"));
        formatoAR.setMinimumFractionDigits(2);
        formatoAR.setMaximumFractionDigits(2);
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public void setParent(MenuFrame parent) {
        this.parent = parent;
    }

    public void cargarDatosVenta() {
        subTotalTxt.setText("" + venta.getSubTotal());
        descuTxt.setText("" + venta.getDescuento());
        sumar();
    }

    private void cambioCalcular() {

    String importeStr = importeTxt.getText().trim();
    String subTotalStr = subTotalTxt.getText().trim();
    String descuStr = descuTxt.getText().trim();

    // Validación básica
    if (importeStr.isEmpty() || subTotalStr.isEmpty() || descuStr.isEmpty()) {
        cambioTxt.setText("0.00");
        cambioString = "0.00";
        return;
    }

    try {
        double importe = Double.parseDouble(importeStr.replace(",", "."));
        double subTotal = Double.parseDouble(subTotalStr.replace(",", "."));
        double descu = Double.parseDouble(descuStr.replace(",", "."));

        double total = subTotal - ((subTotal * descu) / 100);
        double res = total - importe;

        if (res < 0) {
            res = Math.abs(res);
        }

        if (importe > total) {
            crediChb.setEnabled(false);
            debChb.setEnabled(false);
        } else {
            crediChb.setEnabled(true);
            debChb.setEnabled(true);
        }

        String cambio = String.valueOf(CommonMethods.redondear(res, 2));
        cambioTxt.setText(cambio);
        cambioString = cambio;

        sumar();

    } catch (NumberFormatException e) {
        // Mientras el usuario escribe (ej: ".", ",")
        cambioTxt.setText("0.00");
        cambioString = "0.00";
    }
}


    private void actualizarStock() {
        for (CarritoVenta carrito : listaC) {
            int stock = 0;
            int stockModi = 0;
            if (carrito.getId_producto() > 0) {
                int cantidad = carrito.getCantidad();
                stock = new ProductoProvider().buscarProductoStock(carrito.getId_producto());
                stockModi = stock - cantidad;
                Producto p = new Producto();
                p.setStockActual(stockModi);
                p.setId_producto(carrito.getId_producto());
                new ProductoProvider().modificarStock(p);
            }
        }
    }

    private void sumar() {
        double subTotal = Double.parseDouble(subTotalTxt.getText());
        double descuento = Double.parseDouble(descuTxt.getText());
        double credito = Double.parseDouble(crediTxt.getText());
        double recargo = Double.parseDouble(recargoTxt.getText());
        //double debito = Double.parseDouble(debiTxt.getText());
        double suma;

        credito = credito * ((recargo / 100));

        suma = subTotal - ((subTotal * descuento) / 100) + credito;

        //double TotalFinal = Math.round(suma * 100.0) / 100.0;
        double TotalFinal = CommonMethods.redondear(suma, 2);

        totalTxt.setText("" + TotalFinal);

    }

    private void facturar() throws SQLException {
        Configuracion conf = new ConfiguracionProvider().Config();

        Afip_Conn ac = new Afip_Conn();
        JasperReportPDF jrpdf = new JasperReportPDF();
        switch (venta.getTipoTicket()) {
            case "Factura A" -> {
                listaC = new VentaProvider().ListaCarritoVentaFacturaA(venta.getNroFactura());
                double sumaIva = sumaIva(listaC);
                ac.setConfiguracion(conf);
                ac.setAfipDatos(afipFacturaA(conf.getPtoVenta()));
                ac.iniciar();
                //datosAfip = ac.datosJson(ac.getResponse());
                datosFactura = ac.parsearJson(ac.getResponse());
                jrpdf.printVentaA(venta, datosFactura, conf, listaC, sumaIva);
                ventaCae();
            }
            case "Factura B" -> {
                listaC = new VentaProvider().ListaCarritoVentaFactura(venta.getNroFactura());

                ac.setConfiguracion(conf);
                ac.setAfipDatos(afipFacturaB(conf.getPtoVenta()));
                ac.iniciar();
                //datosAfip = ac.datosJson(ac.getResponse());
                datosFactura = ac.parsearJson(ac.getResponse());
                jrpdf.printVenta(venta, datosFactura, conf, listaC);
                ventaCae();
            }
            default -> {
                listaC = new VentaProvider().ListaCarritoVentaFactura(venta.getNroFactura());
                jrpdf.printVenta(venta, listaC, conf);
            }
        }

    }

    private AfipDatos afipFacturaB(String ptoVenta) {

        //double conIva = redondearIva(venta.getTotal());
        double conIva = CommonMethods.obtenerIva(venta.getTotal(), 21);
        double total = venta.getTotal() + conIva;
        long idCliente = venta.getId_cliente().getIdCliente();
        boolean isTipo = idCliente == 1;
        int ptoV = Integer.parseInt(ptoVenta);
        int docTipo = isTipo ? 99 : 96;

        long docNro = isTipo ? 0L : Long.parseLong(venta.getId_cliente().getDni());

        AfipDatos ad = new AfipDatos();
        ad.setCantReg(1);
        ad.setPtoVta(ptoV);
        ad.setCbteTipo(6);
        ad.setConcepto(1);
        ad.setDocTipo(docTipo);
        ad.setDocNro(docNro); // estaba en 0 : 20000000001
        ad.setCbteDesde(1);
        ad.setCbteHasta(1);
        System.out.println(venta.getFecha());
        ad.setCbteFch(CommonMethods.parsearFechaInt(venta.getFecha()));
        
        ad.setImpTotal(venta.getTotal());
        ad.setImpTotConc(0);
        ad.setImpNeto(venta.getTotal());
        ad.setImpOpEx(0);
        ad.setImpIVA(0);
        ad.setImpTrib(0);
        //ad.setFchServDesde(null);
        //ad.setFchServHasta(null);
        //ad.setFchVtoPago(null);
        ad.setMonId("PES");
        ad.setMonCotiz(1);
        return ad;
    }

    private AfipDatos afipFacturaA(String ptoVenta) {

        double conIva = CommonMethods.obtenerIva(venta.getTotal(), 21);
        double importe_gravado = venta.getTotal() - conIva;
        double total = importe_gravado + conIva;

        int ptoV = Integer.parseInt(ptoVenta);
        System.out.println("JJJJ: " + venta.getId_cliente().getDni());
        System.out.println("Impo: " + importe_gravado);
        System.out.println("total: " + total);
        System.out.println("Venta: " + venta.getTotal());
        System.out.println("Iva: " + conIva);
        String cuit = venta.getId_cliente().getDni().replace("-", "");

        AfipDatos ad = new AfipDatos();
        ad.setCantReg(1);
        ad.setPtoVta(ptoV);
        ad.setCbteTipo(1);
        ad.setConcepto(1);
        ad.setDocTipo(80);
        ad.setDocNro(Long.parseLong(cuit)); // estaba en 0 : 20000000001
        ad.setCbteDesde(1);
        ad.setCbteHasta(1);
        ad.setCbteFch(CommonMethods.parsearFechaInt(venta.getFecha()));
        ad.setImpTotal(venta.getTotal());
        ad.setImpTotConc(0);
        ad.setImpNeto(venta.getTotal());
        ad.setImpOpEx(0);
        ad.setImpIVA(0);
        ad.setImpTrib(0);
        //ad.setFchServDesde(null);
        //ad.setFchServHasta(null);
        //ad.setFchVtoPago(null);
        ad.setMonId("PES");
        ad.setMonCotiz(1);
        return ad;
    }

    private double sumaIva(ArrayList<CarritoVenta> lista) {
        double suma = 0;
        for (CarritoVenta elemento : lista) {
            double precioVenta = elemento.getPrecioVenta();
            double ivaPercent = elemento.getIva();
            suma += new CommonMethods().obtenerIva(precioVenta, ivaPercent);
        }
        return suma;
    }

    private void ventaCae() {
        venta.setCae(datosFactura.getCae());
        venta.setVtocae(datosFactura.getFhCae());
        venta.setComprobante_afip(datosFactura.getVoucher());
        new VentaProvider().actualizarVentaAfip(venta);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        subTotalTxt = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        importeTxt = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cambioTxt = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jPanel3 = new javax.swing.JPanel();
        cobrarBtn = new javax.swing.JButton();
        cancelarBtn = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        descuTxt = new javax.swing.JTextField();
        moreChb = new javax.swing.JCheckBox();
        morePane = new javax.swing.JPanel();
        crediChb = new javax.swing.JCheckBox();
        debChb = new javax.swing.JCheckBox();
        crediTxt = new javax.swing.JTextField();
        recargoTxt = new javax.swing.JTextField();
        debiTxt = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        totalTxt = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jLabel1.setText("TOTAL CARRITO");

        subTotalTxt.setEditable(false);
        subTotalTxt.setText("0");

        jLabel2.setText("IMPORTE CLIENTE");

        importeTxt.setText("0");
        importeTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                importeTxtKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                importeTxtKeyReleased(evt);
            }
        });

        jLabel3.setText("CAMBIO");

        cambioTxt.setEditable(false);
        cambioTxt.setText("0");
        cambioTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cambioTxtActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Cobrar Carrito");

        jSeparator1.setForeground(new java.awt.Color(51, 204, 255));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new java.awt.GridBagLayout());

        cobrarBtn.setText("Cobrar");
        cobrarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cobrarBtnActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        jPanel3.add(cobrarBtn, gridBagConstraints);

        cancelarBtn.setText("Cancelar");
        cancelarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelarBtnActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        jPanel3.add(cancelarBtn, gridBagConstraints);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 13, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 23, Short.MAX_VALUE)
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        jPanel3.add(jPanel4, gridBagConstraints);

        jLabel5.setText("DESCUENTO");

        descuTxt.setEditable(false);
        descuTxt.setText("0");

        moreChb.setText("Mostrar más");
        moreChb.setOpaque(false);
        moreChb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                moreChbActionPerformed(evt);
            }
        });

        morePane.setOpaque(false);

        crediChb.setBackground(new java.awt.Color(255, 255, 255));
        crediChb.setText("CREDITO");
        crediChb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                crediChbActionPerformed(evt);
            }
        });

        debChb.setBackground(new java.awt.Color(255, 255, 255));
        debChb.setText("DEBITO");
        debChb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                debChbActionPerformed(evt);
            }
        });

        crediTxt.setEditable(false);
        crediTxt.setText("0");
        crediTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                crediTxtKeyReleased(evt);
            }
        });

        recargoTxt.setEditable(false);
        recargoTxt.setText("0");
        recargoTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                recargoTxtKeyReleased(evt);
            }
        });

        debiTxt.setEditable(false);
        debiTxt.setText("0");
        debiTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                debiTxtKeyReleased(evt);
            }
        });

        javax.swing.GroupLayout morePaneLayout = new javax.swing.GroupLayout(morePane);
        morePane.setLayout(morePaneLayout);
        morePaneLayout.setHorizontalGroup(
            morePaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(morePaneLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(morePaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(crediChb, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(debChb, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(morePaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(morePaneLayout.createSequentialGroup()
                        .addComponent(crediTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(recargoTxt))
                    .addComponent(debiTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        morePaneLayout.setVerticalGroup(
            morePaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(morePaneLayout.createSequentialGroup()
                .addGap(0, 0, 0)
                .addGroup(morePaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(crediChb)
                    .addComponent(crediTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(recargoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(morePaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(debChb)
                    .addComponent(debiTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jLabel6.setText("TOTAL VENTA");

        totalTxt.setEditable(false);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(moreChb))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(totalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cambioTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(importeTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(descuTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(subTotalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(morePane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jSeparator1)
            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jLabel4)
                .addGap(8, 8, 8)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(subTotalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(descuTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(importeTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cambioTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addComponent(moreChb)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(morePane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(jLabel6)
                    .addComponent(totalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 12, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void cambioTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cambioTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cambioTxtActionPerformed

    private void crediChbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_crediChbActionPerformed
        boolean isSelected = crediChb.isSelected();

        crediTxt.setEditable(isSelected);
        recargoTxt.setEditable(isSelected);
        if (crediChb.isSelected()) {
            crediTxt.setText(cambioString);
            recargoTxt.requestFocus();
            cambioTxt.setText("0");
            debiTxt.setText("0");
        } else {
            crediTxt.setText("0");
            recargoTxt.setText("0");
            sumar();
        }
    }//GEN-LAST:event_crediChbActionPerformed

    private void debChbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_debChbActionPerformed
        boolean isSelected = debChb.isSelected();

        debiTxt.setEditable(isSelected);
        if (debChb.isSelected() && !crediChb.isSelected()) {

            debiTxt.setText(cambioString);
            debiTxt.requestFocus();
            cambioTxt.setText("0");
        } else {
            debiTxt.setText("0");
            sumar();
        }
    }//GEN-LAST:event_debChbActionPerformed

    private void cobrarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cobrarBtnActionPerformed
        Date currentDate = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = formatter.format(currentDate);
        double subTotal = Double.parseDouble(subTotalTxt.getText());
        double importe = Double.parseDouble(importeTxt.getText());
        double credito = Double.parseDouble(crediTxt.getText());
        double recargo = Double.parseDouble(recargoTxt.getText());
        double debito = Double.parseDouble(debiTxt.getText());
        double total = Double.parseDouble(totalTxt.getText());
        credito = credito * (1 + (recargo / 100));

        venta.setSubTotal(subTotal);
        venta.setImporte(subTotal);
        venta.setImporteDebito(debito);
        venta.setImporteCredito(credito);
        venta.setFecha(formattedDate);
        venta.setRecargo(recargo);
        venta.setTotal(total);

        boolean guardar = false;
        if (venta.getId_venta() == null) {
            guardar = new VentaProvider().agregarVenta(venta);
        } else {
            guardar = new VentaProvider().actualizarVenta(venta);
        }
        if (guardar) {
            JOptionPane.showMessageDialog(null, "El Carrito se cobró exitosamente", "Cobrar Carrito", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
            //parent.generarNumeroFac();
            try {
                facturar();
                actualizarStock();
            } catch (SQLException ex) {
                Logger.getLogger(CobrarVentaFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
            parent.limpiar();
            this.dispose();
        }
    }//GEN-LAST:event_cobrarBtnActionPerformed

    private void importeTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_importeTxtKeyReleased
    
        importeTxt.getDocument().addDocumentListener(new DocumentListener() {
    @Override
    public void insertUpdate(DocumentEvent e) {
        if (importeTxt.hasFocus()) {
            cambioCalcular();
        }
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        if (importeTxt.hasFocus()) {
            cambioCalcular();
        }
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        if (importeTxt.hasFocus()) {
            cambioCalcular();
        }
    }
});


    }//GEN-LAST:event_importeTxtKeyReleased

    private void crediTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_crediTxtKeyReleased
        if (!crediTxt.getText().isEmpty()) {
            sumar();
        }
    }//GEN-LAST:event_crediTxtKeyReleased

    private void recargoTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_recargoTxtKeyReleased
        if (!recargoTxt.getText().isEmpty()) {
            sumar();
        }
    }//GEN-LAST:event_recargoTxtKeyReleased

    private void debiTxtKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_debiTxtKeyReleased
        if (!debiTxt.getText().isEmpty()) {
            double importeCambio = Double.parseDouble(cambioString);
            double debito = Double.parseDouble(debiTxt.getText());
            double fin = importeCambio - debito;

            crediTxt.setText("" + CommonMethods.redondear(fin, 2));
            sumar();
        }
    }//GEN-LAST:event_debiTxtKeyReleased

    private void cancelarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarBtnActionPerformed
        this.dispose();
    }//GEN-LAST:event_cancelarBtnActionPerformed

    private void moreChbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_moreChbActionPerformed
        // TODO add your handling code here:
        morePane.setVisible(moreChb.isSelected());
        pack();
    }//GEN-LAST:event_moreChbActionPerformed

    private void importeTxtKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_importeTxtKeyPressed
      if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
        cobrarConEnter();
        }
    }//GEN-LAST:event_importeTxtKeyPressed
    
    public void cobrarConEnter(){
        Date currentDate = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String formattedDate = formatter.format(currentDate);
        double subTotal = Double.parseDouble(subTotalTxt.getText());
        double importe = Double.parseDouble(importeTxt.getText());
        double credito = Double.parseDouble(crediTxt.getText());
        double recargo = Double.parseDouble(recargoTxt.getText());
        double debito = Double.parseDouble(debiTxt.getText());
        double total = Double.parseDouble(totalTxt.getText());
        credito = credito * (1 + (recargo / 100));

        venta.setSubTotal(subTotal);
        venta.setImporte(subTotal);
        venta.setImporteDebito(debito);
        venta.setImporteCredito(credito);
        venta.setFecha(formattedDate);
        venta.setRecargo(recargo);
        venta.setTotal(total);

        boolean guardar = false;
        if (venta.getId_venta() == null) {
            guardar = new VentaProvider().agregarVenta(venta);
        } else {
            guardar = new VentaProvider().actualizarVenta(venta);
        }
        if (guardar) {
            //parent.generarNumeroFac();
            try {
                facturar();
                actualizarStock();
                //JOptionPane.showMessageDialog(null, "El Carrito se cobró exitosamente", "Cobrar Carrito", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
            } catch (SQLException ex) {
                Logger.getLogger(CobrarVentaFrame.class.getName()).log(Level.SEVERE, null, ex);
            }
            parent.limpiar();
            this.dispose();
        }
    }
    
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
            java.util.logging.Logger.getLogger(CobrarVentaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CobrarVentaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CobrarVentaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CobrarVentaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CobrarVentaFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField cambioTxt;
    private javax.swing.JButton cancelarBtn;
    private javax.swing.JButton cobrarBtn;
    private javax.swing.JCheckBox crediChb;
    private javax.swing.JTextField crediTxt;
    private javax.swing.JCheckBox debChb;
    private javax.swing.JTextField debiTxt;
    private javax.swing.JTextField descuTxt;
    private javax.swing.JTextField importeTxt;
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
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JCheckBox moreChb;
    private javax.swing.JPanel morePane;
    private javax.swing.JTextField recargoTxt;
    private javax.swing.JTextField subTotalTxt;
    private javax.swing.JTextField totalTxt;
    // End of variables declaration//GEN-END:variables
}
