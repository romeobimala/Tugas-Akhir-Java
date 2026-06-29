package service;

import dao.MatakuliahDAO;
import model.Matakuliah;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer untuk logika bisnis Matakuliah.
 */
public class MatakuliahService {

    private final MatakuliahDAO matakuliahDAO;

    public MatakuliahService() {
        this.matakuliahDAO = new MatakuliahDAO();
    }

    public void tambahMatakuliah(Matakuliah mk) throws Exception {
        validateMatakuliah(mk);
        if (matakuliahDAO.findById(mk.getKodeMk()) != null)
            throw new Exception("Kode MK " + mk.getKodeMk() + " sudah terdaftar!");
        matakuliahDAO.insert(mk);
    }

    public void updateMatakuliah(Matakuliah mk) throws Exception {
        validateMatakuliah(mk);
        if (matakuliahDAO.findById(mk.getKodeMk()) == null)
            throw new Exception("Matakuliah dengan kode " + mk.getKodeMk() + " tidak ditemukan!");
        matakuliahDAO.update(mk);
    }

    public void hapusMatakuliah(String kodeMk) throws Exception {
        if (matakuliahDAO.findById(kodeMk) == null)
            throw new Exception("Matakuliah dengan kode " + kodeMk + " tidak ditemukan!");
        matakuliahDAO.delete(kodeMk);
    }

    public Matakuliah cariMatakuliahByKode(String kodeMk) throws SQLException {
        return matakuliahDAO.findById(kodeMk);
    }

    public List<Matakuliah> semuaMatakuliah() throws SQLException {
        return matakuliahDAO.findAll();
    }

    public List<Matakuliah> cariMatakuliah(String keyword) throws SQLException {
        return matakuliahDAO.search(keyword);
    }

    private void validateMatakuliah(Matakuliah mk) throws Exception {
        if (mk.getKodeMk() == null || mk.getKodeMk().trim().isEmpty())
            throw new Exception("Kode MK tidak boleh kosong!");
        if (mk.getNamaMk() == null || mk.getNamaMk().trim().isEmpty())
            throw new Exception("Nama MK tidak boleh kosong!");
        if (mk.getSks() < 1 || mk.getSks() > 6)
            throw new Exception("SKS harus antara 1 sampai 6!");
        if (mk.getSemester() < 1 || mk.getSemester() > 8)
            throw new Exception("Semester harus antara 1 sampai 8!");
    }
}
