package provider;

import config.PasswordLocal;
import config.SesionEmpleado;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import model.Empleado;
import model.Rol;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class AutenticacionLocalProviderTest {

    @TempDir
    Path directory;
    private String url;
    private AutenticacionLocalProvider provider;

    @BeforeEach
    void preparar() throws Exception {
        SesionEmpleado.cerrar();
        url = "jdbc:sqlite:" + directory.resolve("test.db");
        provider = new AutenticacionLocalProvider(url);
        provider.hayAdministradores();
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE ROL (ID_ROL INTEGER PRIMARY KEY, DESCRIPCION TEXT)");
            s.execute("INSERT INTO ROL VALUES (1, ' Administrador '), (2, 'Cajero'), (3, 'Vendedor')");
            s.execute("CREATE TABLE EMPLEADO (ID_EMPLEADO INTEGER PRIMARY KEY AUTOINCREMENT, DNI TEXT, NOMBRE TEXT, "
                    + "TELEFONO TEXT, DIRECCION TEXT, ID_ROL INTEGER, ESTADO INTEGER DEFAULT 0, USUARIO TEXT, PASSWORD TEXT)");
        }
    }

    @AfterEach
    void cerrarSesion() {
        SesionEmpleado.cerrar();
    }

    @Test
    void registroPublicoOfreceTodosLosRolesExceptoAdministrador() throws Exception {
        assertEquals(java.util.List.of("Cajero", "Vendedor"),
                provider.listarRolesRegistro().stream().map(Rol::getDescripcion).toList());
        for (Rol rol : provider.listarRolesRegistro()) {
            String usuario = "usuario" + rol.getId_rol();
            provider.registrarEmpleado("Nombre", usuario, " clave local ", rol.getId_rol());
            Empleado empleado = new EmpleadoLoginProvider(url).login(usuario, " clave local ");
            assertNotNull(empleado);
            assertEquals(rol.getId_rol(), empleado.getId_rol().getId_rol());
            assertNull(provider.autenticar(usuario, " clave local "));
        }
        assertFalse(provider.hayAdministradores());
        assertEquals(2, cantidad("EMPLEADO"));
        assertNull(new EmpleadoLoginProvider(url).login("usuario2", "clave local"));
        assertNull(new EmpleadoLoginProvider(url).login("' OR 1=1 --", " clave local "));
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT PASSWORD FROM EMPLEADO")) {
            while (rs.next()) {
                assertTrue(PasswordLocal.esHash(rs.getString(1)));
                assertNotEquals(" clave local ", rs.getString(1));
            }
        }
    }

    @Test
    void rechazaAdministradorInclusoInvocandoDirectamenteElRegistroPublico() throws Exception {
        for (long rol : new long[]{1, 0, -1, 999}) {
            assertThrows(IllegalArgumentException.class,
                    () -> provider.registrarEmpleado("Nombre", "intruso", "clave", rol));
        }
        assertThrows(IllegalArgumentException.class,
                () -> provider.registrarEmpleado(" ", "usuario", "clave", 2));
        assertThrows(IllegalArgumentException.class,
                () -> provider.registrarEmpleado("Nombre", " ", "clave", 2));
        assertThrows(IllegalArgumentException.class,
                () -> provider.registrarEmpleado("Nombre", "usuario", " ", 2));
        assertEquals(0, cantidad("EMPLEADO"));
        assertEquals(0, cantidad("USUARIO"));
    }

    @Test
    void exigeSesionDeAdministradorSinExcepcionParaLaPrimeraCuenta() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> provider.registrarAdministrador("admin", "clave"));
        provider.registrarEmpleado("Persona - Administrador", "cajera", "clave", 2);
        Empleado cajera = new EmpleadoLoginProvider(url).login("cajera", "clave");
        SesionEmpleado.setEmpleado(cajera);
        assertThrows(IllegalArgumentException.class, () -> provider.registrarAdministrador("admin", "clave"));
        // Tampoco basta con pasar un objeto con la etiqueta Administrador.
        cajera.getId_rol().setDescripcion("Administrador");
        assertThrows(IllegalArgumentException.class, () -> provider.registrarAdministrador("admin", "clave"));
        assertFalse(provider.hayAdministradores());
    }

    @Test
    void creaAdministradorDesdeSesionInternaYConservaSuAccesoLocal() throws Exception {
        crearAdministradorExistente();
        Empleado admin = provider.autenticar("existente", "clave anterior");
        assertNotNull(admin);
        // El menú utiliza IDs negativos para los administradores.
        admin.setId_empleado(-admin.getId_empleado());
        SesionEmpleado.setEmpleado(admin);
        provider.registrarAdministrador(" nuevo ", " clave nueva ");
        Empleado nuevo = new AutenticacionLocalProvider(url).autenticar("nuevo", " clave nueva ");
        assertNotNull(nuevo);
        assertEquals("Administrador", nuevo.getId_rol().getDescripcion());
        assertTrue(nuevo.getId_empleado() > 987L);
        assertNull(provider.autenticar("nuevo", "incorrecta"));
        assertNull(provider.autenticar("nuevo", "clave nueva"));
        assertEquals(0, cantidad("EMPLEADO"));
        assertEquals(2, cantidad("USUARIO"));
    }

    @Test
    void impideDuplicadosEntreRegistroPublicoYAdministracionInterna() throws Exception {
        crearAdministradorExistente();
        SesionEmpleado.setEmpleado(provider.autenticar("existente", "clave anterior"));
        provider.registrarEmpleado("Persona", "empleado", "clave", 2);
        assertThrows(IllegalArgumentException.class,
                () -> provider.registrarEmpleado("Persona", " empleado ", "otra", 3));
        assertThrows(IllegalArgumentException.class,
                () -> provider.registrarEmpleado("Persona", "existente", "otra", 2));
        assertThrows(IllegalArgumentException.class,
                () -> provider.registrarAdministrador("empleado", "otra"));
        assertThrows(IllegalArgumentException.class,
                () -> provider.registrarAdministrador("existente", "otra"));
        assertEquals(1, cantidad("EMPLEADO"));
        assertEquals(1, cantidad("USUARIO"));
    }

    @Test
    void migraClaveAnteriorConservandoIdentidadParaPermisos() throws Exception {
        crearAdministradorExistente();
        assertNull(provider.autenticar("existente", "incorrecta"));
        assertEquals(987L, provider.autenticar("existente", "clave anterior").getId_empleado().longValue());
        assertNotNull(provider.autenticar("existente", "clave anterior"));
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT PASS FROM USUARIO WHERE USER = 'existente'")) {
            rs.next();
            assertTrue(PasswordLocal.esHash(rs.getString(1)));
        }
    }

    @Test
    void mantieneHashAnteriorDeEmpleadosYRechazaInactivos() throws Exception {
        try (Connection c = DriverManager.getConnection(url);
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO EMPLEADO (NOMBRE, ID_ROL, ESTADO, USUARIO, PASSWORD) VALUES ('Cajera', 2, 0, 'cajera', ?)")) {
            byte[] bytes = java.security.MessageDigest.getInstance("SHA-256")
                    .digest("clave empleado".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            ps.setString(1, java.util.HexFormat.of().formatHex(bytes));
            ps.executeUpdate();
        }
        EmpleadoLoginProvider empleados = new EmpleadoLoginProvider(url);
        assertNotNull(empleados.login("cajera", "clave empleado"));
        assertNull(empleados.login("cajera", "incorrecta"));
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement()) {
            s.executeUpdate("UPDATE EMPLEADO SET ESTADO = 1");
        }
        assertNull(empleados.login("cajera", "clave empleado"));
    }

    @Test
    void informaErrorDeBaseEnLugarDeCredencialesIncorrectas() {
        String invalida = "jdbc:sqlite:" + directory.resolve("inexistente/test.db");
        assertThrows(java.sql.SQLException.class,
                () -> new AutenticacionLocalProvider(invalida).autenticar("admin", "clave"));
        assertThrows(java.sql.SQLException.class,
                () -> new EmpleadoLoginProvider(invalida).login("cajera", "clave"));
    }

    private void crearAdministradorExistente() throws Exception {
        // Fixture de una instalación existente, nunca usa el registro público.
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement()) {
            s.executeUpdate("INSERT INTO USUARIO (USER, PASS, ID_DOCUMENT) VALUES ('existente', 'clave anterior', 987)");
        }
    }

    private int cantidad(String tabla) throws Exception {
        try (Connection c = DriverManager.getConnection(url); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}