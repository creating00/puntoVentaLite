/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package provider;

import config.ConexionSqllite;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import model.EmpleadoPermiso;
import model.Permiso;

/**
 *
 * @author acer
 */
public class EmpleadoPermisoProvider {

    private ConexionSqllite conn;

    public EmpleadoPermisoProvider() {
        conn = new ConexionSqllite();
    }

    public boolean agregarEmpleadoPermiso(EmpleadoPermiso emp) {
        PreparedStatement pstmt = null;
        try {
            pstmt = conn.connect().prepareStatement("INSERT INTO EMPLEADOPERMISO (ID_EMPLEADO, "
                    + "ID_PERMISO) "
                    + "VALUES(?, ?);");
            pstmt.setLong(1, emp.getId_empleado().getId_empleado());
            pstmt.setLong(2, emp.getId_permiso().getId_permiso());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public EmpleadoPermiso buscarEmpleadoPermiso(Long id) {
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        EmpleadoPermiso ePer = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT * FROM EMPLEADOPERMISO WHERE ID_EMPLEADO = ?");
            pstmt.setLong(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                ePer = new EmpleadoPermiso();
                Permiso permiso = new Permiso();
                permiso.setId_permiso(rs.getLong("ID_PERMISO"));

                ePer.setId_empleadoPermiso(rs.getLong("ID_EMPLEADOPERMISO"));
                ePer.setId_permiso(permiso);
                return ePer;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return ePer;
    }

    public boolean actualizarEmpleadoPermiso(EmpleadoPermiso ePer) {
        PreparedStatement pstmt = null;
        String sql = "UPDATE EMPLEADOPERMISO SET ID_PERMISO = ?"
                + "WHERE ID_EMPLEADOPERMISO = ?";
        try {
            pstmt = conn.connect().prepareStatement(sql);
            pstmt.setLong(1, ePer.getId_permiso().getId_permiso());
            pstmt.setLong(2, ePer.getId_empleadoPermiso());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("El error es: " + e.getMessage());
        } finally {
            conn.desconectar();
        }
        return false;
    }

    public Map<String, Long> ListaPermisoCH(Long idEmp) {
        Map<String, Long> lista = new HashMap<>();
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.connect().prepareStatement("SELECT ID_EMPLEADOPERMISO, PERMISO.CH_ID AS CH "
                    + "FROM EMPLEADOPERMISO LEFT JOIN PERMISO ON EMPLEADOPERMISO.ID_PERMISO = PERMISO.ID_PERMISO "
                    + "WHERE ID_EMPLEADO = ?");
            pstmt.setLong(1, idEmp);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                lista.put(rs.getString("CH"), rs.getLong("ID_EMPLEADOPERMISO"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
        return lista;
    }

    public void eliminarPermisos(Long id) {
        PreparedStatement pstmt = null;

        try {
            pstmt = conn.connect().prepareStatement("DELETE FROM EMPLEADOPERMISO "
                    + "WHERE ID_EMPLEADOPERMISO = ?");
            pstmt.setLong(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.desconectar();
        }
    }
}
