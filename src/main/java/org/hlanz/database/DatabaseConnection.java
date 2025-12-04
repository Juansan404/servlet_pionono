package org.hlanz.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/pasteles_db";
    private static final String USER = "postgres";  // Cambia esto por tu usuario de PostgreSQL
    private static final String PASSWORD = "postgres";  // Cambia esto por tu contraseña de PostgreSQL

    static {
        try {
            // Cargar el driver de PostgreSQL
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Error al cargar el driver de PostgreSQL", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        System.out.println("Intentando conectar a: " + URL);
        System.out.println("Usuario: " + USER);
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Conexión establecida exitosamente");
        return conn;
    }
}
