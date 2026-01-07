/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.CommonMethods;
import config.ConexionSqllite;
import java.sql.Blob;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import model.Configuracion;

/**
 *
 * @author jonat
 */
public class ConfiguracionProvider {

    ConexionSqllite conn;

    public ConfiguracionProvider() {
        conn = new ConexionSqllite();
    }

    public boolean modificarConfig(Configuracion config) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("UPDATE CONFIGURACION SET "
                    + "NOMBRENEGOCIO = ?, "
                    + "CUIT = ?, "
                    + "TELEFONO = ?, "
                    + "DIRECCION = ?, "
                    + "PTOVENTA = ?, "
                    + "CERT = ?, "
                    + "KEY_F = ? "
                    + "WHERE ID_CONFIGURACION = ?");
            pstmt.setString(1, config.getNombreNegocio());
            pstmt.setString(2, config.getCuit());
            pstmt.setString(3, config.getTelefono());
            pstmt.setString(4, config.getDireccion());
            pstmt.setString(5, config.getPtoVenta());
            pstmt.setBytes(6, CommonMethods.convertBlobToBytes(config.getCert()));
            pstmt.setBytes(7, CommonMethods.convertBlobToBytes(config.getKey()));
            pstmt.setLong(8, config.getId_configuracion());
            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }

    public ArrayList<Configuracion> ListaConfig() {
        ArrayList<Configuracion> lista = new ArrayList<Configuracion>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM CONFIGURACION");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Configuracion configuracion = new Configuracion();
                configuracion.setId_configuracion(rs.getLong("id_configuracion"));
                configuracion.setNombreNegocio(rs.getString("nombreNegocio"));
                configuracion.setCuit(rs.getString("cuit"));
                configuracion.setTelefono(rs.getString("telefono"));
                configuracion.setDireccion(rs.getString("direccion"));
                configuracion.setPtoVenta(rs.getString("ptoventa"));

                if (rs.getBytes("cert") != null) {
                    byte[] byt = rs.getBytes("cert");
                    Blob blob = new javax.sql.rowset.serial.SerialBlob(byt);
                    configuracion.setCert(blob);
                }
                if (rs.getBytes("key_f") != null) {
                    byte[] byt = rs.getBytes("key_f");
                    Blob blob = new javax.sql.rowset.serial.SerialBlob(byt);
                    configuracion.setKey(blob);
                }
                //configuracion.setCert(rs.getBlob("cert"));
                //configuracion.setKey(rs.getBlob("key"));
                lista.add(configuracion);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;

    }

    public Configuracion Config() {

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Configuracion configuracion = new Configuracion();
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM CONFIGURACION");
            rs = pstmt.executeQuery();
            while (rs.next()) {

                configuracion.setId_configuracion(rs.getLong("id_configuracion"));
                configuracion.setNombreNegocio(rs.getString("nombreNegocio"));
                configuracion.setCuit(rs.getString("cuit"));
                configuracion.setTelefono(rs.getString("telefono"));
                configuracion.setDireccion(rs.getString("direccion"));
                configuracion.setCert(CommonMethods.convertBytesToBlob(rs.getBytes("cert")));
                configuracion.setKey(CommonMethods.convertBytesToBlob(rs.getBytes("key_f")));
                configuracion.setPtoVenta(rs.getString("ptoventa"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return configuracion;

    }
}
