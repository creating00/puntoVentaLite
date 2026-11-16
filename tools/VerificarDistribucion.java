import config.BaseDatos;
import config.PasswordLocal;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import provider.AutenticacionLocalProvider;

/** Verifica el JAR entregable en perfiles temporales sin abrir ventanas ni tocar la base real. */
public class VerificarDistribucion {

    public static void main(String[] args) throws Exception {
        Path jar = Path.of(args[0]).toAbsolutePath();
        Path trabajo = Files.createTempDirectory(Path.of("target").toAbsolutePath(), "verificacion-instalador-");
        Path app = Files.createDirectory(trabajo.resolve("app"));
        Path aislado = Files.copy(jar, app.resolve(jar.getFileName()));
        Path primeraCarpeta = Files.createDirectory(trabajo.resolve("primer-directorio"));
        Path segundaCarpeta = Files.createDirectory(trabajo.resolve("segundo-directorio"));
        Path home = Files.createDirectory(trabajo.resolve("perfil con espacios"));

        try (JarFile archivo = new JarFile(aislado.toFile())) {
            exigir(archivo.getEntry("db/puntoVenta.db") != null, "Falta la base inicial en el JAR");
            exigir(archivo.getEntry("org/sqlite/JDBC.class") != null, "Falta el driver SQLite");
            exigir(archivo.getEntry("config/Github_Upload.class") == null, "Se distribuye una clase local con tokens");
            exigir(archivo.getEntry("config/GitUpload.class") == null, "Se distribuye una clase local con tokens");
            exigir(archivo.getEntry("puntoVenta.db") == null, "Se incluyo una base de trabajo en la raiz del JAR");
            exigir("config.Inicio".equals(archivo.getManifest().getMainAttributes().getValue("Main-Class")), "Main-Class incorrecto");
            try (InputStream recurso = archivo.getInputStream(archivo.getEntry("db/puntoVenta.db"))) {
                exigir(Arrays.equals(recurso.readAllBytes(), Files.readAllBytes(Path.of("src/main/resources/db/puntoVenta.db"))),
                        "El recurso empaquetado fue alterado");
            }
        }

        ejecutar(aislado, home, primeraCarpeta, true);
        System.setProperty("user.home", home.toString());
        BaseDatos.invalidar();
        exigir(Files.isRegularFile(home.resolve("PuntoVenta/puntoVenta.db")), "El primer inicio no creo la base");
        exigir(new AutenticacionLocalProvider().autenticar("soporte", "123") != null, "No funciona la cuenta inicial");
        try (Connection c = BaseDatos.conectar(); Statement s = c.createStatement()) {
            s.executeUpdate("INSERT INTO PRODUCTO(CODIGO,DESCRIPCION,STOCKACTUAL) VALUES ('DISTRIBUCION-TEST','Dato descartable',42)");
            try (PreparedStatement ps = c.prepareStatement("UPDATE USUARIO SET PASS=? WHERE USER='soporte'")) {
                ps.setString(1, PasswordLocal.hash("clave modificada en prueba"));
                ps.executeUpdate();
            }
        }
        byte[] datos = Files.readAllBytes(BaseDatos.ruta());
        ejecutar(aislado, home, segundaCarpeta, true);
        exigir(Arrays.equals(datos, Files.readAllBytes(BaseDatos.ruta())), "El segundo inicio modifico la base");
        try (Connection c = BaseDatos.conectar(); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT STOCKACTUAL FROM PRODUCTO WHERE CODIGO='DISTRIBUCION-TEST'")) {
            exigir(rs.next() && rs.getInt(1) == 42, "Se perdieron datos en el segundo inicio");
        }
        exigir(new AutenticacionLocalProvider().autenticar("soporte", "123") == null, "Se restablecio la clave inicial");
        exigir(new AutenticacionLocalProvider().autenticar("soporte", "clave modificada en prueba") != null, "Se perdio la clave modificada");
        exigir(!Files.exists(primeraCarpeta.resolve("puntoVenta.db")) && !Files.exists(segundaCarpeta.resolve("puntoVenta.db")),
                "Se creo una base relativa al directorio de ejecucion");

        Path perfilLegado = Files.createDirectory(trabajo.resolve("perfil-estantes-legados"));
        Path baseLegada = Files.createDirectories(perfilLegado.resolve("PuntoVenta")).resolve("puntoVenta.db");
        try (JarFile archivo = new JarFile(aislado.toFile());
                InputStream recurso = archivo.getInputStream(archivo.getEntry("db/puntoVenta.db"))) {
            Files.copy(recurso, baseLegada);
        }
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + baseLegada); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE ESTANTE(ID_ESTANTE INTEGER PRIMARY KEY, DESCRIPCION TEXT)");
            s.executeUpdate("INSERT INTO ESTANTE VALUES(42,'Estante de prueba')");
            s.execute("ALTER TABLE PRODUCTO ADD COLUMN IDESTANTE INTEGER REFERENCES ESTANTE(ID_ESTANTE)");
            s.executeUpdate("INSERT INTO PRODUCTO(CODIGO,DESCRIPCION,IDESTANTE) VALUES('ESTANTE-TEST','Dato descartable',42)");
            s.execute("PRAGMA user_version=0");
        }
        ejecutar(aislado, perfilLegado, segundaCarpeta, true);
        ejecutar(aislado, perfilLegado, primeraCarpeta, true);
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + baseLegada); Statement s = c.createStatement();
                ResultSet rs = s.executeQuery("SELECT E.ID_ESTANTE, E.DESCRIPCION FROM ESTANTE E "
                        + "JOIN PRODUCTO P ON P.IDESTANTE=E.ID_ESTANTE WHERE P.CODIGO='ESTANTE-TEST'")) {
            exigir(rs.next() && rs.getLong(1) == 42 && "Estante de prueba".equals(rs.getString(2)),
                    "Se alteraron los estantes legados o sus vinculos");
        }

        Path bloqueado = Files.createDirectory(trabajo.resolve("perfil-bloqueado"));
        Files.writeString(bloqueado.resolve("PuntoVenta"), "No es una carpeta");
        ejecutar(aislado, bloqueado, segundaCarpeta, false);

        Path sinRecurso = trabajo.resolve("sin-recurso.jar");
        try (JarFile entrada = new JarFile(aislado.toFile()); JarOutputStream salida = new JarOutputStream(Files.newOutputStream(sinRecurso))) {
            var entradas = entrada.entries();
            while (entradas.hasMoreElements()) {
                JarEntry e = entradas.nextElement();
                if (e.getName().equals("db/puntoVenta.db")) {
                    continue;
                }
                salida.putNextEntry(new JarEntry(e.getName()));
                if (!e.isDirectory()) {
                    try (InputStream in = entrada.getInputStream(e)) {
                        in.transferTo(salida);
                    }
                }
                salida.closeEntry();
            }
        }
        Path perfilSinRecurso = Files.createDirectory(trabajo.resolve("perfil-sin-recurso"));
        ejecutar(sinRecurso, perfilSinRecurso, segundaCarpeta, false);
        exigir(!Files.exists(perfilSinRecurso.resolve("PuntoVenta/puntoVenta.db")), "Se creo una base vacia sin recurso");
        System.out.println("OK: recurso exacto, JDBC incluido y clases locales con tokens excluidas.");
        System.out.println("OK: dos procesos desde carpetas distintas conservan datos y clave modificada.");
        System.out.println("OK: la base con ESTANTE.ID_ESTANTE inicia dos veces y conserva los vinculos de productos.");
        System.out.println("OK: fallo de carpeta y recurso ausente detienen el arranque sin base vacia.");
        System.out.println("Evidencia temporal: " + trabajo);
    }

    private static void ejecutar(Path jar, Path home, Path carpeta, boolean esperado) throws Exception {
        String javaBin = Path.of(System.getProperty("java.home"), "bin", "java.exe").toString();
        Process proceso = new ProcessBuilder(List.of(javaBin, "-Djava.awt.headless=true", "-Duser.home=" + home,
                "--enable-preview", "-jar", jar.toString(), "--comprobar-base"))
                .directory(carpeta.toFile()).redirectErrorStream(true).start();
        if (!proceso.waitFor(45, TimeUnit.SECONDS)) {
            proceso.destroyForcibly();
            throw new IllegalStateException("El proceso de verificacion no termino en 45 segundos");
        }
        String salida = new String(proceso.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        exigir((proceso.exitValue() == 0) == esperado, "Resultado de inicio inesperado: " + salida);
        if (!esperado) {
            exigir(salida.contains("no continuar") || salida.contains("no continuar\u00e1"), "Falta el mensaje claro de error: " + salida);
        }
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalStateException(mensaje);
        }
    }
}
