package provider;

import config.PasswordLocal;
import config.SesionEmpleado;
import config.BaseDatos;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Empleado;
import model.Rol;

/** Acceso local y registro separado de empleados y administradores. */
public class AutenticacionLocalProvider {

    private final String jdbcUrl;

    public AutenticacionLocalProvider() {
        this(null);
    }

    public AutenticacionLocalProvider(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    private Connection conectar() throws SQLException {
        if (jdbcUrl == null) {
            return BaseDatos.conectar();
        }
        Connection c = DriverManager.getConnection(jdbcUrl);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA busy_timeout = 5000");
            s.execute("CREATE TABLE IF NOT EXISTS USUARIO (ID_USUARIO INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "USER TEXT, PASS TEXT, ID_DOCUMENT NUMERIC)");
        } catch (SQLException ex) {
            c.close();
            throw ex;
        }
        return c;
    }

    public boolean hayAdministradores() throws SQLException {
        try (Connection c = conectar(); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT 1 FROM USUARIO LIMIT 1")) {
            return rs.next();
        }
    }

    public Empleado autenticar(String usuario, String password) throws SQLException {
        if (usuario == null || usuario.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        try (Connection c = conectar()) {
            return autenticar(c, usuario.trim(), password);
        }
    }

    private Empleado autenticar(Connection c, String usuario, String password) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT ID_USUARIO, USER, PASS, ID_DOCUMENT FROM USUARIO WHERE USER = ?")) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String stored = rs.getString("PASS");
                    if (!PasswordLocal.verificar(password, stored)) {
                        continue;
                    }
                    long id = rs.getLong("ID_DOCUMENT");
                    if (id <= 0) {
                        id = rs.getLong("ID_USUARIO");
                    }
                    try (PreparedStatement update = c.prepareStatement(
                            "UPDATE USUARIO SET PASS = ?, ID_DOCUMENT = ? WHERE ID_USUARIO = ?")) {
                        update.setString(1, PasswordLocal.esHash(stored) ? stored : PasswordLocal.hash(password));
                        update.setLong(2, id);
                        update.setLong(3, rs.getLong("ID_USUARIO"));
                        update.executeUpdate();
                    }
                    Rol rol = new Rol();
                    rol.setDescripcion("Administrador");
                    Empleado empleado = new Empleado();
                    empleado.setId_empleado(id);
                    empleado.setUsuario(rs.getString("USER"));
                    empleado.setNombre(rs.getString("USER") + " - Administrador");
                    empleado.setId_rol(rol);
                    return empleado;
                }
            }
        }
        return null;
    }

    public List<Rol> listarRolesRegistro() throws SQLException {
        List<Rol> roles = new ArrayList<>();
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(
                "SELECT ID_ROL, DESCRIPCION FROM ROL WHERE ID_ROL > 0 "
                + "AND LOWER(TRIM(DESCRIPCION)) <> 'administrador' "
                + "AND TRIM(DESCRIPCION) <> '' ORDER BY DESCRIPCION"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Rol rol = new Rol();
                rol.setId_rol(rs.getLong(1));
                rol.setDescripcion(rs.getString(2));
                roles.add(rol);
            }
        }
        return roles;
    }

    public void registrarEmpleado(String nombre, String usuario, String password, long idRol) throws SQLException {
        validarCredenciales(usuario, password);
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Ingrese su nombre.");
        }
        String hash = PasswordLocal.hash(password);
        try (Connection c = conectar()) {
            c.setAutoCommit(false);
            try {
                try (Statement s = c.createStatement()) {
                    s.executeUpdate("UPDATE EMPLEADO SET ID_EMPLEADO = ID_EMPLEADO WHERE 0");
                }
                try (PreparedStatement ps = c.prepareStatement("SELECT DESCRIPCION FROM ROL WHERE ID_ROL = ?")) {
                    ps.setLong(1, idRol);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (idRol <= 0 || !rs.next() || rs.getString(1) == null || rs.getString(1).isBlank()
                                || "Administrador".equalsIgnoreCase(rs.getString(1).trim())) {
                            throw new IllegalArgumentException("Seleccione un rol distinto de Administrador.");
                        }
                    }
                }
                validarUsuarioDisponible(c, usuario.trim());
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO EMPLEADO (DNI, NOMBRE, TELEFONO, DIRECCION, ID_ROL, ESTADO, USUARIO, PASSWORD) "
                        + "VALUES ('', ?, '', '', ?, 0, ?, ?)")) {
                    ps.setString(1, nombre.trim());
                    ps.setLong(2, idRol);
                    ps.setString(3, usuario.trim());
                    ps.setString(4, hash);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    public void registrarAdministrador(String usuario, String password) throws SQLException {
        Empleado sesion = SesionEmpleado.getEmpleado();
        if (sesion == null || sesion.getId_empleado() == null || sesion.getUsuario() == null || sesion.getId_rol() == null
                || !"Administrador".equalsIgnoreCase(sesion.getId_rol().getDescripcion())) {
            throw new IllegalArgumentException("Solo un administrador con sesión iniciada puede registrar administradores.");
        }
        validarCredenciales(usuario, password);
        String hash = PasswordLocal.hash(password);
        try (Connection c = conectar()) {
            c.setAutoCommit(false);
            try {
                try (Statement s = c.createStatement()) {
                    s.executeUpdate("UPDATE USUARIO SET ID_USUARIO = ID_USUARIO WHERE 0");
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM USUARIO WHERE USER = ? AND ID_DOCUMENT = ?")) {
                    ps.setString(1, sesion.getUsuario());
                    ps.setLong(2, Math.abs(sesion.getId_empleado()));
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("La sesión no corresponde a un administrador local.");
                        }
                    }
                }
                validarUsuarioDisponible(c, usuario.trim());
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO USUARIO (USER, PASS, ID_DOCUMENT) "
                        + "SELECT ?, ?, COALESCE(MAX(MAX(COALESCE(ID_DOCUMENT, 0), ID_USUARIO)), 0) + 1 FROM USUARIO")) {
                    ps.setString(1, usuario.trim());
                    ps.setString(2, hash);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    private void validarCredenciales(String usuario, String password) {
        if (usuario == null || usuario.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Ingrese usuario y contraseña.");
        }
    }

    private void validarUsuarioDisponible(Connection c, String usuario) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM USUARIO WHERE USER = ? UNION ALL SELECT 1 FROM EMPLEADO WHERE USUARIO = ?")) {
            ps.setString(1, usuario);
            ps.setString(2, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalArgumentException("El nombre de usuario ya está registrado.");
                }
            }
        }
    }
}
