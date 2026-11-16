package provider;

import config.BaseDatos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Transferencias SQLite: las mutaciones se validan en una copia o una transacción. */
public class TransferenciaDatosProvider {

    public record Analisis(long productos, int versionOrigen, int versionActual, List<String> diferencias) {
        public Analisis {
            diferencias = List.copyOf(diferencias);
        }
    }

    public record Resultado(int agregados, int actualizados, int relaciones, Path respaldo) {
    }

    private record Columna(String nombre, String tipo, boolean obligatoria, String defecto, int pk) {
    }

    private record Tabla(String nombre, String ddl, Map<String, Columna> columnas) {
        String pk() throws SQLException {
            List<Columna> claves = columnas.values().stream().filter(c -> c.pk() > 0).toList();
            if (claves.size() != 1 || !afinidad(claves.get(0).tipo()).equals("INTEGER")) {
                throw new SQLException("La tabla " + nombre + " necesita una clave primaria entera única.");
            }
            return claves.get(0).nombre();
        }
    }

    private final Path actual;

    public TransferenciaDatosProvider() {
        this(BaseDatos.inicializar());
    }

    public TransferenciaDatosProvider(Path actual) {
        this.actual = actual.toAbsolutePath().normalize();
    }

    public Path baseActual() {
        return actual;
    }

    public Analisis analizar(Path origen, boolean completa) throws SQLException, IOException {
        distintos(origen, actual);
        try (Connection src = abrir(origen, true); Connection dst = abrir(actual, true)) {
            integridad(src);
            Map<String, Tabla> entrada = esquema(src);
            Map<String, Tabla> salida = esquema(dst);
            if (completa) {
                baseCompleta(entrada);
            } else {
                validarCodigos(src, entrada);
            }
            List<String> diferencias = new ArrayList<>();
            for (Tabla tabla : entrada.values()) {
                Tabla existente = salida.get(clave(tabla.nombre()));
                if (existente == null) {
                    diferencias.add("Tabla adicional: " + tabla.nombre());
                } else {
                    for (Columna columna : tabla.columnas().values()) {
                        if (!existente.columnas().containsKey(clave(columna.nombre()))) {
                            diferencias.add("Columna adicional: " + tabla.nombre() + "." + columna.nombre());
                        }
                    }
                }
            }
            for (Tabla tabla : salida.values()) {
                Tabla nueva = entrada.get(clave(tabla.nombre()));
                if (nueva == null) {
                    diferencias.add("Tabla ausente en origen: " + tabla.nombre());
                } else {
                    for (Columna columna : tabla.columnas().values()) {
                        if (!nueva.columnas().containsKey(clave(columna.nombre()))) {
                            diferencias.add("Columna ausente en origen: " + tabla.nombre() + "." + columna.nombre());
                        }
                    }
                }
            }
            Tabla productos = requerida(entrada, "PRODUCTO");
            return new Analisis(contar(src, productos.nombre()), version(src), version(dst), diferencias);
        }
    }

    public Resultado importarProductos(Path origen) throws SQLException, IOException {
        distintos(origen, actual);
        Path temporal = Files.createTempFile("pvl-importar-", ".db");
        try {
            copiarBase(origen, temporal);
            try (Connection src = abrir(temporal, true); Connection dst = abrir(actual, false)) {
                integridad(src);
                validarCodigos(src, esquema(src));
                validarCodigos(dst, esquema(dst));
                Path respaldo = respaldar(dst);
                dst.setAutoCommit(false);
                try {
                    Mezcla mezcla = new Mezcla(src, dst);
                    mezcla.productos();
                    integridad(dst);
                    dst.commit();
                    return new Resultado(mezcla.agregados, mezcla.actualizados, mezcla.relaciones, respaldo);
                } catch (SQLException | RuntimeException ex) {
                    dst.rollback();
                    throw new SQLException("No se importó ningún dato. Respaldo: " + respaldo + ". " + ex.getMessage(), ex);
                }
            }
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    public void exportarProductos(Path destino) throws SQLException, IOException {
        validarDestino(destino);
        Path instantanea = Files.createTempFile("pvl-origen-", ".db");
        Path temporal = Files.createTempFile(destino.toAbsolutePath().getParent(), ".pvl-catalogo-", ".db");
        try {
            copiarBase(actual, instantanea);
            try (Connection src = abrir(instantanea, true); Connection dst = abrir(temporal, false)) {
                integridad(src);
                validarCodigos(src, esquema(src));
                dst.setAutoCommit(false);
                try {
                    new Mezcla(src, dst).productos();
                    try (Statement s = dst.createStatement()) {
                        s.execute("PRAGMA user_version = " + version(src));
                    }
                    integridad(dst);
                    dst.commit();
                } catch (SQLException | RuntimeException ex) {
                    dst.rollback();
                    throw ex;
                }
            }
            Files.move(temporal, destino.toAbsolutePath());
        } finally {
            Files.deleteIfExists(instantanea);
            Files.deleteIfExists(temporal);
        }
    }

    public void exportarCompleta(Path destino) throws SQLException, IOException {
        validarDestino(destino);
        Path temporal = Files.createTempFile(destino.toAbsolutePath().getParent(), ".pvl-base-", ".db");
        try {
            copiarBase(actual, temporal);
            try (Connection c = abrir(temporal, true)) {
                integridad(c);
            }
            Files.move(temporal, destino.toAbsolutePath());
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /** Adapta campos aditivos antes del reemplazo. No renombra ni elimina campos del origen. */
    public Path reemplazarCompleta(Path origen) throws SQLException, IOException {
        distintos(origen, actual);
        Path temporal = Files.createTempFile("pvl-reemplazar-", ".db");
        try {
            copiarBase(origen, temporal);
            try (Connection preparado = abrir(temporal, false); Connection dst = abrir(actual, false)) {
                integridad(preparado);
                baseCompleta(esquema(preparado));
                preparado.setAutoCommit(false);
                try {
                    for (Tabla requerida : esquema(dst).values()) {
                        asegurarTabla(preparado, requerida, true);
                    }
                    integridad(preparado);
                    preparado.commit();
                } catch (SQLException | RuntimeException ex) {
                    preparado.rollback();
                    throw new SQLException("La versión de la base no es compatible: " + ex.getMessage(), ex);
                }
                Path respaldo = respaldar(dst);
                // La API de backup restaura sobre el archivo abierto, sin cambiarlo por otro inode.
                int codigo = ((org.sqlite.SQLiteConnection) dst).getDatabase().restore("main", temporal.toString(), null);
                if (codigo != 0) {
                    throw new SQLException("SQLite no pudo reemplazar la base (código " + codigo
                            + "). Cierre otros programas que usen la base. Respaldo: " + respaldo);
                }
                BaseDatos.invalidar();
                return respaldo;
            }
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    private Path respaldar(Connection c) throws IOException, SQLException {
        Path carpeta = actual.getParent().resolve("respaldos");
        Files.createDirectories(carpeta);
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path archivo = carpeta.resolve("puntoVenta-" + fecha + "-" + UUID.randomUUID() + ".db");
        backup(c, archivo);
        return archivo;
    }

    private static void copiarBase(Path origen, Path destino) throws SQLException, IOException {
        try (Connection c = abrir(origen, true)) {
            backup(c, destino);
        }
    }

    private static void backup(Connection c, Path destino) throws SQLException {
        int codigo = ((org.sqlite.SQLiteConnection) c).getDatabase().backup("main", destino.toString(), null);
        if (codigo != 0) {
            throw new SQLException("No se pudo crear la copia SQLite (código " + codigo + ").");
        }
    }

    private static Connection abrir(Path archivo, boolean lectura) throws SQLException, IOException {
        Path ruta = archivo.toAbsolutePath().normalize();
        if (!Files.isRegularFile(ruta)) {
            throw new IOException("No existe el archivo de base de datos: " + ruta);
        }
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + ruta.toUri() + (lectura ? "?mode=ro" : "?mode=rw"));
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA busy_timeout = 5000");
            s.execute("PRAGMA trusted_schema = OFF");
            s.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException ex) {
            c.close();
            throw ex;
        }
        return c;
    }

    private void validarDestino(Path destino) throws IOException {
        distintos(destino, actual);
        if (Files.exists(destino)) {
            throw new IOException("El archivo de destino ya existe. Elija un nombre nuevo para conservarlo.");
        }
        if (!Files.isDirectory(destino.toAbsolutePath().getParent())) {
            throw new IOException("La carpeta de destino no existe.");
        }
    }

    private static void distintos(Path a, Path b) throws IOException {
        if (a.toAbsolutePath().normalize().equals(b.toAbsolutePath().normalize())
                || (Files.exists(a) && Files.exists(b) && Files.isSameFile(a, b))) {
            throw new IOException("Seleccione un archivo diferente de la base en uso.");
        }
    }

    private static void integridad(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA quick_check")) {
            if (!rs.next() || !"ok".equalsIgnoreCase(rs.getString(1))) {
                throw new SQLException("La base SQLite no supera la comprobación de integridad.");
            }
        }
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA foreign_key_check")) {
            if (rs.next()) {
                throw new SQLException("Hay relaciones inválidas en la tabla " + rs.getString(1) + ".");
            }
        }
    }

    private static int version(Connection c) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static long contar(Connection c, String tabla) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + q(tabla))) {
            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    private static Map<String, Tabla> esquema(Connection c) throws SQLException {
        Map<String, Tabla> tablas = new LinkedHashMap<>();
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(
                "SELECT name, sql FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' ORDER BY name")) {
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

    private static Tabla requerida(Map<String, Tabla> tablas, String nombre) throws SQLException {
        Tabla tabla = tablas.get(clave(nombre));
        if (tabla == null) {
            throw new SQLException("La base no contiene la tabla " + nombre + ".");
        }
        return tabla;
    }

    private static void baseCompleta(Map<String, Tabla> tablas) throws SQLException {
        for (String nombre : List.of("PRODUCTO", "USUARIO", "VENTA", "CAJA")) {
            requerida(tablas, nombre);
        }
    }

    private static void validarCodigos(Connection c, Map<String, Tabla> tablas) throws SQLException {
        Tabla tabla = requerida(tablas, "PRODUCTO");
        tabla.pk();
        if (!tabla.columnas().containsKey("CODIGO") || !tabla.columnas().containsKey("DESCRIPCION")) {
            throw new SQLException("PRODUCTO necesita las columnas CODIGO y DESCRIPCION.");
        }
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT 1 FROM " + q(tabla.nombre())
                + " GROUP BY TRIM(CAST(CODIGO AS TEXT)) HAVING CODIGO IS NULL OR TRIM(CODIGO) = '' OR COUNT(*) > 1 LIMIT 1")) {
            if (rs.next()) {
                throw new SQLException("Hay productos con código vacío o repetido. Corríjalos antes de transferir productos.");
            }
        }
    }

    private static void asegurarTabla(Connection c, Tabla origen, boolean estricta) throws SQLException {
        Tabla destino = esquema(c).get(clave(origen.nombre()));
        try (Statement s = c.createStatement()) {
            if (destino == null) {
                if (origen.ddl() == null || origen.ddl().toUpperCase(Locale.ROOT).contains("VIRTUAL TABLE")) {
                    throw new SQLException("No se puede transferir la tabla " + origen.nombre() + ".");
                }
                s.execute(origen.ddl());
                return;
            }
            for (Columna col : origen.columnas().values()) {
                Columna existente = destino.columnas().get(clave(col.nombre()));
                if (existente == null) {
                    if (col.pk() > 0 || (estricta && col.obligatoria() && col.defecto() == null)) {
                        throw new SQLException("No se puede agregar automáticamente " + origen.nombre() + "." + col.nombre());
                    }
                    String defecto = estricta && col.defecto() != null ? " DEFAULT " + col.defecto() : "";
                    s.execute("ALTER TABLE " + q(destino.nombre()) + " ADD COLUMN " + q(col.nombre())
                            + " " + afinidad(col.tipo()) + defecto);
                } else if ((estricta || col.pk() > 0) && (existente.pk() != col.pk()
                        || !afinidad(existente.tipo()).equals(afinidad(col.tipo())))) {
                    throw new SQLException("Tipo o clave incompatible: " + origen.nombre() + "." + col.nombre());
                }
            }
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

    private static String clave(String texto) {
        return texto.toUpperCase(Locale.ROOT);
    }

    private static String q(String identificador) {
        return "\"" + identificador.replace("\"", "\"\"") + "\"";
    }

    private static final class Mezcla {

        private final Connection src;
        private final Connection dst;
        private final Map<String, Tabla> tablas;
        private final Map<String, Map<Long, Long>> ids = new HashMap<>();
        private final Map<String, Map<String, String>> enlaces = new HashMap<>();
        private final Set<String> preparadas = new HashSet<>();
        private final Set<String> visitando = new HashSet<>();
        private int agregados;
        private int actualizados;
        private int relaciones;

        Mezcla(Connection src, Connection dst) throws SQLException {
            this.src = src;
            this.dst = dst;
            tablas = esquema(src);
        }

        void productos() throws SQLException {
            preparar("PRODUCTO", new LinkedHashSet<>());
            Tabla productos = requerida(tablas, "PRODUCTO");
            try (Statement s = src.createStatement(); ResultSet rs = s.executeQuery("SELECT * FROM " + q(productos.nombre()))) {
                while (rs.next()) {
                    Map<String, Object> fila = fila(rs, productos);
                    importar("PRODUCTO", fila);
                }
            }
        }

        private void preparar(String nombre, Set<String> pila) throws SQLException {
            if (preparadas.contains(nombre)) {
                return;
            }
            if (!pila.add(nombre)) {
                throw new SQLException("Relación circular no soportada en " + nombre + ". Use una copia completa.");
            }
            Tabla tabla = requerida(tablas, nombre);
            tabla.pk();
            Map<String, String> relacionesTabla = new LinkedHashMap<>();
            try (Statement s = src.createStatement(); ResultSet rs = s.executeQuery("PRAGMA foreign_key_list(" + q(tabla.nombre()) + ")")) {
                while (rs.next()) {
                    if (rs.getInt("seq") != 0) {
                        throw new SQLException("No se admiten relaciones con claves compuestas: " + nombre);
                    }
                    String relacionada = clave(rs.getString("table"));
                    Tabla referencia = requerida(tablas, relacionada);
                    String hacia = rs.getString("to");
                    if (hacia != null && !hacia.equalsIgnoreCase(referencia.pk())) {
                        throw new SQLException("Relación no basada en la clave primaria: " + nombre);
                    }
                    relacionesTabla.put(clave(rs.getString("from")), relacionada);
                }
            }
            for (String columna : tabla.columnas().keySet()) {
                if (columna.startsWith("ID_") && !columna.equalsIgnoreCase(tabla.pk())) {
                    String candidata = columna.substring(3);
                    if (tablas.containsKey(candidata)) {
                        relacionesTabla.putIfAbsent(columna, candidata);
                    } else if (nombre.equals("PRODUCTO")) {
                        // Una relación sin tabla se informa al encontrar un ID no vacío.
                        relacionesTabla.putIfAbsent(columna, candidata);
                    }
                }
            }
            enlaces.put(nombre, relacionesTabla);
            for (String relacion : new LinkedHashSet<>(relacionesTabla.values())) {
                if (tablas.containsKey(relacion)) {
                    preparar(relacion, pila);
                }
            }
            asegurarTabla(dst, tabla, false);
            preparadas.add(nombre);
            pila.remove(nombre);
        }

        private long importar(String nombre, Map<String, Object> fila) throws SQLException {
            Tabla tabla = requerida(tablas, nombre);
            long original = ((Number) fila.get(clave(tabla.pk()))).longValue();
            Map<Long, Long> mapeados = ids.computeIfAbsent(nombre, k -> new HashMap<>());
            if (mapeados.containsKey(original)) {
                return mapeados.get(original);
            }
            String nodo = nombre + ":" + original;
            if (!visitando.add(nodo)) {
                throw new SQLException("Relación circular en " + nombre + ".");
            }
            for (Map.Entry<String, String> enlace : enlaces.get(nombre).entrySet()) {
                Object valor = fila.get(enlace.getKey());
                if (valor == null || valor.toString().isBlank() || valor.toString().equals("0")) {
                    fila.put(enlace.getKey(), null);
                    continue;
                }
                long idOrigen;
                try {
                    idOrigen = Long.parseLong(valor.toString());
                } catch (NumberFormatException ex) {
                    throw new SQLException("Identificador inválido en " + nombre + "." + enlace.getKey(), ex);
                }
                Tabla relacionada = requerida(tablas, enlace.getValue());
                try (PreparedStatement ps = src.prepareStatement("SELECT * FROM " + q(relacionada.nombre())
                        + " WHERE " + q(relacionada.pk()) + " = ?")) {
                    ps.setLong(1, idOrigen);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Falta " + enlace.getValue() + " con ID " + idOrigen + ".");
                        }
                        fila.put(enlace.getKey(), importar(enlace.getValue(), fila(rs, relacionada)));
                    }
                }
            }
            String natural = nombre.equals("PRODUCTO") ? "CODIGO" : claveNatural(tabla, fila);
            Object valor = fila.get(natural);
            if (valor == null || valor.toString().isBlank()) {
                throw new SQLException("Falta " + natural + " para identificar una fila de " + nombre + ".");
            }
            String criterio = nombre.equals("PRODUCTO") ? "TRIM(CAST(" + q(natural) + " AS TEXT)) = TRIM(?)"
                    : "LOWER(TRIM(CAST(" + q(natural) + " AS TEXT))) = LOWER(TRIM(?))";
            Long existente = null;
            try (PreparedStatement ps = dst.prepareStatement("SELECT " + q(tabla.pk()) + " FROM " + q(tabla.nombre())
                    + " WHERE " + criterio + " LIMIT 2")) {
                ps.setString(1, valor.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        existente = rs.getLong(1);
                        if (rs.next()) {
                            throw new SQLException("Hay más de una coincidencia en " + nombre + " por " + natural + ".");
                        }
                    }
                }
            }
            List<String> campos = new ArrayList<>(fila.keySet());
            campos.remove(clave(tabla.pk()));
            if (nombre.equals("PRODUCTO")) {
                fila.put("CODIGO", valor.toString().trim());
            }
            String sql;
            if (existente == null) {
                sql = "INSERT INTO " + q(tabla.nombre()) + " (" + String.join(",", campos.stream().map(TransferenciaDatosProvider::q).toList())
                        + ") VALUES (" + String.join(",", java.util.Collections.nCopies(campos.size(), "?")) + ")";
            } else {
                sql = "UPDATE " + q(tabla.nombre()) + " SET "
                        + String.join(",", campos.stream().map(c -> q(c) + " = ?").toList()) + " WHERE " + q(tabla.pk()) + " = ?";
            }
            try (PreparedStatement ps = dst.prepareStatement(sql)) {
                int indice = 1;
                for (String campo : campos) {
                    ps.setObject(indice++, fila.get(campo));
                }
                if (existente != null) {
                    ps.setLong(indice, existente);
                }
                ps.executeUpdate();
            }
            if (existente == null) {
                try (Statement s = dst.createStatement(); ResultSet rs = s.executeQuery("SELECT last_insert_rowid()")) {
                    rs.next();
                    existente = rs.getLong(1);
                }
                if (nombre.equals("PRODUCTO")) {
                    agregados++;
                }
            } else if (nombre.equals("PRODUCTO")) {
                actualizados++;
            }
            if (!nombre.equals("PRODUCTO")) {
                relaciones++;
            }
            mapeados.put(original, existente);
            visitando.remove(nodo);
            return existente;
        }

        private static String claveNatural(Tabla tabla, Map<String, Object> fila) throws SQLException {
            for (String columna : List.of("CUIT", "CODIGO", "DESCRIPCION", "NOMBRE")) {
                Object valor = fila.get(columna);
                if (tabla.columnas().containsKey(columna) && valor != null && !valor.toString().isBlank()) {
                    return columna;
                }
            }
            throw new SQLException("No hay CUIT, CODIGO, DESCRIPCION o NOMBRE para relacionar " + tabla.nombre() + ".");
        }

        private static Map<String, Object> fila(ResultSet rs, Tabla tabla) throws SQLException {
            Map<String, Object> fila = new LinkedHashMap<>();
            for (Columna columna : tabla.columnas().values()) {
                fila.put(clave(columna.nombre()), rs.getObject(columna.nombre()));
            }
            return fila;
        }
    }
}
