package org.hlanz.repository;

import org.hlanz.entity.Pastel;

import org.hlanz.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PastelRepository {
    private static PastelRepository instance;

    // Singleton
    private PastelRepository() {
    }

    public static PastelRepository getInstance() {
        if (instance == null) {
            instance = new PastelRepository();
        }
        return instance;
    }

    public List<Pastel> obtenerTodos() {
        List<Pastel> pasteles = new ArrayList<>();
        String sql = "SELECT * FROM pasteles ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("Conexión exitosa a la base de datos");
            System.out.println("Ejecutando query: " + sql);

            while (rs.next()) {
                Pastel pastel = new Pastel(
                        rs.getLong("id"),
                        rs.getString("nombre"),
                        rs.getString("sabor"),
                        rs.getDouble("precio"),
                        rs.getInt("porciones")
                );
                pasteles.add(pastel);
                System.out.println("Pastel encontrado: " + pastel.getNombre());
            }

            System.out.println("Total pasteles encontrados: " + pasteles.size());

        } catch (SQLException e) {
            System.err.println("ERROR en obtenerTodos(): " + e.getMessage());
            e.printStackTrace();
        }

        return pasteles;
    }

    public Pastel obtenerPorId(Long id) {
        String sql = "SELECT * FROM pasteles WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Pastel(
                        rs.getLong("id"),
                        rs.getString("nombre"),
                        rs.getString("sabor"),
                        rs.getDouble("precio"),
                        rs.getInt("porciones")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Pastel crear(Pastel pastel) {
        String sql = "INSERT INTO pasteles (nombre, sabor, precio, porciones) VALUES (?, ?, ?, ?) RETURNING id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            System.out.println("Ejecutando INSERT para: " + pastel.getNombre());
            pstmt.setString(1, pastel.getNombre());
            pstmt.setString(2, pastel.getSabor());
            pstmt.setDouble(3, pastel.getPrecio());
            pstmt.setInt(4, pastel.getPorciones());

            System.out.println("SQL: " + sql);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Long id = rs.getLong("id");
                pastel.setId(id);
                System.out.println("Pastel insertado exitosamente con ID: " + id);
                return pastel;
            } else {
                System.err.println("ERROR: No se obtuvo ID del INSERT");
            }

        } catch (SQLException e) {
            System.err.println("ERROR SQL en crear(): " + e.getMessage());
            e.printStackTrace();
        }

        System.err.println("ERROR: Devolviendo null desde crear()");
        return null;
    }

    public Pastel actualizar(Long id, Pastel pastel) {
        String sql = "UPDATE pasteles SET nombre = ?, sabor = ?, precio = ?, porciones = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, pastel.getNombre());
            pstmt.setString(2, pastel.getSabor());
            pstmt.setDouble(3, pastel.getPrecio());
            pstmt.setInt(4, pastel.getPorciones());
            pstmt.setLong(5, id);

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                pastel.setId(id);
                return pastel;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean eliminar(Long id) {
        String sql = "DELETE FROM pasteles WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            int filasAfectadas = pstmt.executeUpdate();

            return filasAfectadas > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
