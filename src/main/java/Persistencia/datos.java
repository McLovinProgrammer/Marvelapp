package Persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class datos {
    private Connection conn;
    
    public Connection getConn() {
        return conn;
    }

    public datos() {
        // Constructor vacío
    }

    // CORRECCIÓN: Cambia los paréntesis por llaves
    public datos(String URL, String USER, String PASSWORD) throws SQLException {
        conn = DriverManager.getConnection(URL, USER, PASSWORD);
    }
}