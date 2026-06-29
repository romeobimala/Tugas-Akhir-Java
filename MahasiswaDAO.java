package dao;

import model.Mahasiswa;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class untuk operasi CRUD Mahasiswa dengan pencarian dan pagination.
 */
public class MahasiswaDAO implements GenericDAO<Mahasiswa, String> {

    @Override
    public void insert(Mahasiswa mahasiswa) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama, email, jurusan, angkatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mahasiswa.getNim());
            stmt.setString(2, mahasiswa.getNama());
            stmt.setString(3, mahasiswa.getEmail());
            stmt.setString(4, mahasiswa.getJurusan());
            stmt.setInt(5, mahasiswa.getAngkatan());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(Mahasiswa mahasiswa) throws SQLException {
        String sql = "UPDATE mahasiswa SET nama=?, email=?, jurusan=?, angkatan=? WHERE nim=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mahasiswa.getNama());
            stmt.setString(2, mahasiswa.getEmail());
            stmt.setString(3, mahasiswa.getJurusan());
            stmt.setInt(4, mahasiswa.getAngkatan());
            stmt.setString(5, mahasiswa.getNim());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(String nim) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE nim=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nim);
            stmt.executeUpdate();
        }
    }

    @Override
    public Mahasiswa findById(String nim) throws SQLException {
        String sql = "SELECT * FROM mahasiswa WHERE nim=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nim);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSet(rs);
            }
        }
        return null;
    }

    @Override
    public List<Mahasiswa> findAll() throws SQLException {
        List<Mahasiswa> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa ORDER BY nim";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    /**
     * Pencarian mahasiswa berdasarkan keyword (NIM atau Nama).
     */
    public List<Mahasiswa> search(String keyword) throws SQLException {
        List<Mahasiswa> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa WHERE nim LIKE ? OR nama LIKE ? OR jurusan LIKE ? ORDER BY nim";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String likeKeyword = "%" + keyword + "%";
            stmt.setString(1, likeKeyword);
            stmt.setString(2, likeKeyword);
            stmt.setString(3, likeKeyword);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    /**
     * Pencarian dengan pagination.
     * @param keyword kata kunci pencarian
     * @param offset  baris mulai
     * @param limit   jumlah data per halaman
     */
    public List<Mahasiswa> searchWithPagination(String keyword, int offset, int limit) throws SQLException {
        List<Mahasiswa> list = new ArrayList<>();
        String sql = "SELECT * FROM mahasiswa WHERE nim LIKE ? OR nama LIKE ? OR jurusan LIKE ? ORDER BY nim LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String likeKeyword = "%" + keyword + "%";
            stmt.setString(1, likeKeyword);
            stmt.setString(2, likeKeyword);
            stmt.setString(3, likeKeyword);
            stmt.setInt(4, limit);
            stmt.setInt(5, offset);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        }
        return list;
    }

    /**
     * Menghitung total data untuk pagination.
     */
    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM mahasiswa WHERE nim LIKE ? OR nama LIKE ? OR jurusan LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String likeKeyword = "%" + keyword + "%";
            stmt.setString(1, likeKeyword);
            stmt.setString(2, likeKeyword);
            stmt.setString(3, likeKeyword);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Mahasiswa mapResultSet(ResultSet rs) throws SQLException {
        return new Mahasiswa(
            rs.getString("nim"),
            rs.getString("nama"),
            rs.getString("email"),
            rs.getString("jurusan"),
            rs.getInt("angkatan")
        );
    }
}
