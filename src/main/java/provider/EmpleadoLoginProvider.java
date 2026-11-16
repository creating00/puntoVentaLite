package provider;

import java.sql.*;
import config.PasswordLocal;
import config.BaseDatos;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import model.Empleado;
import model.Rol;

public class EmpleadoLoginProvider {

    private final String jdbcUrl;

    public EmpleadoLoginProvider() {
        this(null);
    }

    EmpleadoLoginProvider(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public Empleado login(String usuario, String password) throws SQLException {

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
                E.PASSWORD,
                R.DESCRIPCION
            FROM EMPLEADO E
            JOIN ROL R ON E.ID_ROL = R.ID_ROL
            WHERE E.USUARIO = ?
              AND E.ESTADO = 0
        """;

        try (
            Connection conn = jdbcUrl == null ? BaseDatos.conectar() : DriverManager.getConnection(jdbcUrl);
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, usuario);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String stored = rs.getString("PASSWORD");
                    boolean valida = PasswordLocal.esHash(stored)
                            ? PasswordLocal.verificar(password, stored)
                            : java.util.Objects.equals(sha256(password), stored);
                    if (!valida) {
                        continue;
                    }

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
