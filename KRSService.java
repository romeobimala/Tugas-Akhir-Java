package service;

import dao.KRSDAO;
import dao.MahasiswaDAO;
import dao.MatakuliahDAO;
import model.KRS;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer untuk logika bisnis KRS.
 * Memanfaatkan modul mahasiswa dan matakuliah.
 */
public class KRSService {

    private final KRSDAO krsDAO;
    private final MahasiswaDAO mahasiswaDAO;
    private final MatakuliahDAO matakuliahDAO;

    public KRSService() {
        this.krsDAO = new KRSDAO();
        this.mahasiswaDAO = new MahasiswaDAO();
        this.matakuliahDAO = new MatakuliahDAO();
    }

    public void tambahKRS(KRS krs) throws Exception {
        validateKRS(krs);
        krsDAO.insert(krs);
    }

    public void updateKRS(KRS krs) throws Exception {
        if (krsDAO.findById(krs.getId()) == null)
            throw new Exception("Data KRS tidak ditemukan!");
        krsDAO.update(krs);
    }

    public void hapusKRS(int id) throws Exception {
        if (krsDAO.findById(id) == null)
            throw new Exception("Data KRS tidak ditemukan!");
        krsDAO.delete(id);
    }

    public List<KRS> semuaKRS() throws SQLException {
        return krsDAO.findAll();
    }

    public List<KRS> krsByMahasiswa(String nim) throws SQLException {
        return krsDAO.findByNim(nim);
    }

    public List<KRS> cariKRS(String keyword) throws SQLException {
        return krsDAO.search(keyword);
    }

    private void validateKRS(KRS krs) throws Exception {
        if (krs.getNim() == null || krs.getNim().trim().isEmpty())
            throw new Exception("NIM mahasiswa tidak boleh kosong!");
        if (krs.getKodeMk() == null || krs.getKodeMk().trim().isEmpty())
            throw new Exception("Kode matakuliah tidak boleh kosong!");
        if (krs.getTahunAkademik() == null || krs.getTahunAkademik().trim().isEmpty())
            throw new Exception("Tahun akademik tidak boleh kosong!");
        if (mahasiswaDAO.findById(krs.getNim()) == null)
            throw new Exception("Mahasiswa dengan NIM " + krs.getNim() + " tidak ditemukan!");
        if (matakuliahDAO.findById(krs.getKodeMk()) == null)
            throw new Exception("Matakuliah dengan kode " + krs.getKodeMk() + " tidak ditemukan!");
    }
}
