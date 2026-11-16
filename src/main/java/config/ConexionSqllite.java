package config;

import java.sql.Connection;
import java.sql.SQLException;

public class ConexionSqllite {

    private Connection conn;

    public Connection connect() throws SQLException {
        conn = BaseDatos.conectar();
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
