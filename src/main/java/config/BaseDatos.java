package config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Única ubicación y preparación de la base de la aplicación instalada. */
public final class BaseDatos {

    private static final String RECURSO = "/db/puntoVenta.db";
    private static Path preparada;

    private record Columna(String nombre, String tipo, boolean obligatoria, String defecto, int pk) {
    }

    private record Tabla(String nombre, String ddl, Map<String, Columna> columnas) {
    }

    public static final class ErrorInicializacion extends IllegalStateException {
        private ErrorInicializacion(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }

    private BaseDatos() {
    }

    public static Path ruta() {
        return Paths.get(System.getProperty("user.home"), "PuntoVenta", "puntoVenta.db")
                .toAbsolutePath().normalize();
    }

    public static synchronized void invalidar() {
        preparada = null;
    }

    public static synchronized Path inicializar() {
        Path destino = ruta();
        if (destino.equals(preparada) && Files.isRegularFile(destino)) {
            return destino;
        }
        Path temporal = null;
        try {
            Files.createDirectories(destino.getParent());
            temporal = Files.createTempFile(destino.getParent(), ".base-inicial-", ".db");
            try (InputStream recurso = BaseDatos.class.getResourceAsStream(RECURSO)) {
                if (recurso == null) {
                    throw new IOException("El programa no incluye el recurso " + RECURSO + ". Reinstale la aplicación.");
                }
                Files.copy(recurso, temporal, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            verificarArchivo(temporal);
            try (Connection plantilla = abrir(temporal, true)) {
                integridad(plantilla);
                if (!esquema(plantilla).containsKey("USUARIO") || version(plantilla) < 1) {
                    throw new IOException("La base inicial incluida no tiene un esquema válido.");
                }
            }
            if (!Files.exists(destino)) {
                try {
                    // Sin REPLACE_EXISTING: otro primer inicio nunca puede sobrescribir una base publicada.
                    Files.move(temporal, destino);
                    preparada = destino;
                    return destino;
                } catch (FileAlreadyExistsException ex) {
                    // Otro proceso publicó su copia. Validarla y conservarla.
                }
            }
            verificarArchivo(destino);
            try (Connection existente = abrir(destino, false); Connection plantilla = abrir(temporal, true)) {
                integridad(existente);
                actualizarEsquema(existente, plantilla, destino);
            }
            preparada = destino;
            return destino;
        } catch (IOException | SQLException | SecurityException ex) {
            throw new ErrorInicializacion("No se pudo preparar la base SQLite en:\n" + destino
                    + "\n" + ex.getMessage() + "\nLa aplicación no continuará con una base vacía.", ex);
        } finally {
            if (temporal != null) {
                try {
                    Files.deleteIfExists(temporal);
                } catch (IOException ex) {
                    java.util.logging.Logger.getLogger(BaseDatos.class.getName())
                            .log(java.util.logging.Level.FINE, "No se pudo retirar la copia temporal", ex);
                }
            }
        }
    }

    public static Connection conectar() throws SQLException {
        // mode=rw impide que JDBC cree una base vacía si el archivo desaparece.
        return abrir(inicializar(), false);
    }

    private static Connection abrir(Path archivo, boolean lectura) throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + archivo.toUri()
                + (lectura ? "?mode=ro" : "?mode=rw"));
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA busy_timeout = 5000");
            s.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException ex) {
            c.close();
            throw ex;
        }
        return c;
    }

    private static void verificarArchivo(Path archivo) throws IOException {
        byte[] firma;
        try (InputStream in = Files.newInputStream(archivo)) {
            firma = in.readNBytes(16);
        }
        if (!java.util.Arrays.equals(firma, "SQLite format 3\0".getBytes(StandardCharsets.US_ASCII))) {
            throw new IOException("El archivo " + archivo + " está vacío o no es una base SQLite válida. No se sobrescribió.");
        }
    }

    private static void integridad(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA quick_check")) {
            if (!rs.next() || !"ok".equalsIgnoreCase(rs.getString(1))) {
                throw new SQLException("La base no supera la comprobación de integridad.");
            }
        }
    }

    private static int version(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA user_version")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static Map<String, Tabla> esquema(Connection c) throws SQLException {
        Map<String, Tabla> tablas = new LinkedHashMap<>();
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(
                "SELECT name, sql FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' ORDER BY name")) {
            while (rs.next()) {
                String nombre = rs.getString(1);
                Map<String, Columna> columnas = new LinkedHashMap<>();
                try (Statement p = c.createStatement(); ResultSet cs = p.executeQuery("PRAGMA table_info(" + q(nombre) + ")")) {
                    while (cs.next()) {
                        Columna col = new Columna(cs.getString("name"), cs.getString("type"),
                                cs.getBoolean("notnull"), cs.getString("dflt_value"), cs.getInt("pk"));
                        columnas.put(clave(col.nombre()), col);
                    }
                }
                tablas.put(clave(nombre), new Tabla(nombre, rs.getString(2), columnas));
            }
        }
        return tablas;
    }

    private static void actualizarEsquema(Connection existente, Connection plantilla, Path ruta) throws SQLException, IOException {
        Map<String, Tabla> actuales = esquema(existente);
        List<String> cambios = new ArrayList<>();
        for (Tabla tabla : esquema(plantilla).values()) {
            Tabla previa = actuales.get(clave(tabla.nombre()));
            if (previa == null) {
                cambios.add(tabla.ddl());
                continue;
            }
            for (Columna columna : tabla.columnas().values()) {
                Columna anterior = previa.columnas().get(clave(columna.nombre()));
                if (anterior == null) {
                    if (columna.pk() > 0 || (columna.obligatoria() && columna.defecto() == null)) {
                        throw new SQLException("El campo " + tabla.nombre() + "." + columna.nombre()
                                + " necesita una migración específica. Se conservaron los datos existentes.");
                    }
                    cambios.add("ALTER TABLE " + q(previa.nombre()) + " ADD COLUMN " + q(columna.nombre())
                            + " " + columna.tipo() + (columna.defecto() == null ? "" : " DEFAULT " + columna.defecto()));
                } else if (columna.pk() != anterior.pk()
                        || !afinidad(columna.tipo()).equals(afinidad(anterior.tipo()))) {
                    throw new SQLException("Tipo o clave incompatible en " + tabla.nombre() + "." + columna.nombre()
                            + ". No se modificó la base; se requiere una migración específica.");
                }
            }
        }
        int anterior = version(existente);
        int nueva = version(plantilla);
        if (cambios.isEmpty() && anterior >= nueva) {
            return;
        }
        Path respaldos = ruta.getParent().resolve("respaldos");
        Files.createDirectories(respaldos);
        Path respaldo = respaldos.resolve("antes-migracion-" + UUID.randomUUID() + ".db");
        int codigo = ((org.sqlite.SQLiteConnection) existente).getDatabase().backup("main", respaldo.toString(), null);
        if (codigo != 0) {
            throw new SQLException("No se pudo respaldar la base antes de actualizar su esquema (" + codigo + ").");
        }
        existente.setAutoCommit(false);
        try {
            try (Statement s = existente.createStatement()) {
                for (String cambio : cambios) {
                    s.execute(cambio);
                }
                // Una base futura nunca se degrada a una versión menor.
                s.execute("PRAGMA user_version = " + Math.max(anterior, nueva));
            }
            integridad(existente);
            existente.commit();
        } catch (SQLException ex) {
            existente.rollback();
            throw new SQLException("Falló la actualización del esquema. Se revirtieron los cambios. Respaldo: " + respaldo, ex);
        } finally {
            existente.setAutoCommit(true);
        }
    }

    private static String afinidad(String tipo) {
        String t = tipo == null ? "" : tipo.toUpperCase(Locale.ROOT);
        if (t.contains("INT")) {
            return "INTEGER";
        }
        if (t.contains("CHAR") || t.contains("CLOB") || t.contains("TEXT")) {
            return "TEXT";
        }
        if (t.isEmpty() || t.contains("BLOB")) {
            return "BLOB";
        }
        if (t.contains("REAL") || t.contains("FLOA") || t.contains("DOUB")) {
            return "REAL";
        }
        return "NUMERIC";
    }

    private static String clave(String nombre) {
        return nombre.toUpperCase(Locale.ROOT);
    }

    private static String q(String nombre) {
        return "\"" + nombre.replace("\"", "\"\"") + "\"";
    }
}
