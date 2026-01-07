/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.ConexionSqllite;
import static groovy.xml.dom.DOMCategory.parent;
import java.awt.Frame;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import model.Empleado;
import model.Rol;
import model.Usuario;
import model.UsuarioEmpleado;
import vistas.JDialogs.SeleccionarCajaAbierta;

/**
 *
 * @author jonat
 */
public class UsuarioLoginProvider {
    ConexionSqllite conn;
    Empleado emp;
    private java.awt.Frame parent;
    private boolean isEmpleado = false;
    public UsuarioLoginProvider() {
        conn = new ConexionSqllite();
    }
     
    public long buscarUsuarioExistente(Usuario usuario) {

    String sql = "SELECT ID_USUARIO FROM Usuario WHERE USER = ? AND PASS = ?";
    long id = 0;

    try (Connection c = conn.connect();
         PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setString(1, usuario.getUsuario());
        ps.setString(2, usuario.getPassword());

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                id = rs.getLong("ID_USUARIO");
                System.out.println("ID encontrado: " + id);
                emp.setId_empleado(id);
                inicio();
            } else {
                System.out.println("NO encontró filas");
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return id;
}
    public Empleado buscarEmpleadoExistente(Empleado usuario) {

    String sql = """
        SELECT 
            E.ID_EMPLEADO,
            E.NOMBRE,
            E.USUARIO,
            E.ID_ROL,
            R.DESCRIPCION
        FROM EMPLEADO E
        JOIN ROL R ON E.ID_ROL = R.ID_ROL
        WHERE E.USUARIO = ? AND E.PASSWORD = ?
    """;

    try (Connection c = conn.connect();
         PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setString(1, usuario.getUsuario());
        ps.setString(2, sha256(usuario.getPassword())); // ✅ HASH ACÁ

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                // 🔹 Rol
                Rol rol = new Rol();
                rol.setId_rol(rs.getLong("ID_ROL"));
                rol.setDescripcion(rs.getString("DESCRIPCION"));

                // 🔹 Empleado
                Empleado emp = new Empleado();
                emp.setId_empleado(rs.getLong("ID_EMPLEADO"));
                emp.setNombre(rs.getString("NOMBRE"));
                emp.setUsuario(rs.getString("USUARIO"));
                emp.setId_rol(rol);

                return emp;
            } else {
                System.out.println("NO encontró empleado (hash no coincide)");
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return null;
}

private String sha256(String base) {
    try {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    } catch (Exception ex) {
        throw new RuntimeException(ex);
    }
}

/*public long buscarEmpleadoExistente(Empleado usuario) {

    String sql = "SELECT ID_EMPLEADO FROM EMPLEADO WHERE USUARIO = ? AND PASSWORD = ?";
    long id = 0;

    try (Connection c = conn.connect();
         PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setString(1, usuario.getUsuario());
        ps.setString(2, usuario.getPassword());

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                id = rs.getLong("ID_EMPLEADO");
                System.out.println("ID empleado encontrado: " + id);
                emp.setId_empleado(id);
                inicio();
            } else {
                System.out.println("NO encontró filas");
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return id;
}*/
    public void inicio(){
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
