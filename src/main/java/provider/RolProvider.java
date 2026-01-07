package provider;

import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import model.Rol;

/**
 *
 * @author acer
 */
public class RolProvider {

    ConexionSqllite conn;

    public RolProvider() {
        conn = new ConexionSqllite();
    }

    public ArrayList<Rol> ListaRol() {
        ArrayList<Rol> lista = new ArrayList<Rol>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Rol rol = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM ROL ORDER BY DESCRIPCION ASC");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                rol = new Rol();
                rol.setId_rol(rs.getLong("id_rol"));
                rol.setDescripcion(rs.getString("descripcion"));
                lista.add(rol);
            }

        } catch (SQLException e) {
        } finally {
            conn.desconectar();
        }
        return lista;
    }
}
