/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vistas;

import config.IconosPersonalizados;
import config.MenuPermisos;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;

/**
 *
 * @author Kevin
 */
public class ModificarPermisoFrame extends javax.swing.JFrame {

    /**
     * Creates new form AgregarPermisos
     */
    private Map<String, JCheckBox> permisosMap;
    private MenuPermisos mp;
    private ArrayList<String> permisos;
    private ArrayList<String> permisosUncheck;
    private ModificarEmpleadoFrame mef;

    public ModificarPermisoFrame() {
        initComponents();
        permisosMap = new HashMap<>();
        mp = new MenuPermisos();
        permisos = new ArrayList<>();
        permisosUncheck = new ArrayList<>();
        mapearPermisos();
        setLocationRelativeTo(null);
    }

    public void setPermisos(ArrayList<String> permisos) {
        this.permisos = permisos;
    }

    private void mapearPermisos() {
        permisosMap.put(mp.getAdminCliente(), adminClienteCk);
        permisosMap.put(mp.getAdminEmpleado(), adminEmpleadoCk);
        permisosMap.put(mp.getAdminProducto(), adminProductoCk);
        permisosMap.put(mp.getAdminProveedor(), adminProveedorCk);
        permisosMap.put(mp.getAdminVenta(), adminVentaCk);
        permisosMap.put(mp.getAdminCompra(), adminCompraCk);
        permisosMap.put(mp.getAdminInforme(), adminInformeCk);
        permisosMap.put(mp.getAdminCaja(), adminCajaCk);
        permisosMap.put(mp.getAdminConfig(), adminConfigCk);
    }

    public void setMef(ModificarEmpleadoFrame mef) {
        this.mef = mef;
    }

    private void guardarPermisos() {

        if (permisosMap.get(mp.getAdminCliente()).isSelected()) {
            if (!permisos.contains(mp.getAdminCliente())) {
                permisosUncheck.remove(mp.getAdminCliente());
                permisos.add(mp.getAdminCliente());
            }
        } else {
            permisos.remove(mp.getAdminCliente());
            if (!permisosUncheck.contains(mp.getAdminCliente())) {
                permisosUncheck.add(mp.getAdminCliente());
            }
        }

        if (permisosMap.get(mp.getAdminEmpleado()).isSelected()) {
            if (!permisos.contains(mp.getAdminEmpleado())) {
                permisosUncheck.remove(mp.getAdminEmpleado());
                permisos.add(mp.getAdminEmpleado());
            }
        } else {
            permisos.remove(mp.getAdminEmpleado());
            if (!permisosUncheck.contains(mp.getAdminEmpleado())) {
                permisosUncheck.add(mp.getAdminEmpleado());
            }
        }

        if (permisosMap.get(mp.getAdminProducto()).isSelected()) {
            if (!permisos.contains(mp.getAdminProducto())) {
                permisosUncheck.remove(mp.getAdminProducto());
                permisos.add(mp.getAdminProducto());
            }
        } else {
            permisos.remove(mp.getAdminProducto());
            if (!permisosUncheck.contains(mp.getAdminProducto())) {
                permisosUncheck.add(mp.getAdminProducto());
            }
        }
        if (permisosMap.get(mp.getAdminProveedor()).isSelected()) {
            if (!permisos.contains(mp.getAdminProveedor())) {
                permisosUncheck.remove(mp.getAdminProveedor());
                permisos.add(mp.getAdminProveedor());
            }
        } else {
            permisos.remove(mp.getAdminProveedor());
            if (!permisosUncheck.contains(mp.getAdminProveedor())) {
                permisosUncheck.add(mp.getAdminProveedor());
            }
        }
        if (permisosMap.get(mp.getAdminVenta()).isSelected()) {
            if (!permisos.contains(mp.getAdminVenta())) {
                permisosUncheck.remove(mp.getAdminVenta());
                permisos.add(mp.getAdminVenta());
            }
        } else {
            permisos.remove(mp.getAdminVenta());
            if (!permisosUncheck.contains(mp.getAdminVenta())) {
                permisosUncheck.add(mp.getAdminVenta());
            }
        }
        if (permisosMap.get(mp.getAdminCompra()).isSelected()) {
            if (!permisos.contains(mp.getAdminCompra())) {
                permisosUncheck.remove(mp.getAdminCompra());
                permisos.add(mp.getAdminCompra());
            }
        } else {
            permisos.remove(mp.getAdminCompra());
            if (!permisosUncheck.contains(mp.getAdminCompra())) {
                permisosUncheck.add(mp.getAdminCompra());
            }
        }
        if (permisosMap.get(mp.getAdminInforme()).isSelected()) {
            if (!permisos.contains(mp.getAdminInforme())) {
                permisosUncheck.remove(mp.getAdminInforme());
                permisos.add(mp.getAdminInforme());
            }
        } else {
            permisos.remove(mp.getAdminInforme());
            if (!permisosUncheck.contains(mp.getAdminInforme())) {
                permisosUncheck.add(mp.getAdminInforme());
            }
        }
        if (permisosMap.get(mp.getAdminCaja()).isSelected()) {
            if (!permisos.contains(mp.getAdminCaja())) {
                permisosUncheck.remove(mp.getAdminCaja());
                permisos.add(mp.getAdminCaja());
            }
        } else {
            permisos.remove(mp.getAdminCaja());
            if (!permisosUncheck.contains(mp.getAdminCaja())) {
                permisosUncheck.add(mp.getAdminCaja());
            }
        }
        if (permisosMap.get(mp.getAdminConfig()).isSelected()) {
            if (!permisos.contains(mp.getAdminConfig())) {
                permisosUncheck.remove(mp.getAdminConfig());
                permisos.add(mp.getAdminConfig());
            }
        } else {
            permisos.remove(mp.getAdminConfig());
            if (!permisosUncheck.contains(mp.getAdminConfig())) {
                permisosUncheck.add(mp.getAdminConfig());
            }
        }
        JOptionPane.showMessageDialog(null, "Los datos se guardaron exitosamente", "Asignar Permisos", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        contenedorPane = new javax.swing.JPanel();
        guardarBtn = new javax.swing.JButton();
        adminClienteCk = new javax.swing.JCheckBox();
        adminEmpleadoCk = new javax.swing.JCheckBox();
        adminProductoCk = new javax.swing.JCheckBox();
        adminProveedorCk = new javax.swing.JCheckBox();
        adminVentaCk = new javax.swing.JCheckBox();
        adminCajaCk = new javax.swing.JCheckBox();
        adminCompraCk = new javax.swing.JCheckBox();
        adminInformeCk = new javax.swing.JCheckBox();
        adminConfigCk = new javax.swing.JCheckBox();
        cancelarBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Asignar Permisos");

        contenedorPane.setBackground(new java.awt.Color(255, 255, 255));
        contenedorPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 204, 255)));

        guardarBtn.setText("Modificar");
        guardarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                guardarBtnActionPerformed(evt);
            }
        });

        adminClienteCk.setText("Admin.Cliente");
        adminClienteCk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminClienteCkActionPerformed(evt);
            }
        });

        adminEmpleadoCk.setText("Admin.Empleado");

        adminProductoCk.setText("Admin.Producto");
        adminProductoCk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminProductoCkActionPerformed(evt);
            }
        });

        adminProveedorCk.setText("Admin.Proveedor");

        adminVentaCk.setText("Admin.Venta");

        adminCajaCk.setText("Admin.Caja");

        adminCompraCk.setText("Admin.Compra");
        adminCompraCk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                adminCompraCkActionPerformed(evt);
            }
        });

        adminInformeCk.setText("Admin.Informe");

        adminConfigCk.setText("Admin.Configuracion");

        cancelarBtn.setText("Cabcelar");
        cancelarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelarBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout contenedorPaneLayout = new javax.swing.GroupLayout(contenedorPane);
        contenedorPane.setLayout(contenedorPaneLayout);
        contenedorPaneLayout.setHorizontalGroup(
            contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contenedorPaneLayout.createSequentialGroup()
                .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(contenedorPaneLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(adminVentaCk)
                            .addComponent(adminClienteCk))
                        .addGap(8, 8, 8)
                        .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(adminEmpleadoCk)
                            .addComponent(adminCompraCk))
                        .addGap(8, 8, 8)
                        .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(adminProductoCk)
                            .addComponent(adminInformeCk))
                        .addGap(9, 9, 9)
                        .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(adminProveedorCk)
                            .addComponent(adminCajaCk)))
                    .addGroup(contenedorPaneLayout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(adminConfigCk))
                    .addGroup(contenedorPaneLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(guardarBtn)
                        .addGap(18, 18, 18)
                        .addComponent(cancelarBtn)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        contenedorPaneLayout.setVerticalGroup(
            contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, contenedorPaneLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(adminClienteCk)
                    .addComponent(adminEmpleadoCk)
                    .addComponent(adminProductoCk)
                    .addComponent(adminProveedorCk))
                .addGap(18, 18, 18)
                .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(adminVentaCk)
                    .addComponent(adminCompraCk)
                    .addComponent(adminInformeCk)
                    .addComponent(adminCajaCk))
                .addGap(18, 18, 18)
                .addComponent(adminConfigCk)
                .addGap(18, 18, Short.MAX_VALUE)
                .addGroup(contenedorPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(guardarBtn)
                    .addComponent(cancelarBtn))
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(contenedorPane, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(contenedorPane, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void adminCompraCkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminCompraCkActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_adminCompraCkActionPerformed

    private void adminProductoCkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminProductoCkActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_adminProductoCkActionPerformed

    private void cancelarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarBtnActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_cancelarBtnActionPerformed

    private void guardarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_guardarBtnActionPerformed
        // TODO add your handling code here:
        guardarPermisos();
        mef.setPermisos(permisos);
        mef.setPermisosUncheck(permisosUncheck);
        this.dispose();
    }//GEN-LAST:event_guardarBtnActionPerformed

    public void cargarPermisos() {
        if (permisos != null) {
            if (!permisos.isEmpty()) {
                for (String permiso : permisos) {
                    permisosMap.get(permiso).setSelected(true);
                }
            }
        }
    }
    private void adminClienteCkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_adminClienteCkActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_adminClienteCkActionPerformed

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
            java.util.logging.Logger.getLogger(ModificarPermisoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ModificarPermisoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ModificarPermisoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ModificarPermisoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ModificarPermisoFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox adminCajaCk;
    private javax.swing.JCheckBox adminClienteCk;
    private javax.swing.JCheckBox adminCompraCk;
    private javax.swing.JCheckBox adminConfigCk;
    private javax.swing.JCheckBox adminEmpleadoCk;
    private javax.swing.JCheckBox adminInformeCk;
    private javax.swing.JCheckBox adminProductoCk;
    private javax.swing.JCheckBox adminProveedorCk;
    private javax.swing.JCheckBox adminVentaCk;
    private javax.swing.JButton cancelarBtn;
    private javax.swing.JPanel contenedorPane;
    private javax.swing.JButton guardarBtn;
    // End of variables declaration//GEN-END:variables

}
