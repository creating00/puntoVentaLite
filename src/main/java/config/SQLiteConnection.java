package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SQLiteConnection {

    private static final String SQLITE_URL =
            "jdbc:sqlite:puntoVenta.db"; // asegurate que esté en la ruta correcta

    private SQLiteConnection() {
    }

    public static Connection connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(SQLITE_URL);
            return conn;
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
