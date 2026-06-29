package dao;

import model.KRS;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO class untuk operasi CRUD KRS.
 * Implements GenericDAO (Interface — prinsip OOP: Polymorphism & Abstraction).
 *
 * Tambahan method untuk mendukung logika controller:
 * - isDuplicate(): cek duplikasi KRS
 * - hitungTotalSks(): hitung total SKS per mahasiswa per tahun akademik
 * - getSksFromMatakuliah(): ambil SKS suatu matakuliah
 */
public class KRSDAO implements GenericDAO<KRS, Integer> {

    @Override
    public void insert(KRS krs) throws SQLException {
        String sql = "INSERT INTO krs (nim, kode_mk, tahun_akademik, nilai) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, krs.getNim());
            stmt.setString(2, krs.getKodeMk());
            stmt.setString(3, krs.getTahunAkademik());
            stmt.setString(4, krs.getNilai());
            stmt.executeUpdate();
        }
    }

    @Override
    public void update(KRS krs) throws SQLException {
        String sql = "UPDATE krs SET nilai=?, tahun_akademik=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, krs.getNilai());
            stmt.setString(2, krs.getTahunAkademik());
            stmt.setInt(3, krs.getId());
            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM krs WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public KRS findById(Integer id) throws SQLException {
        String sql = "SELECT k.*, m.nama as nama_mahasiswa, mk.nama_mk, mk.sks " +
                     "FROM krs k JOIN mahasiswa m ON k.nim=m.nim JOIN matakuliah mk ON k.kode_mk=mk.kode_mk WHERE k.id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        }
        return null;
    }

    @Override
    public List<KRS> findAll() throws SQLException {
        List<KRS> list = new ArrayList<>();
        String sql = "SELECT k.*, m.nama as nama_mahasiswa, mk.nama_mk, mk.sks " +
                     "FROM krs k JOIN mahasiswa m ON k.nim=m.nim JOIN matakuliah mk ON k.kode_mk=mk.kode_mk ORDER BY k.id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    public List<KRS> findByNim(String nim) throws SQLException {
        List<KRS> list = new ArrayList<>();
        String sql = "SELECT k.*, m.nama as nama_mahasiswa, mk.nama_mk, mk.sks " +
                     "FROM krs k JOIN mahasiswa m ON k.nim=m.nim JOIN matakuliah mk ON k.kode_mk=mk.kode_mk " +
                     "WHERE k.nim=? ORDER BY k.id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nim);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    public List<KRS> search(String keyword) throws SQLException {
        List<KRS> list = new ArrayList<>();
        String sql = "SELECT k.*, m.nama as nama_mahasiswa, mk.nama_mk, mk.sks " +
                     "FROM krs k JOIN mahasiswa m ON k.nim=m.nim JOIN matakuliah mk ON k.kode_mk=mk.kode_mk " +
                     "WHERE k.nim LIKE ? OR m.nama LIKE ? OR mk.nama_mk LIKE ? OR k.tahun_akademik LIKE ? ORDER BY k.id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            stmt.setString(1, like);
            stmt.setString(2, like);
            stmt.setString(3, like);
            stmt.setString(4, like);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        }
        return list;
    }

    /**
     * Cek apakah KRS dengan kombinasi NIM + Kode MK + Tahun Akademik sudah ada.
     * Digunakan oleh KRSController untuk mencegah duplikasi sebelum insert.
     */
    public boolean isDuplicate(String nim, String kodeMk, String tahunAkademik) throws SQLException {
        String sql = "SELECT COUNT(*) FROM krs WHERE nim=? AND kode_mk=? AND tahun_akademik=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nim);
            stmt.setString(2, kodeMk);
            stmt.setString(3, tahunAkademik);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        }
        return false;
    }

    /**
     * Hitung total SKS yang sudah diambil mahasiswa pada tahun akademik tertentu.
     * Digunakan oleh KRSController untuk validasi batas SKS.
     */
    public int hitungTotalSks(String nim, String tahunAkademik) throws SQLException {
        String sql = "SELECT COALESCE(SUM(mk.sks), 0) as total_sks " +
                     "FROM krs k JOIN matakuliah mk ON k.kode_mk = mk.kode_mk " +
                     "WHERE k.nim=? AND k.tahun_akademik=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nim);
            stmt.setString(2, tahunAkademik);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("total_sks");
        }
        return 0;
    }

    /**
     * Ambil nilai SKS dari suatu matakuliah.
     * Digunakan oleh KRSController sebelum insert untuk kalkulasi total SKS.
     */
    public int getSksFromMatakuliah(String kodeMk) throws SQLException {
        String sql = "SELECT sks FROM matakuliah WHERE kode_mk=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, kodeMk);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("sks");
        }
        return 0;
    }

    private KRS mapResultSet(ResultSet rs) throws SQLException {
        KRS krs = new KRS();
        krs.setId(rs.getInt("id"));
        krs.setNim(rs.getString("nim"));
        krs.setKodeMk(rs.getString("kode_mk"));
        krs.setTahunAkademik(rs.getString("tahun_akademik"));
        krs.setNilai(rs.getString("nilai"));
        krs.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
        krs.setNamaMatakuliah(rs.getString("nama_mk"));
        krs.setSks(rs.getInt("sks"));
        return krs;
    }
}
