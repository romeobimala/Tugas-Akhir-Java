package dao;

import model.Dosen;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class untuk operasi CRUD Dosen.
 */
public class DosenDAO implements GenericDAO<Dosen, String> {

    @Override
    public void insert(Dosen dosen) throws SQLException {
        String sql = "INSERT INTO dosen (nip, nama, email, bidang_keahlian) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dosen.getNip());
            stmt.setString(2, dosen.getNama());
            stmt.setString(3, dosen.getEmail());
            stmt.setString(4, dosen.getBidangKeahlian());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(Dosen dosen) throws SQLException {
        String sql = "UPDATE dosen SET nama=?, email=?, bidang_keahlian=? WHERE nip=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, dosen.getNama());
            stmt.setString(2, dosen.getEmail());
            stmt.setString(3, dosen.getBidangKeahlian());
            stmt.setString(4, dosen.getNip());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(String nip) throws SQLException {
        String sql = "DELETE FROM dosen WHERE nip=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nip);
            stmt.executeUpdate();
        }
    }

    @Override
    public Dosen findById(String nip) throws SQLException {
        String sql = "SELECT * FROM dosen WHERE nip=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nip);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        }
        return null;
    }

    @Override
    public List<Dosen> findAll() throws SQLException {
        List<Dosen> list = new ArrayList<>();
        String sql = "SELECT * FROM dosen ORDER BY nip";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    public List<Dosen> search(String keyword) throws SQLException {
        List<Dosen> list = new ArrayList<>();
        String sql = "SELECT * FROM dosen WHERE nip LIKE ? OR nama LIKE ? OR bidang_keahlian LIKE ? ORDER BY nip";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            stmt.setString(3, like);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    private Dosen mapResultSet(ResultSet rs) throws SQLException {
        return new Dosen(
            rs.getString("nip"),
            rs.getString("nama"),
            rs.getString("email"),
            rs.getString("bidang_keahlian")
        );
    }
}
