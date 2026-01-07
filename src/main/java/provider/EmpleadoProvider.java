package provider;

import config.ConexionSqllite;
import java.sql.*;
import java.security.MessageDigest;
import java.util.ArrayList;
import model.Empleado;
import model.Rol;

public class EmpleadoProvider {

    private ConexionSqllite conn;

    public EmpleadoProvider() {
        conn = new ConexionSqllite();
    }

    /* =========================
       AGREGAR EMPLEADO
       ========================= */
    public boolean agregarEmpleado(Empleado emp) {

        String sql = """
            INSERT INTO EMPLEADO
            (DNI, NOMBRE, TELEFONO, DIRECCION, ID_ROL, USUARIO, PASSWORD)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        PreparedStatement ps = null;
        try {
            ps = conn.connect().prepareStatement(sql);

            ps.setString(1, emp.getDni());
            ps.setString(2, emp.getNombre());
            ps.setString(3, emp.getTelefono());
            ps.setString(4, emp.getDireccion());
            ps.setLong(5, emp.getId_rol().getId_rol());
            ps.setString(6, emp.getUsuario());
            ps.setString(7, sha256(emp.getPassword())); // 🔐 HASH

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            cerrar(ps);
        }
    }

    /* =========================
       RECUPERAR ÚLTIMO ID
       ========================= */
    public Long recuperarIdInsert() {

        String sql = "SELECT ID_EMPLEADO FROM EMPLEADO ORDER BY ID_EMPLEADO DESC LIMIT 1";

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            ps = conn.connect().prepareStatement(sql);
            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getLong("ID_EMPLEADO");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            cerrar(rs, ps);
        }
        return null;
    }

    /* =========================
       LISTAR EMPLEADOS
       ========================= */
    public ArrayList<Empleado> ListaEmpleado() {

        ArrayList<Empleado> lista = new ArrayList<>();

        String sql = """
            SELECT 
                E.ID_EMPLEADO,
                E.DNI,
                E.NOMBRE,
                E.ID_ROL,
                R.DESCRIPCION
            FROM EMPLEADO E
            LEFT JOIN ROL R ON E.ID_ROL = R.ID_ROL
            WHERE E.ESTADO = 0
        """;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            ps = conn.connect().prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {

                Rol rol = new Rol();
                rol.setId_rol(rs.getLong("ID_ROL"));
                rol.setDescripcion(rs.getString("DESCRIPCION"));

                Empleado emp = new Empleado();
                emp.setId_empleado(rs.getLong("ID_EMPLEADO"));
                emp.setDni(rs.getString("DNI"));
                emp.setNombre(rs.getString("NOMBRE"));
                emp.setId_rol(rol);

                lista.add(emp);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            cerrar(rs, ps);
        }

        return lista;
    }

    /* =========================
       BAJA LÓGICA
       ========================= */
    public boolean eliminarEmpleado(Long idEmpleado) {

        String sql = "UPDATE EMPLEADO SET ESTADO = 1 WHERE ID_EMPLEADO = ?";

        PreparedStatement ps = null;

        try {
            ps = conn.connect().prepareStatement(sql);
            ps.setLong(1, idEmpleado);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            cerrar(ps);
        }
    }

    /* =========================
       ACTUALIZAR EMPLEADO
       ========================= */
    public boolean actualizarEmpleado(Empleado emp) {

        String sql = """
            UPDATE EMPLEADO SET
                DNI = ?,
                NOMBRE = ?,
                TELEFONO = ?,
                DIRECCION = ?,
                ID_ROL = ?,
                USUARIO = ?,
                PASSWORD = ?
            WHERE ID_EMPLEADO = ? AND ESTADO = 0
        """;

        PreparedStatement ps = null;

        try {
            ps = conn.connect().prepareStatement(sql);

            ps.setString(1, emp.getDni());
            ps.setString(2, emp.getNombre());
            ps.setString(3, emp.getTelefono());
            ps.setString(4, emp.getDireccion());
            ps.setLong(5, emp.getId_rol().getId_rol());
            ps.setString(6, emp.getUsuario());
            ps.setString(7, sha256(emp.getPassword())); // 🔐 HASH
            ps.setLong(8, emp.getId_empleado());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            cerrar(ps);
        }
    }

    /* =========================
       BUSCAR EMPLEADO
       ========================= */
    public Empleado buscarEmpleado(Long id) {

        String sql = "SELECT * FROM EMPLEADO WHERE ID_EMPLEADO = ?";

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            ps = conn.connect().prepareStatement(sql);
            ps.setLong(1, id);
            rs = ps.executeQuery();

            if (rs.next()) {

                Rol rol = new Rol();
                rol.setId_rol(rs.getLong("ID_ROL"));

                Empleado emp = new Empleado();
                emp.setId_empleado(rs.getLong("ID_EMPLEADO"));
                emp.setDni(rs.getString("DNI"));
                emp.setNombre(rs.getString("NOMBRE"));
                emp.setTelefono(rs.getString("TELEFONO"));
                emp.setDireccion(rs.getString("DIRECCION"));
                emp.setUsuario(rs.getString("USUARIO"));
                emp.setId_rol(rol);

                return emp;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            cerrar(rs, ps);
        }

        return null;
    }

    /* =========================
       UTILIDADES
       ========================= */
    private void cerrar(AutoCloseable... recursos) {
        for (AutoCloseable r : recursos) {
            try {
                if (r != null) r.close();
            } catch (Exception ignored) {
            }
        }
    }

    private String sha256(String base) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
