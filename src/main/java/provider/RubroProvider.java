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
import model.Rubro;

/**
 *
 * @author jonat
 */
public class RubroProvider {
    ConexionSqllite conn;

    public RubroProvider() {
        conn = new ConexionSqllite();
    }
    
    public void agregarRubro(Rubro rubro) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO RUBRO VALUES(NULL,?,?,?)");
            pstmt.setString(1, rubro.getDescripcion());
            pstmt.setDouble(2, rubro.getIva());
            pstmt.setInt(3, rubro.getEstado());          
            pstmt.executeUpdate();
            conn.desconectar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public ArrayList<Rubro> ListaRubro() {
        ArrayList<Rubro> lista = new ArrayList<Rubro>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM RUBRO WHERE ESTADO = 0");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Rubro rubro = new Rubro();
                rubro.setId_rubro(rs.getLong("id_rubro"));
                rubro.setDescripcion(rs.getString("descripcion"));
                rubro.setIva(rs.getDouble("iva"));              
                lista.add(rubro);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }
    
    public boolean modificarRubro(Rubro rubro) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE RUBRO SET DESCRIPCION = ?, IVA = ? WHERE ID_RUBRO = ?");
            pstmt.setString(1,rubro.getDescripcion());
            pstmt.setDouble(2,rubro.getIva());           
            pstmt.setLong(3,rubro.getId_rubro());
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean eliminarRubro(Long id) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE RUBRO SET ESTADO = 1 WHERE ID_RUBRO = ?");
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public long buscarRubroExistente(Rubro rubro) throws SQLException {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        long id = 0;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_RUBRO FROM RUBRO WHERE DESCRIPCION = ?");
            pstmt.setString(1, rubro.getDescripcion());
            rs = pstmt.executeQuery();
            while (rs.next()) {              
               id = rs.getLong("id_rubro");
            }
            conn.desconectar();        
        } catch (SQLException e) {
            e.printStackTrace();
        
        }
        return id;
    }
}
