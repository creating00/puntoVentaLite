/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.ConexionSqllite;
import java.awt.Frame;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import model.Empleado;
import model.Usuario;
import vistas.JDialogs.SeleccionarCajaAbierta;

/**
 *
 * @author jonat
 */
public class UsuarioProvider {
    ConexionSqllite conn;
    public UsuarioProvider() {
        conn = new ConexionSqllite();
    }

    Empleado emp;
    private java.awt.Frame parent;
    private boolean isEmpleado = false;

    public int obtenerDatosLogin(String user, String pass, String rool) {
        try {
            Empleado autenticado = isEmpleado || "Empleado".equals(rool)
                    ? new EmpleadoLoginProvider().login(user, pass)
                    : new AutenticacionLocalProvider().autenticar(user, pass);
            if (autenticado == null) {
                JOptionPane.showMessageDialog(parent, "Usuario o contraseña incorrectos.");
                return 0;
            }
            emp = autenticado;
            config.SesionEmpleado.setEmpleado(emp);
            inicio();
            return 1;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(parent, "No se pudo acceder a la base SQLite.");
            return 0;
        }
    }
    public long buscarUsuarioExistente(Usuario usuario) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("Select id_Usuario from Usuario where user = ? and pass = ?");
            pstmt.setString(1, usuario.getUsuario());
            pstmt.setString(2, usuario.getPassword());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("id_Usuario");
            }           
            inicio();                   
                                                      
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

    public void inicio() {
        try {
            parent.setVisible(false);
            /*MenuFrame menuFrame = new MenuFrame();
            menuFrame.setEmp(emp);
            menuFrame.setEmpleadoCajeroTxt(emp.getNombre());
            menuFrame.asignarPermisosPrueba();
            menuFrame.setVisible(true);*/
            SeleccionarCajaAbierta abierta = new SeleccionarCajaAbierta(parent, true);
            abierta.setEmp(emp);
            abierta.setAbierto(true);
            abierta.setVisible(true);
            abierta.repaint();
            parent.dispose();

        } catch (Exception e) {
            System.out.println("error abrir menu " + e);
            e.printStackTrace();
        }
    }

    public void setEmpleado(Empleado emp) {
        this.emp = emp;
    }

    public void setParent(Frame parent) {
        this.parent = parent;
    }

    public void setIsEmpleado(boolean isEmpleado) {
        this.isEmpleado = isEmpleado;
    }
}
