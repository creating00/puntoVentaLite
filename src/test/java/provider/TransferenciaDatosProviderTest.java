package provider;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class TransferenciaDatosProviderTest {

    @TempDir
    Path carpeta;
    private Path actual;
    private Path origen;
    private TransferenciaDatosProvider provider;

    @BeforeEach
    void preparar() throws Exception {
        actual = carpeta.resolve("actual.db");
        origen = carpeta.resolve("origen.db");
        base(actual);
        base(origen);
        provider = new TransferenciaDatosProvider(actual);
        sql(actual, "INSERT INTO RUBRO VALUES (1, 'Ferreteria', 21)",
                "INSERT INTO RUBRO VALUES (7, 'Alimentos', 21)",
                "INSERT INTO PROVEEDOR VALUES (1, 'Proveedor local', '111')",
                "INSERT INTO PRODUCTO (ID_PRODUCTO,CODIGO,DESCRIPCION,STOCKACTUAL,ID_RUBRO,ID_PROVEEDOR) "
                + "VALUES (20,'001','Anterior',9,7,1)",
                "INSERT INTO USUARIO VALUES (1,'local','clave local',1)",
                "INSERT INTO VENTA VALUES (1,20,'Venta local')");
        sql(origen, "INSERT INTO RUBRO VALUES (1, 'Alimentos', 10.5)",
                "INSERT INTO RUBRO VALUES (2, 'Limpieza', 21)",
                "INSERT INTO RUBRO VALUES (3, 'Sin usar', 21)",
                "INSERT INTO PROVEEDOR VALUES (1, 'Proveedor importado', '222')",
                "INSERT INTO PRODUCTO VALUES (1,'001','Actualizado',30,1,1,X'010203')",
                "INSERT INTO PRODUCTO VALUES (2,'002','Nuevo',40,2,1,NULL)",
                "INSERT INTO USUARIO VALUES (5,'remoto','clave remota',5)",
                "INSERT INTO VENTA VALUES (5,1,'Venta importada')");
    }

    @Test
    void actualizaPorCodigoYRemapeaRelacionesSinCambiarVentasNiUsuarios() throws Exception {
        byte[] hash = hash(origen);
        TransferenciaDatosProvider.Resultado r = provider.importarProductos(origen);
        assertEquals(1, r.agregados());
        assertEquals(1, r.actualizados());
        assertTrue(Files.isRegularFile(r.respaldo()));
        assertEquals("Anterior", valor(r.respaldo(), "SELECT DESCRIPCION FROM PRODUCTO WHERE ID_PRODUCTO=20"));
        assertEquals("Actualizado", valor(actual, "SELECT DESCRIPCION FROM PRODUCTO WHERE ID_PRODUCTO=20"));
        assertEquals("30", valor(actual, "SELECT STOCKACTUAL FROM PRODUCTO WHERE CODIGO='001'"));
        assertEquals("7", valor(actual, "SELECT ID_RUBRO FROM PRODUCTO WHERE CODIGO='001'"));
        assertEquals("Alimentos", valor(actual, "SELECT R.DESCRIPCION FROM PRODUCTO P JOIN RUBRO R ON P.ID_RUBRO=R.ID_RUBRO WHERE P.CODIGO='001'"));
        assertEquals("222", valor(actual, "SELECT R.CUIT FROM PRODUCTO P JOIN PROVEEDOR R ON P.ID_PROVEEDOR=R.ID_PROVEEDOR WHERE P.CODIGO='001'"));
        assertEquals("Proveedor local", valor(actual, "SELECT DESCRIPCION FROM PROVEEDOR WHERE ID_PROVEEDOR=1"));
        assertEquals("Limpieza", valor(actual, "SELECT R.DESCRIPCION FROM PRODUCTO P JOIN RUBRO R ON P.ID_RUBRO=R.ID_RUBRO WHERE P.CODIGO='002'"));
        assertEquals("010203", valor(actual, "SELECT HEX(IMAGEN) FROM PRODUCTO WHERE CODIGO='001'"));
        assertEquals("20", valor(actual, "SELECT ID_PRODUCTO FROM VENTA WHERE ID_VENTA=1"));
        assertEquals("local", valor(actual, "SELECT USER FROM USUARIO"));
        assertEquals("0", valor(actual, "SELECT COUNT(*) FROM RUBRO WHERE DESCRIPCION='Sin usar'"));
        assertArrayEquals(hash, hash(origen));
    }

    @Test
    void preservaMarcasYCamposNuevosYExportaSoloCatalogoReferenciado() throws Exception {
        sql(origen, "CREATE TABLE MARCA(ID_MARCA INTEGER PRIMARY KEY, DESCRIPCION TEXT)",
                "INSERT INTO MARCA VALUES(8,'Marca uno'),(9,'No usada')",
                "ALTER TABLE PRODUCTO ADD COLUMN ID_MARCA INTEGER REFERENCES MARCA(ID_MARCA)",
                "ALTER TABLE PRODUCTO ADD COLUMN MODELO TEXT",
                "UPDATE PRODUCTO SET ID_MARCA=8, MODELO='2027'",
                "PRAGMA user_version=12");
        provider.importarProductos(origen);
        assertEquals("Marca uno", valor(actual, "SELECT M.DESCRIPCION FROM PRODUCTO P JOIN MARCA M ON M.ID_MARCA=P.ID_MARCA WHERE P.CODIGO='001'"));
        assertEquals("2027", valor(actual, "SELECT MODELO FROM PRODUCTO WHERE CODIGO='002'"));
        Path exportada = carpeta.resolve("catalogo.db");
        provider.exportarProductos(exportada);
        assertEquals("2", valor(exportada, "SELECT COUNT(*) FROM PRODUCTO"));
        assertEquals("2", valor(exportada, "SELECT COUNT(*) FROM RUBRO"));
        assertEquals("1", valor(exportada, "SELECT COUNT(*) FROM MARCA"));
        assertEquals("1", valor(exportada, "SELECT COUNT(*) FROM PROVEEDOR"));
        assertEquals("0", valor(exportada, "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name IN ('USUARIO','VENTA','CONFIGURACION','CAJA')"));
        assertEquals("010203", valor(exportada, "SELECT HEX(IMAGEN) FROM PRODUCTO WHERE CODIGO='001'"));
        Path destino = carpeta.resolve("otra.db");
        base(destino);
        new TransferenciaDatosProvider(destino).importarProductos(exportada);
        assertEquals("2", valor(destino, "SELECT COUNT(*) FROM PRODUCTO"));
        assertEquals("Marca uno", valor(destino, "SELECT M.DESCRIPCION FROM PRODUCTO P JOIN MARCA M ON M.ID_MARCA=P.ID_MARCA LIMIT 1"));
        assertThrows(SQLException.class, () -> provider.reemplazarCompleta(exportada));
    }

    @Test
    void importaVersionAntiguaConservandoCamposQueNoTraeElOrigen() throws Exception {
        Path vieja = carpeta.resolve("vieja.db");
        sql(vieja, "CREATE TABLE PRODUCTO(ID_PRODUCTO INTEGER PRIMARY KEY, CODIGO TEXT, DESCRIPCION TEXT)",
                "INSERT INTO PRODUCTO VALUES(1,'001','Viejo actualizado'),(2,'003','Viejo nuevo')");
        provider.importarProductos(vieja);
        assertEquals("9", valor(actual, "SELECT STOCKACTUAL FROM PRODUCTO WHERE CODIGO='001'"));
        assertEquals("7", valor(actual, "SELECT ID_RUBRO FROM PRODUCTO WHERE CODIGO='001'"));
        assertEquals("0", valor(actual, "SELECT STOCKACTUAL FROM PRODUCTO WHERE CODIGO='003'"));
        assertEquals("local", valor(actual, "SELECT USER FROM USUARIO"));
    }

    @Test
    void errorDeRelacionRevierteProductosCatalogosYAlteracionesDeEsquema() throws Exception {
        sql(origen, "CREATE TABLE MARCA(ID_MARCA INTEGER PRIMARY KEY, DESCRIPCION TEXT)",
                "ALTER TABLE PRODUCTO ADD COLUMN ID_MARCA INTEGER",
                "UPDATE PRODUCTO SET ID_MARCA=999 WHERE CODIGO='002'");
        SQLException error = assertThrows(SQLException.class, () -> provider.importarProductos(origen));
        assertTrue(error.getMessage().contains("Respaldo"));
        assertEquals("Anterior", valor(actual, "SELECT DESCRIPCION FROM PRODUCTO WHERE CODIGO='001'"));
        assertEquals("1", valor(actual, "SELECT COUNT(*) FROM PRODUCTO"));
        assertEquals("2", valor(actual, "SELECT COUNT(*) FROM RUBRO"));
        assertEquals("0", valor(actual, "SELECT COUNT(*) FROM sqlite_master WHERE name='MARCA'"));
        assertEquals("0", valor(actual, "SELECT COUNT(*) FROM pragma_table_info('PRODUCTO') WHERE name='ID_MARCA'"));
    }

    @Test
    void rechazaCodigosVaciosODuplicadosEnCualquieraDeLasBases() throws Exception {
        sql(origen, "INSERT INTO PRODUCTO(ID_PRODUCTO,CODIGO,DESCRIPCION) VALUES(9,'001','Duplicado')");
        assertThrows(SQLException.class, () -> provider.importarProductos(origen));
        sql(origen, "DELETE FROM PRODUCTO WHERE ID_PRODUCTO=9", "UPDATE PRODUCTO SET CODIGO=' ' WHERE ID_PRODUCTO=2");
        assertThrows(SQLException.class, () -> provider.importarProductos(origen));
        sql(origen, "UPDATE PRODUCTO SET CODIGO='002' WHERE ID_PRODUCTO=2");
        sql(actual, "INSERT INTO PRODUCTO(ID_PRODUCTO,CODIGO,DESCRIPCION) VALUES(99,'001','Duplicado local')");
        assertThrows(SQLException.class, () -> provider.importarProductos(origen));
    }

    @Test
    void reemplazaBaseCompletaConDatosNuevosYRespaldaLaAnterior() throws Exception {
        sql(origen, "ALTER TABLE PRODUCTO ADD COLUMN PRESENTACION TEXT",
                "UPDATE PRODUCTO SET PRESENTACION='Caja'", "PRAGMA user_version=15",
                "CREATE TABLE NUEVA_TABLA(ID INTEGER PRIMARY KEY, VALOR TEXT)",
                "INSERT INTO NUEVA_TABLA VALUES(1,'dato futuro')");
        byte[] hash = hash(origen);
        Path respaldo = provider.reemplazarCompleta(origen);
        assertEquals("remoto", valor(actual, "SELECT USER FROM USUARIO"));
        assertEquals("Venta importada", valor(actual, "SELECT DESCRIPCION FROM VENTA"));
        assertEquals("Caja", valor(actual, "SELECT PRESENTACION FROM PRODUCTO LIMIT 1"));
        assertEquals("dato futuro", valor(actual, "SELECT VALOR FROM NUEVA_TABLA"));
        assertEquals("15", valor(actual, "PRAGMA user_version"));
        assertEquals("local", valor(respaldo, "SELECT USER FROM USUARIO"));
        assertEquals("Venta local", valor(respaldo, "SELECT DESCRIPCION FROM VENTA"));
        assertArrayEquals(hash, hash(origen));
    }

    @Test
    void adaptaCamposAusentesDeVersionViejaEnUnaCopiaAntesDeReemplazar() throws Exception {
        sql(actual, "ALTER TABLE PRODUCTO ADD COLUMN OFERTA INTEGER DEFAULT 0",
                "CREATE TABLE EXTENSION(ID INTEGER PRIMARY KEY, TEXTO TEXT)");
        byte[] hash = hash(origen);
        provider.reemplazarCompleta(origen);
        assertEquals("0", valor(actual, "SELECT OFERTA FROM PRODUCTO LIMIT 1"));
        assertEquals("0", valor(actual, "SELECT COUNT(*) FROM EXTENSION"));
        assertArrayEquals(hash, hash(origen));
    }

    @Test
    void rechazaVersionIncompatibleAntesDeTocarLaBaseActual() throws Exception {
        sql(actual, "ALTER TABLE PRODUCTO ADD COLUMN OBLIGATORIO TEXT NOT NULL DEFAULT 'valor'");
        sql(origen, "DROP TABLE PRODUCTO", "CREATE TABLE PRODUCTO(ID_PRODUCTO TEXT PRIMARY KEY, CODIGO TEXT, DESCRIPCION TEXT)");
        assertThrows(SQLException.class, () -> provider.reemplazarCompleta(origen));
        assertEquals("local", valor(actual, "SELECT USER FROM USUARIO"));
        assertEquals("Anterior", valor(actual, "SELECT DESCRIPCION FROM PRODUCTO"));
    }

    @Test
    void exportaSnapshotCompletoYNoSobrescribeArchivosExistentes() throws Exception {
        Path salida = carpeta.resolve("completa.db");
        provider.exportarCompleta(salida);
        assertEquals("local", valor(salida, "SELECT USER FROM USUARIO"));
        assertEquals("Venta local", valor(salida, "SELECT DESCRIPCION FROM VENTA"));
        assertThrows(java.io.IOException.class, () -> provider.exportarCompleta(salida));
        assertThrows(java.io.IOException.class, () -> provider.exportarProductos(actual));
        assertThrows(java.io.IOException.class, () -> provider.importarProductos(actual));
        assertThrows(java.io.IOException.class, () -> provider.reemplazarCompleta(actual));
    }

    @Test
    void incluyeCambiosPendientesEnWalAlRespaldarYTransferir() throws Exception {
        try (Connection c = conexion(origen); Statement s = c.createStatement()) {
            s.execute("PRAGMA journal_mode=WAL");
            s.execute("PRAGMA wal_autocheckpoint=0");
            s.executeUpdate("INSERT INTO PRODUCTO(ID_PRODUCTO,CODIGO,DESCRIPCION) VALUES(99,'WAL','Solo en WAL')");
            provider.importarProductos(origen);
            assertEquals("Solo en WAL", valor(actual, "SELECT DESCRIPCION FROM PRODUCTO WHERE CODIGO='WAL'"));
        }
    }

    @Test
    void informaVersionYEsquemaYRechazaArchivosInvalidosSinCrearlos() throws Exception {
        sql(origen, "ALTER TABLE PRODUCTO ADD COLUMN NUEVO TEXT", "PRAGMA user_version=7");
        TransferenciaDatosProvider.Analisis a = provider.analizar(origen, false);
        assertEquals(2, a.productos());
        assertEquals(7, a.versionOrigen());
        assertTrue(a.diferencias().stream().anyMatch(x -> x.contains("PRODUCTO.NUEVO")));
        Path falta = carpeta.resolve("no-existe.db");
        assertThrows(java.io.IOException.class, () -> provider.analizar(falta, false));
        assertFalse(Files.exists(falta));
        Path corrupta = carpeta.resolve("corrupta.db");
        Files.writeString(corrupta, "Esto no es SQLite");
        assertThrows(SQLException.class, () -> provider.importarProductos(corrupta));
        assertEquals("Anterior", valor(actual, "SELECT DESCRIPCION FROM PRODUCTO"));
    }

    private void base(Path archivo) throws Exception {
        sql(archivo, "CREATE TABLE RUBRO(ID_RUBRO INTEGER PRIMARY KEY, DESCRIPCION TEXT, IVA REAL)",
                "CREATE TABLE PROVEEDOR(ID_PROVEEDOR INTEGER PRIMARY KEY, DESCRIPCION TEXT, CUIT TEXT)",
                "CREATE TABLE PRODUCTO(ID_PRODUCTO INTEGER PRIMARY KEY AUTOINCREMENT, CODIGO TEXT, DESCRIPCION TEXT, "
                + "STOCKACTUAL INTEGER DEFAULT 0, ID_RUBRO INTEGER REFERENCES RUBRO(ID_RUBRO), "
                + "ID_PROVEEDOR INTEGER REFERENCES PROVEEDOR(ID_PROVEEDOR), IMAGEN BLOB)",
                "CREATE TABLE USUARIO(ID_USUARIO INTEGER PRIMARY KEY, USER TEXT, PASS TEXT, ID_DOCUMENT NUMERIC)",
                "CREATE TABLE VENTA(ID_VENTA INTEGER PRIMARY KEY, ID_PRODUCTO INTEGER, DESCRIPCION TEXT)",
                "CREATE TABLE CAJA(ID_CAJA INTEGER PRIMARY KEY, DESCRIPCION TEXT)");
    }

    private Connection conexion(Path archivo) throws Exception {
        return DriverManager.getConnection("jdbc:sqlite:" + archivo.toAbsolutePath());
    }

    private void sql(Path archivo, String... comandos) throws Exception {
        try (Connection c = conexion(archivo); Statement s = c.createStatement()) {
            for (String comando : comandos) {
                s.execute(comando);
            }
        }
    }

    private String valor(Path archivo, String consulta) throws Exception {
        try (Connection c = conexion(archivo); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(consulta)) {
            assertTrue(rs.next());
            return rs.getString(1);
        }
    }

    private byte[] hash(Path archivo) throws Exception {
        return java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(archivo));
    }
}
