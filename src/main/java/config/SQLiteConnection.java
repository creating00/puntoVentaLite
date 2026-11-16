package config;

import java.sql.Connection;
import java.sql.SQLException;

public class SQLiteConnection {

    private SQLiteConnection() {
    }

    public static Connection connect() throws SQLException {
        return BaseDatos.conectar();
    }
}
