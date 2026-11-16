package config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import provider.AutenticacionLocalProvider;
import provider.EmpleadoLoginProvider;
import provider.TransferenciaDatosProvider;
import static org.junit.jupiter.api.Assertions.*;

class BaseDatosTest {

    @TempDir
    Path home;
    private String homeAnterior;

    @BeforeEach
    void aislarHome() {
        homeAnterior = System.getProperty("user.home");
        System.setProperty("user.home", home.toString());
        BaseDatos.invalidar();
    }

    @AfterEach
    void restaurarHome() {
        System.setProperty("user.home", homeAnterior);
        BaseDatos.invalidar();
    }

    @Test
    void primerInicioCreaCarpetaYBaseLimpiaConAdministradorSolicitado() throws Exception {
        assertFalse(Files.exists(home.resolve("PuntoVenta")));
        Path creada = BaseDatos.inicializar();
        assertEquals(home.resolve("PuntoVenta/puntoVenta.db"), creada);
        assertTrue(Files.isRegularFile(creada));
        assertEquals("2", valor("PRAGMA user_version"));
        assertEquals("1", valor("SELECT COUNT(*) FROM USUARIO"));
        assertEquals("soporte", valor("SELECT USER FROM USUARIO"));
        String hash = valor("SELECT PASS FROM USUARIO");
        assertTrue(PasswordLocal.esHash(hash));
        assertNotEquals("123", hash);
        assertTrue(PasswordLocal.verificar("123", hash));
        assertNotNull(new AutenticacionLocalProvider().autenticar("soporte", "123"));
        assertEquals("3", valor("SELECT COUNT(*) FROM ROL"));
        assertEquals("9", valor("SELECT COUNT(*) FROM PERMISO"));
        for (String tabla : new String[]{"CLIENTE", "PRODUCTO", "PROVEEDOR", "RUBRO", "EMPLEADO", "VENTA", "COMPRA", "CAJA"}) {
            assertEquals("0", valor("SELECT COUNT(*) FROM " + tabla), tabla);
        }
        assertEquals("0", valor("SELECT COUNT(*) FROM CONFIGURACION WHERE CERT IS NOT NULL OR KEY_F IS NOT NULL OR CUIT <> ''"));
        assertEquals("0", valor("SELECT COUNT(*) FROM sqlite_master WHERE name='ESTANTE'"));
    }

    @Test
    void segundoInicioConservaDatosYClaveCambiadaSinRecopiarRecurso() throws Exception {
        BaseDatos.inicializar();
        sql("INSERT INTO PRODUCTO(CODIGO, DESCRIPCION, STOCKACTUAL) VALUES ('TEST','Conservar',42)",
                "INSERT INTO CLIENTE(NOMBRE,DNI) VALUES ('Cliente de prueba','0')");
        try (Connection c = BaseDatos.conectar(); PreparedStatement ps = c.prepareStatement("UPDATE USUARIO SET PASS = ?")) {
            ps.setString(1, PasswordLocal.hash("modificada"));
            ps.executeUpdate();
        }
        byte[] anterior = Files.readAllBytes(BaseDatos.ruta());
        BaseDatos.invalidar();
        BaseDatos.inicializar();
        assertArrayEquals(anterior, Files.readAllBytes(BaseDatos.ruta()));
        assertEquals("42", valor("SELECT STOCKACTUAL FROM PRODUCTO WHERE CODIGO='TEST'"));
        assertEquals("1", valor("SELECT COUNT(*) FROM CLIENTE"));
        assertNull(new AutenticacionLocalProvider().autenticar("soporte", "123"));
        assertNotNull(new AutenticacionLocalProvider().autenticar("soporte", "modificada"));
        sql("DELETE FROM USUARIO");
        BaseDatos.invalidar();
        BaseDatos.inicializar();
        assertEquals("0", valor("SELECT COUNT(*) FROM USUARIO"), "No se repone la cuenta inicial en una base existente");
    }

    @Test
    void todasLasConexionesPredeterminadasCompartenUbicacion() throws Exception {
        BaseDatos.inicializar();
        try (Connection a = new ConexionSqllite().connect(); Connection b = SQLiteConnection.connect()) {
            for (Connection c : new Connection[]{a, b}) {
                try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA database_list")) {
                    rs.next();
                    assertEquals(BaseDatos.ruta(), Path.of(rs.getString("file")));
                }
            }
        }
        sql("INSERT INTO EMPLEADO(NOMBRE,ID_ROL,ESTADO,USUARIO,PASSWORD) VALUES ('Prueba',2,0,'local','"
                + PasswordLocal.hash("clave") + "')");
        assertNotNull(new EmpleadoLoginProvider().login("local", "clave"));
        assertNotNull(new AutenticacionLocalProvider().autenticar("soporte", "123"));
        assertEquals(BaseDatos.ruta(), new TransferenciaDatosProvider().baseActual());
    }

    @Test
    void actualizacionAditivaPreservaFilasCamposPropiosYCredencialesExistentes() throws Exception {
        Files.createDirectories(BaseDatos.ruta().getParent());
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + BaseDatos.ruta()); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE PRODUCTO(ID_PRODUCTO INTEGER PRIMARY KEY AUTOINCREMENT, CODIGO TEXT, DESCRIPCION TEXT, STOCKACTUAL INTEGER, CAMPO_PROPIO TEXT)");
            s.execute("INSERT INTO PRODUCTO VALUES(99,'ANTERIOR','Producto anterior',25,'Dato propio')");
            s.execute("CREATE TABLE USUARIO(ID_USUARIO INTEGER PRIMARY KEY AUTOINCREMENT, USER TEXT, PASS TEXT, ID_DOCUMENT NUMERIC)");
            s.execute("INSERT INTO USUARIO VALUES(8,'existente','clave anterior',8)");
            s.execute("CREATE TABLE PERSONALIZADA(ID INTEGER PRIMARY KEY, TEXTO TEXT)");
            s.execute("INSERT INTO PERSONALIZADA VALUES(1,'Conservar tambien')");
        }
        BaseDatos.inicializar();
        assertEquals("25", valor("SELECT STOCKACTUAL FROM PRODUCTO WHERE ID_PRODUCTO=99"));
        assertEquals("Dato propio", valor("SELECT CAMPO_PROPIO FROM PRODUCTO WHERE ID_PRODUCTO=99"));
        assertEquals("Conservar tambien", valor("SELECT TEXTO FROM PERSONALIZADA"));
        assertEquals("existente", valor("SELECT USER FROM USUARIO"));
        assertEquals("clave anterior", valor("SELECT PASS FROM USUARIO"));
        assertEquals("0", valor("SELECT COUNT(*) FROM USUARIO WHERE USER='soporte'"));
        assertEquals("2", valor("PRAGMA user_version"));
        try (java.util.stream.Stream<Path> respaldos = Files.list(BaseDatos.ruta().getParent().resolve("respaldos"))) {
            Path respaldo = respaldos.findFirst().orElseThrow();
            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + respaldo); Statement s = c.createStatement();
                    ResultSet rs = s.executeQuery("SELECT STOCKACTUAL FROM PRODUCTO WHERE ID_PRODUCTO=99")) {
                assertTrue(rs.next());
                assertEquals(25, rs.getInt(1));
            }
        }
        byte[] actualizada = Files.readAllBytes(BaseDatos.ruta());
        BaseDatos.invalidar();
        BaseDatos.inicializar();
        assertArrayEquals(actualizada, Files.readAllBytes(BaseDatos.ruta()));
    }

    @Test
    void conservaVersionFuturaYColumnasAdicionales() throws Exception {
        BaseDatos.inicializar();
        sql("ALTER TABLE PRODUCTO ADD COLUMN FUTURO TEXT", "INSERT INTO PRODUCTO(CODIGO,FUTURO) VALUES ('F','valor')",
                "PRAGMA user_version=99");
        BaseDatos.invalidar();
        BaseDatos.inicializar();
        assertEquals("99", valor("PRAGMA user_version"));
        assertEquals("valor", valor("SELECT FUTURO FROM PRODUCTO WHERE CODIGO='F'"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ID_ESTANTE", "IDESTANTE", "ID"})
    void conservaEstantesLegadosYVinculosSinImponerClaveDeLaPlantilla(String claveEstante) throws Exception {
        BaseDatos.inicializar();
        sql("CREATE TABLE ESTANTE(" + claveEstante + " INTEGER PRIMARY KEY, DESCRIPCION TEXT, NOTA TEXT)",
                "INSERT INTO ESTANTE VALUES(42,'Estante de prueba','Conservar extra')",
                "ALTER TABLE PRODUCTO ADD COLUMN IDESTANTE INTEGER REFERENCES ESTANTE(" + claveEstante + ")",
                "INSERT INTO PRODUCTO(CODIGO, DESCRIPCION, STOCKACTUAL, IDESTANTE) VALUES ('E-42','Producto de prueba',17,42)",
                "PRAGMA user_version=1");
        String ddl = valor("SELECT sql FROM sqlite_master WHERE name='ESTANTE'");
        String password = valor("SELECT PASS FROM USUARIO WHERE USER='soporte'");
        BaseDatos.invalidar();
        BaseDatos.inicializar();
        assertEquals(ddl, valor("SELECT sql FROM sqlite_master WHERE name='ESTANTE'"));
        assertEquals("Estante de prueba", valor("SELECT E.DESCRIPCION FROM PRODUCTO P JOIN ESTANTE E ON E."
                + claveEstante + "=P.IDESTANTE WHERE P.CODIGO='E-42'"));
        assertEquals("Conservar extra", valor("SELECT NOTA FROM ESTANTE WHERE " + claveEstante + "=42"));
        assertEquals("17", valor("SELECT STOCKACTUAL FROM PRODUCTO WHERE CODIGO='E-42'"));
        assertEquals(password, valor("SELECT PASS FROM USUARIO WHERE USER='soporte'"));
        assertEquals("2", valor("PRAGMA user_version"));
        try (Connection c = BaseDatos.conectar(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA foreign_key_check")) {
            assertFalse(rs.next());
        }
        byte[] actualizada = Files.readAllBytes(BaseDatos.ruta());
        BaseDatos.invalidar();
        BaseDatos.inicializar();
        assertArrayEquals(actualizada, Files.readAllBytes(BaseDatos.ruta()));
    }

    @Test
    void conservaEstanteAuxiliarSinClavePrimaria() throws Exception {
        BaseDatos.inicializar();
        sql("CREATE TABLE ESTANTE(CODIGO TEXT, DESCRIPCION TEXT)",
                "INSERT INTO ESTANTE VALUES('A-1','Dato auxiliar')",
                "PRAGMA user_version=0");
        BaseDatos.invalidar();
        BaseDatos.inicializar();
        assertEquals("Dato auxiliar", valor("SELECT DESCRIPCION FROM ESTANTE WHERE CODIGO='A-1'"));
        assertEquals("0", valor("SELECT COUNT(*) FROM pragma_table_info('ESTANTE') WHERE name='ID'"));
    }

    @Test
    void fallaClaramenteSiNoPuedeCrearCarpetaSinCrearBaseAlternativa() throws Exception {
        Files.writeString(home.resolve("PuntoVenta"), "carpeta bloqueada por archivo");
        BaseDatos.ErrorInicializacion error = assertThrows(BaseDatos.ErrorInicializacion.class, BaseDatos::inicializar);
        assertTrue(error.getMessage().contains(BaseDatos.ruta().toString()));
        assertTrue(error.getMessage().contains("no continuará"));
        assertFalse(Files.exists(BaseDatos.ruta()));
        assertThrows(BaseDatos.ErrorInicializacion.class, () -> new ConexionSqllite().connect());
        assertThrows(BaseDatos.ErrorInicializacion.class, SQLiteConnection::connect);
    }

    @Test
    void noRellenaNiSobrescribeArchivoExistenteVacioOCorrupto() throws Exception {
        Files.createDirectories(BaseDatos.ruta().getParent());
        Files.createFile(BaseDatos.ruta());
        assertThrows(BaseDatos.ErrorInicializacion.class, BaseDatos::inicializar);
        assertEquals(0, Files.size(BaseDatos.ruta()));
        Files.writeString(BaseDatos.ruta(), "archivo no SQLite");
        assertThrows(BaseDatos.ErrorInicializacion.class, BaseDatos::inicializar);
        assertEquals("archivo no SQLite", Files.readString(BaseDatos.ruta()));
    }

    @Test
    void incompatibilidadDeEsquemaNoBorraDatosNiModificaArchivo() throws Exception {
        Files.createDirectories(BaseDatos.ruta().getParent());
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + BaseDatos.ruta()); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE PRODUCTO(ID_PRODUCTO TEXT PRIMARY KEY, CODIGO TEXT, DESCRIPCION TEXT)");
            s.execute("INSERT INTO PRODUCTO VALUES('id-texto','A','Preservar')");
        }
        byte[] anterior = Files.readAllBytes(BaseDatos.ruta());
        BaseDatos.ErrorInicializacion error = assertThrows(BaseDatos.ErrorInicializacion.class, BaseDatos::inicializar);
        assertTrue(error.getMessage().contains("incompatible"));
        assertArrayEquals(anterior, Files.readAllBytes(BaseDatos.ruta()));
    }

    @Test
    void errorDuranteMigracionRevierteTodosLosCambiosDeEstructura() throws Exception {
        Files.createDirectories(BaseDatos.ruta().getParent());
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + BaseDatos.ruta()); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE PERSONAL(ID INTEGER PRIMARY KEY, TEXTO TEXT)");
            s.execute("INSERT INTO PERSONAL VALUES(1,'No perder')");
            s.execute("CREATE VIEW CLIENTE AS SELECT ID, TEXTO FROM PERSONAL");
        }
        assertThrows(BaseDatos.ErrorInicializacion.class, BaseDatos::inicializar);
        // Consultas directas: el arranque fallido debe seguir bloqueando las conexiones de la app.
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + BaseDatos.ruta()); Statement s = c.createStatement()) {
            try (ResultSet rs = s.executeQuery("SELECT TEXTO FROM PERSONAL")) {
                assertTrue(rs.next());
                assertEquals("No perder", rs.getString(1));
            }
            try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name='CAJA'")) {
                rs.next();
                assertEquals(0, rs.getInt(1));
            }
        }
    }

    private void sql(String... comandos) throws Exception {
        try (Connection c = BaseDatos.conectar(); Statement s = c.createStatement()) {
            for (String comando : comandos) {
                s.execute(comando);
            }
        }
    }

    private String valor(String consulta) throws Exception {
        try (Connection c = BaseDatos.conectar(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(consulta)) {
            assertTrue(rs.next());
            return rs.getString(1);
        }
    }
}
