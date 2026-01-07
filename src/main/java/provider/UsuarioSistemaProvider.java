/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Usuario;

/**
 *
 * @author jonat
 */
public class UsuarioSistemaProvider {

    ConexionSqllite conn;

    public UsuarioSistemaProvider() {
        conn = new ConexionSqllite();
    }

    public void agregarUsuario(Usuario usuario) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO usuario VALUES(null,?,?,?)");
            pstmt.setString(1, usuario.getUsuario());
            pstmt.setString(2, usuario.getPassword());
            pstmt.setLong(3, usuario.getId_document());
            pstmt.executeUpdate();
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public long buscarUsuarioExistente(Usuario usuario) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_USUARIO FROM USUARIO WHERE USER = ? and PASS = ? ");
            pstmt.setString(1, usuario.getUsuario());
            pstmt.setString(2, usuario.getPassword());
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("ID_USUARIO");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return id;
    }
    
    public String buscarUsuarioExistenteString(Long usuario) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String id = "";
        try {
            pstmt = conn.connect().prepareStatement("SELECT USER FROM USUARIO WHERE ID_DOCUMENT = ?");
            pstmt.setLong(1, usuario);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getString("USER");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return id;
    }
    public Long buscarUsuarioExistenteDocument(Long usuario) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_DOCUMENT FROM USUARIO WHERE ID_USUARIO = ?");
            pstmt.setLong(1, usuario);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                id = rs.getLong("ID_DOCUMENT");
            }
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return id;
    }

    public Long recuperarIdInsert() {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_DOCUMENT FROM USUARIO ORDER BY ID_DOCUMENT DESC LIMIT 1");
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getLong("ID_DOCUMENT");
            }
        } catch (SQLException ex) {
            Logger.getLogger(ProductoProvider.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            // Cierra el ResultSet
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException ex) {
                    Logger.getLogger(ProductoProvider.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    /* ignored */
                }
            }
            // Cierra la conexión
            if (conn != null) {
                conn.desconectar();
            }
        }
        return null;
    }
}
