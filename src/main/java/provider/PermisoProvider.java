package provider;

import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Permiso;

/**
 *
 * @author Kevin
 */
public class PermisoProvider {

    ConexionSqllite conn;

    public PermisoProvider() {
        conn = new ConexionSqllite();
    }

    public ArrayList<Permiso> ListaPermiso() {
        ArrayList<Permiso> lista = new ArrayList<Permiso>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Permiso permiso = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM PERMISO");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                permiso = new Permiso();
                permiso.setId_permiso(rs.getLong("ID_PERMISO"));
                permiso.setFuncion(rs.getString("FUNCION"));
                lista.add(permiso);
            }

        } catch (SQLException e) {
        } finally {
            conn.desconectar();
        }
        return lista;
    }
    
    public Long recuperarIdPermiso(String ch_id) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_PERMISO FROM PERMISO WHERE CH_ID = ?");
            pstmt.setString(1, ch_id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getLong("ID_PERMISO");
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
