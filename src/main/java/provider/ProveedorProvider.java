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
import model.Proveedor;


/**
 *
 * @author jonat
 */
public class ProveedorProvider {
    ConexionSqllite conn;

    public ProveedorProvider() {
        conn = new ConexionSqllite();
    }
    
    public void agregarProveedor(Proveedor proveedor) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO PROVEEDOR VALUES(NULL,?,?,?,?)");
            pstmt.setString(1, proveedor.getDescripcion());
            pstmt.setString(2, proveedor.getTelefono());
            pstmt.setString(3, proveedor.getDireccion());
            pstmt.setInt(4, proveedor.getEstado());
            pstmt.executeUpdate();
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public ArrayList<Proveedor> ListaProveedor() {
        ArrayList<Proveedor> lista = new ArrayList<Proveedor>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM PROVEEDOR WHERE ESTADO = 0");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Proveedor proveedor = new Proveedor();
                proveedor.setId_proveedor(rs.getLong("id_proveedor"));
                proveedor.setDescripcion(rs.getString("descripcion"));
                proveedor.setTelefono(rs.getString("telefono"));
                proveedor.setDireccion(rs.getString("direccion"));
                //proveedor.setEstado(rs.getInt("estado"));
                lista.add(proveedor);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }
    
    public boolean modificarProveedor(Proveedor proveedor) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE PROVEEDOR SET DESCRIPCION = ?, TELEFONO = ?, DIRECCION = ? WHERE ID_PROVEEDOR = ?");
            pstmt.setString(1,proveedor.getDescripcion());
            pstmt.setString(2,proveedor.getTelefono() );
            pstmt.setString(3,proveedor.getDireccion() );
            pstmt.setLong(4,proveedor.getId_proveedor() );
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }
    
    public boolean eliminarProveedor(Long id) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE PROVEEDOR SET ESTADO = 1 WHERE ID_PROVEEDOR = ?");
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public long buscarProveedorExistente(Proveedor proveedor) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PROVEEDOR FROM PROVEEDOR WHERE DESCRIPCION = ?");
            pstmt.setString(1, proveedor.getDescripcion());
            rs = pstmt.executeQuery();
            while (rs.next()) {              
               id = rs.getLong("id_proveedor");
            }
            conn.desconectar();        
        } catch (SQLException e) {
            e.printStackTrace();
        
        }
        return id;
    }
    
}
