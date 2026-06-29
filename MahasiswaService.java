package service;

import dao.MahasiswaDAO;
import model.Mahasiswa;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer untuk logika bisnis Mahasiswa.
 * Memisahkan logika bisnis dari lapisan DAO dan UI.
 */
public class MahasiswaService {

    private final MahasiswaDAO mahasiswaDAO;

    public MahasiswaService() {
        this.mahasiswaDAO = new MahasiswaDAO();
    }

    public void tambahMahasiswa(Mahasiswa mahasiswa) throws Exception {
        validateMahasiswa(mahasiswa);
        if (mahasiswaDAO.findById(mahasiswa.getNim()) != null) {
            throw new Exception("NIM " + mahasiswa.getNim() + " sudah terdaftar!");
        }
        mahasiswaDAO.insert(mahasiswa);
    }

    public void updateMahasiswa(Mahasiswa mahasiswa) throws Exception {
        validateMahasiswa(mahasiswa);
        if (mahasiswaDAO.findById(mahasiswa.getNim()) == null) {
            throw new Exception("Mahasiswa dengan NIM " + mahasiswa.getNim() + " tidak ditemukan!");
        }
        mahasiswaDAO.update(mahasiswa);
    }

    public void hapusMahasiswa(String nim) throws Exception {
        if (mahasiswaDAO.findById(nim) == null) {
            throw new Exception("Mahasiswa dengan NIM " + nim + " tidak ditemukan!");
        }
        mahasiswaDAO.delete(nim);
    }

    public Mahasiswa cariMahasiswaByNim(String nim) throws SQLException {
        return mahasiswaDAO.findById(nim);
    }

    public List<Mahasiswa> semuaMahasiswa() throws SQLException {
        return mahasiswaDAO.findAll();
    }

    public List<Mahasiswa> cariMahasiswa(String keyword) throws SQLException {
        return mahasiswaDAO.search(keyword);
    }

    public List<Mahasiswa> cariMahasiswaDenganPaginasi(String keyword, int halaman, int perHalaman) throws SQLException {
        int offset = (halaman - 1) * perHalaman;
        return mahasiswaDAO.searchWithPagination(keyword, offset, perHalaman);
    }

    public int totalHalaman(String keyword, int perHalaman) throws SQLException {
        int total = mahasiswaDAO.countSearch(keyword);
        return (int) Math.ceil((double) total / perHalaman);
    }

    public int totalData(String keyword) throws SQLException {
        return mahasiswaDAO.countSearch(keyword);
    }

    private void validateMahasiswa(Mahasiswa mahasiswa) throws Exception {
        if (mahasiswa.getNim() == null || mahasiswa.getNim().trim().isEmpty())
            throw new Exception("NIM tidak boleh kosong!");
        if (mahasiswa.getNama() == null || mahasiswa.getNama().trim().isEmpty())
            throw new Exception("Nama tidak boleh kosong!");
        if (mahasiswa.getEmail() == null || !mahasiswa.getEmail().contains("@"))
            throw new Exception("Email tidak valid!");
        if (mahasiswa.getJurusan() == null || mahasiswa.getJurusan().trim().isEmpty())
            throw new Exception("Jurusan tidak boleh kosong!");
        if (mahasiswa.getAngkatan() < 2000 || mahasiswa.getAngkatan() > 2100)
            throw new Exception("Angkatan tidak valid!");
    }
}
