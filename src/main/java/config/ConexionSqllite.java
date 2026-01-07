package config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;

public class ConexionSqllite {

    private Connection conn;

    public Connection connect() {
        try {
            Class.forName("org.sqlite.JDBC");

            // 📍 Base junto al ejecutable
            Path dbPath = Paths.get("puntoVenta.db").toAbsolutePath();
            String url = "jdbc:sqlite:" + dbPath;

            System.out.println("SQLite DB: " + dbPath);
            conn = DriverManager.getConnection(url);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }

    public void desconectar() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
