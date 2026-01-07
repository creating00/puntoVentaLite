/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import model.Empleado;
import model.Usuario;
import model.UsuarioEmpleado;

/**
 *
 * @author jonat
 */
public class UsuarioEmpleadoProvider {
    ConexionSqllite conn;

    public UsuarioEmpleadoProvider() {
        conn = new ConexionSqllite();
    }
    public void agregarId_Usuario(UsuarioEmpleado userEmpleado) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO USUARIOEMPLEADO VALUES(null,?,?,1)");
            pstmt.setLong(1, userEmpleado.getId_usuario());
            pstmt.setLong(2, userEmpleado.getId_empleado());
            pstmt.executeUpdate();
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public long buscarIdExistente(UsuarioEmpleado userEmpleado) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_USUARIOEMPLEADO FROM USUARIOEMPLEADO WHERE ID_USUARIO = ?");
            pstmt.setLong(1, userEmpleado.getId_usuario());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("ID_USUARIOEMPLEADO");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return id;
    }
    
    public boolean modificarEstado(UsuarioEmpleado userEmpleado) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE USUARIOEMPLEADO SET ESTADO_FIREBASE = ? WHERE ID_USUARIO = ?");
            pstmt.setInt(1, userEmpleado.getEstado());
            pstmt.setLong(2, userEmpleado.getId_usuario());
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }
    
    public long buscarLoginEmpleado(Empleado empleado) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_EMPLEADO FROM EMPLEADO WHERE USUARIO = ? and PASSWORD = ?");
            pstmt.setString(1, empleado.getUsuario());
            pstmt.setString(2, empleado.getPassword());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("ID_EMPLEADO");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return id;
    }
    
    public long buscarUsuarioEmpleado(long id_empleado) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id_user = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_USUARIO FROM USUARIOEMPLEADO WHERE ID_EMPLEADO = ? ");
            pstmt.setLong(1, id_empleado);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id_user = rs.getLong("ID_USUARIO");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return id_user;
    }
    
    public ArrayList<Usuario> datosUsuarios(Long id_usuario) {
        ArrayList<Usuario> lista = new ArrayList<Usuario>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT USER, PASS FROM USUARIO WHERE ID_DOCUMENT = ? ");
            pstmt.setLong(1,id_usuario);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setUsuario(rs.getString("USER"));
                usuario.setPassword(rs.getString("PASS"));
                lista.add(usuario);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }
    
}
