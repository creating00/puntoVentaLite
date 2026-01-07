/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package config;

import provider.UsuarioProvider;
import vistas.AgregarClienteFrame;
import vistas.LoginFrame;
import vistas.LoginMysql;

/**
 *
 * @author jonat
 */
public class NewMain {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        //se llama a conexion
        //Conexion.conectarFirebase();
        //ConexionSqllite.connect();
        //ConexionSqllite conexionLite = new ConexionSqllite();
        //conexionLite.connect();
        System.out.println(ClassLoader.getSystemResource("puntoVenta.db"));

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AgregarClienteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AgregarClienteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AgregarClienteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AgregarClienteFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        LoginMysql loginFrame = new LoginMysql();
        loginFrame.setVisible(true);
    }

}
