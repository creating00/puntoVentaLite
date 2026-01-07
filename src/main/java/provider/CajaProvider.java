package provider;

import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import model.Caja;

/**
 *
 * @author Kevin
 */
public class CajaProvider {

    private ConexionSqllite conn;

    public CajaProvider() {
        conn = new ConexionSqllite();
    }

    public boolean agregarProducto(Caja caja) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO CAJA (DESCRIPCION, "
                    + "FECHAABIERTA, IMPORTE) "
                    + "VALUES(?, ?, ?);");
            pstmt.setString(1, caja.getDescripcion());
            pstmt.setString(2, caja.getFechaabierta());
            pstmt.setDouble(3, caja.getImporte());

            pstmt.executeUpdate();
            conn.desconectar();
            return true;
        } catch (SQLException e) {
        }
        return false;
    }

    public ArrayList<Caja> ListaCaja() {
        ArrayList<Caja> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_CAJA, DESCRIPCION,IMPORTE, FECHAABIERTA "
                    + "FROM CAJA "
                    + "WHERE ESTADO = 0");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Caja caja = new Caja();
                caja.setId_caja(rs.getLong("id_caja"));
                caja.setDescripcion(rs.getString("descripcion"));
                caja.setImporte(rs.getDouble("importe"));
                caja.setFechaabierta(rs.getString("fechaabierta"));
                lista.add(caja);
            }
            if (lista.isEmpty()) {
                System.out.println("Si");
            }
            return lista;
        } catch (SQLException e) {
        } finally {
            conn.desconectar();
        }
        return lista;

    }

    public ArrayList<Caja> ListaCajaAbierta() {
        ArrayList<Caja> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_CAJA, DESCRIPCION,IMPORTE, FECHAABIERTA "
                    + "FROM CAJA "
                    + "WHERE ESTADO = 0 AND FECHACERRADA IS NULL");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Caja caja = new Caja();
                caja.setId_caja(rs.getLong("id_caja"));
                caja.setDescripcion(rs.getString("descripcion"));
                lista.add(caja);
            }
            return lista;
        } catch (SQLException e) {
        } finally {
            conn.desconectar();
        }
        return lista;

    }

    public boolean eliminarCaja(Long caja) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE CAJA SET ESTADO = 1 WHERE ID_CAJA = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setLong(1, caja);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        } finally {
            conn.desconectar();
        }
    }

    public boolean actualizarCajaAbierta(Caja prod) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE CAJA SET DESCRIPCION = ?, "
                + "IMPORTE = ? "
                + "WHERE ID_CAJA = ? AND ESTADO = 0";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setString(1, prod.getDescripcion());
            pstmt.setDouble(2, prod.getImporte());
            pstmt.setLong(3, prod.getId_caja());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public Caja buscarCajaAbierta(Long id) {

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Caja caja = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_CAJA, DESCRIPCION,IMPORTE, FECHAABIERTA "
                    + "FROM CAJA "
                    + "WHERE ESTADO = 0 AND ID_CAJA = ?");
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                caja = new Caja();
                caja.setId_caja(rs.getLong("id_caja"));
                caja.setDescripcion(rs.getString("descripcion"));
                caja.setImporte(rs.getDouble("importe"));
                caja.setFechaabierta(rs.getString("fechaabierta"));
            }

            return caja;
        } catch (SQLException e) {
        } finally {
            conn.desconectar();
        }
        return null;

    }
    
    public boolean cerrarCaja(Caja caja) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE CAJA SET IMPORTE = ?, DEBITO = ?, CREDITO = ?, SALIDAEFECTIVO = ?, SALIDADEBITO = ?,SALIDACREDITO = ?,FECHACERRADA = ?, ESTADO = 1 "
                + " WHERE ID_CAJA = ? AND ESTADO = 0";
        try {
            pstmt = conn.connect().prepareStatement(sql);           
            pstmt.setDouble(1, caja.getImporte());
            pstmt.setDouble(2, caja.getDebito());
            pstmt.setDouble(3, caja.getCredito());
            pstmt.setDouble(4, caja.getSalidaefectivo());
            pstmt.setDouble(5, caja.getSalidaDebito());
            pstmt.setDouble(6, caja.getSalidaCredito());
            pstmt.setString(7, caja.getFechacerrada());
            pstmt.setLong(8, caja.getId_caja());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        }
        return false;
    }
    
    public ArrayList<Caja> buscarDatosCaja(Caja caja)throws SQLException {
        ArrayList<Caja> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT sum(VENTA.IMPORTE)'IV', SUM(VENTA.IMPORTEDEBITO)'IDV', SUM(VENTA.IMPORTEDEBITO)'ICV'," +
"SUM(COMPRA.IMPORTE)'IC',SUM(COMPRA.DEBITO)'IDC', SUM(COMPRA.CREDITO)'ICC' FROM CAJA " +
"INNER JOIN VENTA ON CAJA.ID_CAJA = VENTA.ID_CAJA " +
"LEFT JOIN COMPRA ON CAJA.ID_CAJA = COMPRA.ID_CAJA WHERE CAJA.ID_CAJA = ?");
            pstmt.setLong(1, caja.getId_caja());
            rs = pstmt.executeQuery();
            while (rs.next()) {                          
                caja.setImporte(rs.getDouble("IV"));
                caja.setDebito(rs.getDouble("IDV"));
                caja.setCredito(rs.getDouble("ICV"));
                caja.setSalidaefectivo(rs.getDouble("IC"));
                caja.setSalidaDebito(rs.getDouble("IDC"));
                caja.setSalidaCredito(rs.getDouble("ICC"));
                lista.add(caja);
            }

            return lista;
        } catch (SQLException e) {
            e.printStackTrace();
        } 
        return lista;

    }
    public ArrayList<Caja> mostrarCajasCerradas() {
        ArrayList<Caja> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM CAJA WHERE ESTADO = 1");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Caja caja = new Caja();
                caja.setId_caja(rs.getLong("id_caja"));
                caja.setDescripcion(rs.getString("descripcion"));
                caja.setFechacerrada(rs.getString("fechaCerrada"));
                caja.setImporte(rs.getDouble("importe"));
                caja.setDebito(rs.getDouble("debito"));
                caja.setCredito(rs.getDouble("credito"));
                caja.setSalidaefectivo(rs.getDouble("SalidaEfectivo"));
                caja.setSalidaDebito(rs.getDouble("salidaDebito"));
                caja.setSalidaCredito(rs.getDouble("salidaCredito"));
                lista.add(caja);
            }
            if (lista.isEmpty()) {
                System.out.println("Si");
            }
            return lista;
        } catch (SQLException e) {
        } finally {
            conn.desconectar();
        }
        return lista;

    }
    
    public ArrayList<Caja> mostrarCajasCerradasID(Long id) {
        ArrayList<Caja> lista = new ArrayList<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM CAJA WHERE ID_CAJA = ? AND ESTADO = 1");
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Caja caja = new Caja();
                caja.setId_caja(rs.getLong("id_caja"));
                caja.setDescripcion(rs.getString("descripcion"));
                caja.setFechacerrada(rs.getString("fechaCerrada"));
                caja.setImporte(rs.getDouble("importe"));
                caja.setDebito(rs.getDouble("debito"));
                caja.setCredito(rs.getDouble("credito"));
                caja.setSalidaefectivo(rs.getDouble("SalidaEfectivo"));
                caja.setSalidaDebito(rs.getDouble("salidaDebito"));
                caja.setSalidaCredito(rs.getDouble("salidaCredito"));             
                lista.add(caja);
            }
            if (lista.isEmpty()) {
                System.out.println("Si");
            }
            return lista;
        } catch (SQLException e) {
        } finally {
            conn.desconectar();
        }
        return lista;

    }
}
