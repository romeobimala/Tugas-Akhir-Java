package dao;

import model.Matakuliah;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class untuk operasi CRUD Matakuliah.
 */
public class MatakuliahDAO implements GenericDAO<Matakuliah, String> {

    @Override
    public void insert(Matakuliah mk) throws SQLException {
        String sql = "INSERT INTO matakuliah (kode_mk, nama_mk, sks, semester, nip_dosen) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mk.getKodeMk());
            stmt.setString(2, mk.getNamaMk());
            stmt.setInt(3, mk.getSks());
            stmt.setInt(4, mk.getSemester());
            stmt.setString(5, mk.getNipDosen());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(Matakuliah mk) throws SQLException {
        String sql = "UPDATE matakuliah SET nama_mk=?, sks=?, semester=?, nip_dosen=? WHERE kode_mk=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, mk.getNamaMk());
            stmt.setInt(2, mk.getSks());
            stmt.setInt(3, mk.getSemester());
            stmt.setString(4, mk.getNipDosen());
            stmt.setString(5, mk.getKodeMk());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(String kodeMk) throws SQLException {
        String sql = "DELETE FROM matakuliah WHERE kode_mk=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kodeMk);
            stmt.executeUpdate();
        }
    }

    @Override
    public Matakuliah findById(String kodeMk) throws SQLException {
        String sql = "SELECT m.*, d.nama as nama_dosen FROM matakuliah m LEFT JOIN dosen d ON m.nip_dosen=d.nip WHERE kode_mk=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kodeMk);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        }
        return null;
    }

    @Override
    public List<Matakuliah> findAll() throws SQLException {
        List<Matakuliah> list = new ArrayList<>();
        String sql = "SELECT m.*, d.nama as nama_dosen FROM matakuliah m LEFT JOIN dosen d ON m.nip_dosen=d.nip ORDER BY m.kode_mk";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    public List<Matakuliah> search(String keyword) throws SQLException {
        List<Matakuliah> list = new ArrayList<>();
        String sql = "SELECT m.*, d.nama as nama_dosen FROM matakuliah m LEFT JOIN dosen d ON m.nip_dosen=d.nip " +
                     "WHERE m.kode_mk LIKE ? OR m.nama_mk LIKE ? ORDER BY m.kode_mk";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    private Matakuliah mapResultSet(ResultSet rs) throws SQLException {
        Matakuliah mk = new Matakuliah(
            rs.getString("kode_mk"),
            rs.getString("nama_mk"),
            rs.getInt("sks"),
            rs.getInt("semester"),
            rs.getString("nip_dosen")
        );
        mk.setNamaDosen(rs.getString("nama_dosen"));
        return mk;
    }
}
