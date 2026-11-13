/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vistas;

import config.IconosPersonalizados;
import config.ValidacionEnteros;
import config.SesionEmpleado;
import java.awt.Component;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import model.Empleado;
import model.EmpleadoPermiso;
import model.Permiso;
import model.Rol;
import model.UsuarioEmpleado;
import provider.EmpleadoPermisoProvider;
import provider.EmpleadoProvider;
import provider.PermisoProvider;
import provider.RolProvider;
import provider.UsuarioEmpleadoProvider;
import provider.AutenticacionLocalProvider;

/**
 *
 * @author jonat
 */
public class AgregarEmpleadoFrame extends javax.swing.JFrame {

    /**
     * Creates new form AgregarEmpleadoFrame
     */
    private ArrayList<Rol> roles;
    private DefaultComboBoxModel<Rol> comboModelRol;
    private DefaultComboBoxModel<Permiso> comboModelPermiso;
    private Rol rolSeleccionar;
    private Permiso permisoSeleccionar;
    private ArrayList<String> permisos;
    private Long idDocument = 0L;

    public AgregarEmpleadoFrame() {
        initComponents();
        validacionNumerica();
        selecionar();
        cargarRol();
        permisos = new ArrayList<>();
        setLocationRelativeTo(null);
        cerrar();
    }

    private void guardarUsuarioEmp(Long IdDocument, Long id_empleado) {
        UsuarioEmpleado ue = new UsuarioEmpleado();
        ue.setId_usuario(IdDocument);
        ue.setId_empleado(id_empleado);
        new UsuarioEmpleadoProvider().agregarId_Usuario(ue);
        JOptionPane.showMessageDialog(null, "Los datos se guardaron exitosamente", "Agregar Empleado", JOptionPane.INFORMATION_MESSAGE, new IconosPersonalizados().getIconoRedimensionado());
        limpiar();
    }

    private void limpiar() {

    for (Component component : contenedroPane.getComponents()) {

        if (component instanceof JTextField) {
            ((JTextField) component).setText("");
        }

        if (component instanceof JComboBox) {
            ((JComboBox<?>) component).setSelectedIndex(0);
        }

        if (component instanceof JPasswordField) {
            ((JPasswordField) component).setText("");
        }
    }
}


    private void selecionar() {
        rolSeleccionar = new Rol();
        rolSeleccionar.setId_rol(0L);
        rolSeleccionar.setDescripcion("SELECCIONAR");

        permisoSeleccionar = new Permiso();
        permisoSeleccionar.setId_permiso(0L);
        permisoSeleccionar.setFuncion("SELECCIONAR");
    }

    public void cargarRol() {
        try {
            RolProvider rolP = new RolProvider();
            roles = rolP.ListaRol();
            Empleado sesion = SesionEmpleado.getEmpleado();
            boolean administrador = sesion != null && sesion.getId_rol() != null
                    && "Administrador".equalsIgnoreCase(sesion.getId_rol().getDescripcion());
            if (!administrador) {
                roles.removeIf(rol -> "Administrador".equalsIgnoreCase(rol.getDescripcion().trim()));
            } else if (roles.stream().noneMatch(rol -> "Administrador".equalsIgnoreCase(rol.getDescripcion().trim()))) {
                Rol admin = new Rol();
                admin.setId_rol(-1L);
                admin.setDescripcion("Administrador");
                roles.add(admin);
            }
            comboModelRol = new DefaultComboBoxModel<>(roles.toArray(Rol[]::new));
            comboModelRol.insertElementAt(rolSeleccionar, 0);
            id_rolCbx.setModel(comboModelRol);
            id_rolCbx.setSelectedIndex(0);
        } catch (Exception e) {
        }
    }

    private void validacionNumerica() {
        ((AbstractDocument) dniTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
        ((AbstractDocument) telefonoTxt.getDocument()).setDocumentFilter(new ValidacionEnteros());
    }

    private Empleado captaurarDatos() {
        Empleado emp = new Empleado();
        emp.setDni(dniTxt.getText().trim());
        emp.setNombre(nombreTxt.getText().trim());
        emp.setDireccion(direccionTxt.getText().trim());
        emp.setTelefono(telefonoTxt.getText().trim());
        emp.setId_rol(id_rolCbx.getItemAt(id_rolCbx.getSelectedIndex()));
        emp.setUsuario(usuarioTxt.getText());
        emp.setPassword(passwordTxt.getText());
        return emp;
    }

    public void cerrar() {
        try {
            this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    abrirListaEmpleado();
                }
            });
        } catch (Exception e) {
        }
    }

    public void abrirListaEmpleado() {
        AdminEmpleadoFrame aef = new AdminEmpleadoFrame();
        aef.setVisible(true);
        this.dispose();
    }

    public void setIdDocument(Long idDocument) {
        this.idDocument = idDocument;
    }

    public void setPermisos(ArrayList<String> permisos) {
        this.permisos = permisos;
    }

    private void asignarPermisos(Empleado emp) {
        EmpleadoPermiso empleadoPermiso = new EmpleadoPermiso();
        Permiso per;
        empleadoPermiso.setId_empleado(emp);
        if (!permisos.isEmpty()) {
            for (String permiso : permisos) {
                per = new Permiso();
                per.setId_permiso(new PermisoProvider().recuperarIdPermiso(permiso));
                empleadoPermiso.setId_permiso(per);
                new EmpleadoPermisoProvider().agregarEmpleadoPermiso(empleadoPermiso);
            }
        }

    }

    private void guardarEmpleado() {
        Empleado emp = captaurarDatos();
        if (emp.getId_rol() == null || emp.getId_rol().getId_rol() == 0L) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol.");
            return;
        }
        if ("Administrador".equalsIgnoreCase(emp.getId_rol().getDescripcion().trim())) {
            guardarAdministrador(emp);
            return;
        }

        boolean guardar;
        guardar = new EmpleadoProvider().agregarEmpleado(emp);
        if (guardar) {
            Long id_empleado = new EmpleadoProvider().recuperarIdInsert();
            emp.setId_empleado(id_empleado);
            asignarPermisos(emp);
            guardarUsuarioEmp(idDocument, id_empleado);
        } else {
            JOptionPane.showMessageDialog(null, "No se pudo guardar", "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarAdministrador(Empleado emp) {
        guardarBtn.setEnabled(false);
        new javax.swing.SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                new AutenticacionLocalProvider().registrarAdministrador(emp.getUsuario(), emp.getPassword());
                return null;
            }

            @Override
            protected void done() {
                guardarBtn.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(AgregarEmpleadoFrame.this, "Administrador registrado correctamente.");
                    limpiar();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    JOptionPane.showMessageDialog(AgregarEmpleadoFrame.this,
                            causa instanceof IllegalArgumentException ? causa.getMessage()
                                    : "No se pudo registrar el administrador en SQLite.",
                            "Registro de administrador", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        contenedroPane = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        dniTxt = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        nombreTxt = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        telefonoTxt = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        direccionTxt = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        id_rolCbx = new javax.swing.JComboBox<>();
        guardarBtn = new javax.swing.JButton();
        cancelarBtn = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        usuarioTxt = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        mostrarChb = new javax.swing.JCheckBox();
        passwordTxt = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        contenedroPane.setBackground(new java.awt.Color(255, 255, 255));
        contenedroPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(51, 204, 255)));

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Agregar Empleado");

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel2.setText("DNI");

        dniTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        dniTxt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                dniTxtKeyTyped(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel3.setText("NOMBRE");

        nombreTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel4.setText("TELEFONO");

        telefonoTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel5.setText("ROL");

        direccionTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel6.setText("DIRECCION");

        id_rolCbx.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        guardarBtn.setText("GUARDAR");
        guardarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                guardarBtnActionPerformed(evt);
            }
        });

        cancelarBtn.setText("CANCELAR");
        cancelarBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelarBtnActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel7.setText("PERMISO");

        jButton1.setText("Agregar Permisos");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel8.setText("USUARIO");

        usuarioTxt.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel9.setText("CONTRASEÑA");

        mostrarChb.setBackground(new java.awt.Color(255, 255, 255));
        mostrarChb.setText("Mostrar");
        mostrarChb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                mostrarChbActionPerformed(evt);
            }
        });

        passwordTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                passwordTxtActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout contenedroPaneLayout = new javax.swing.GroupLayout(contenedroPane);
        contenedroPane.setLayout(contenedroPaneLayout);
        contenedroPaneLayout.setHorizontalGroup(
            contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(contenedroPaneLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel6)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9)
                    .addComponent(jLabel5)
                    .addComponent(jLabel7))
                .addGap(8, 8, 8)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(nombreTxt)
                    .addComponent(dniTxt)
                    .addComponent(direccionTxt)
                    .addComponent(telefonoTxt)
                    .addGroup(contenedroPaneLayout.createSequentialGroup()
                        .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton1)
                            .addGroup(contenedroPaneLayout.createSequentialGroup()
                                .addComponent(passwordTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(mostrarChb))
                            .addComponent(usuarioTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(id_rolCbx, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(contenedroPaneLayout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addComponent(guardarBtn)
                .addGap(35, 35, 35)
                .addComponent(cancelarBtn)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        contenedroPaneLayout.setVerticalGroup(
            contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(contenedroPaneLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(12, 12, 12)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(dniTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nombreTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(telefonoTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(direccionTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(usuarioTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addGap(10, 10, 10)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(passwordTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(mostrarChb)))
                .addGap(8, 8, 8)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(id_rolCbx, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(9, 9, 9)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jButton1))
                .addGap(12, 12, 12)
                .addGroup(contenedroPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cancelarBtn)
                    .addComponent(guardarBtn))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(contenedroPane, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(contenedroPane, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void guardarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_guardarBtnActionPerformed
        // TODO add your handling code here:
        guardarEmpleado();

    }//GEN-LAST:event_guardarBtnActionPerformed

    private void dniTxtKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_dniTxtKeyTyped
        // TODO add your handling code here:
        if (dniTxt.getText().length() == 8) {
            evt.consume(); // Elimina los caracteres que se introduzcan cuando se alcanza el límite
        }
    }//GEN-LAST:event_dniTxtKeyTyped

    private void cancelarBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarBtnActionPerformed
        // TODO add your handling code here:
        abrirListaEmpleado();
        this.dispose();
    }//GEN-LAST:event_cancelarBtnActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        AgregarPermisoFrame apf = new AgregarPermisoFrame();
        apf.setPermisos(permisos);
        apf.cargarPermisos();
        apf.setAef(this);
        apf.setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void mostrarChbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_mostrarChbActionPerformed

        if (mostrarChb.isSelected()) {
            passwordTxt.setEchoChar((char) 0); //password = JPasswordField
        } else {
            passwordTxt.setEchoChar('*');
        }
    }//GEN-LAST:event_mostrarChbActionPerformed

    private void passwordTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passwordTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_passwordTxtActionPerformed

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
            java.util.logging.Logger.getLogger(AgregarEmpleadoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AgregarEmpleadoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AgregarEmpleadoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AgregarEmpleadoFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AgregarEmpleadoFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cancelarBtn;
    private javax.swing.JPanel contenedroPane;
    private javax.swing.JTextField direccionTxt;
    private javax.swing.JTextField dniTxt;
    private javax.swing.JButton guardarBtn;
    private javax.swing.JComboBox<Rol> id_rolCbx;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JCheckBox mostrarChb;
    private javax.swing.JTextField nombreTxt;
    private javax.swing.JPasswordField passwordTxt;
    private javax.swing.JTextField telefonoTxt;
    private javax.swing.JTextField usuarioTxt;
    // End of variables declaration//GEN-END:variables
}
