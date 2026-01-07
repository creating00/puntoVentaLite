package provider;

import config.SQLiteConnection;
import java.sql.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import model.Empleado;
import model.Rol;

public class EmpleadoLoginProvider {

    public Empleado login(String usuario, String password) {

        String sql = """
            SELECT 
                E.ID_EMPLEADO,
                E.DNI,
                E.NOMBRE,
                E.TELEFONO,
                E.DIRECCION,
                E.ID_ROL,
                E.ESTADO,
                E.USUARIO,
                R.DESCRIPCION
            FROM EMPLEADO E
            JOIN ROL R ON E.ID_ROL = R.ID_ROL
            WHERE E.USUARIO = ?
              AND E.PASSWORD = ?
              AND E.ESTADO = 0
        """;

        try (
            Connection conn = SQLiteConnection.connect();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, usuario);
            ps.setString(2, sha256(password));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    // 🔹 Rol completo
                    Rol rol = new Rol();
                    rol.setId_rol(rs.getLong("ID_ROL"));
                    rol.setDescripcion(rs.getString("DESCRIPCION"));

                    // 🔹 Empleado
                    Empleado e = new Empleado();
                    e.setId_empleado(rs.getLong("ID_EMPLEADO"));
                    e.setDni(rs.getString("DNI"));
                    e.setNombre(rs.getString("NOMBRE"));
                    e.setTelefono(rs.getString("TELEFONO"));
                    e.setDireccion(rs.getString("DIRECCION"));
                    e.setEstado(rs.getInt("ESTADO"));
                    e.setUsuario(rs.getString("USUARIO"));
                    e.setId_rol(rol);

                    return e;
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }

    // 🔐 MISMO HASH QUE EL ABM
    private String sha256(String base) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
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
