import config.PasswordLocal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;

/** Genera una base nueva desde el esquema, sin copiar páginas ni registros de una base real. */
public class CrearBaseInicial {

    public static void main(String[] args) throws Exception {
        Path carpeta = Path.of("src/main/resources/db");
        Path salida = args.length == 0 ? carpeta.resolve("puntoVenta.db") : Path.of(args[0]);
        if (Files.exists(salida)) {
            throw new IllegalArgumentException("El destino ya existe; elija un archivo nuevo: " + salida);
        }
        Files.createDirectories(salida.toAbsolutePath().getParent());
        Path temporal = Files.createTempFile(salida.toAbsolutePath().getParent(), ".base-inicial-", ".db");
        try {
            try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + temporal.toAbsolutePath());
                    Statement s = c.createStatement()) {
                c.setAutoCommit(false);
                for (String ddl : Files.readString(carpeta.resolve("schema.sql")).split(";")) {
                    if (!ddl.isBlank()) {
                        s.execute(ddl);
                    }
                }
                s.executeUpdate("INSERT INTO ROL (ID_ROL, DESCRIPCION) VALUES (1, 'Administrador'), (2, 'Cajero'), (3, 'Vendedor')");
                String[][] permisos = {{"ADC", "Clientes"}, {"ADE", "Empleados"}, {"ADP", "Productos"},
                    {"APR", "Proveedores"}, {"ADV", "Ventas"}, {"ACP", "Compras"}, {"ADI", "Informes"},
                    {"ACJ", "Cajas"}, {"ACG", "Configuracion"}};
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO PERMISO (FUNCION, CH_ID) VALUES (?, ?)")) {
                    for (String[] permiso : permisos) {
                        ps.setString(1, permiso[1]);
                        ps.setString(2, permiso[0]);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO USUARIO (ID_USUARIO, USER, PASS, ID_DOCUMENT) VALUES (1, 'soporte', ?, 1)")) {
                    ps.setString(1, PasswordLocal.hash("123"));
                    ps.executeUpdate();
                }
                s.executeUpdate("INSERT INTO CONFIGURACION (ID_CONFIGURACION, NOMBRENEGOCIO, CUIT, TELEFONO, DIRECCION, PTOVENTA) "
                        + "VALUES (1, '', '', '', '', '')");
                s.execute("PRAGMA user_version = 2");
                c.commit();
            }
            Files.move(temporal, salida.toAbsolutePath());
            System.out.println("Base inicial generada sin datos comerciales: " + salida.toAbsolutePath());
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
}
