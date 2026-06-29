package service;

import dao.DosenDAO;
import model.Dosen;

import java.sql.SQLException;
import java.util.List;

/**
 * Service layer untuk logika bisnis Dosen.
 */
public class DosenService {

    private final DosenDAO dosenDAO;

    public DosenService() {
        this.dosenDAO = new DosenDAO();
    }

    public void tambahDosen(Dosen dosen) throws Exception {
        validateDosen(dosen);
        if (dosenDAO.findById(dosen.getNip()) != null)
            throw new Exception("NIP " + dosen.getNip() + " sudah terdaftar!");
        dosenDAO.insert(dosen);
    }

    public void updateDosen(Dosen dosen) throws Exception {
        validateDosen(dosen);
        if (dosenDAO.findById(dosen.getNip()) == null)
            throw new Exception("Dosen dengan NIP " + dosen.getNip() + " tidak ditemukan!");
        dosenDAO.update(dosen);
    }

    public void hapusDosen(String nip) throws Exception {
        if (dosenDAO.findById(nip) == null)
            throw new Exception("Dosen dengan NIP " + nip + " tidak ditemukan!");
        dosenDAO.delete(nip);
    }

    public Dosen cariDosenByNip(String nip) throws SQLException {
        return dosenDAO.findById(nip);
    }

    public List<Dosen> semuaDosen() throws SQLException {
        return dosenDAO.findAll();
    }

    public List<Dosen> cariDosen(String keyword) throws SQLException {
        return dosenDAO.search(keyword);
    }

    private void validateDosen(Dosen dosen) throws Exception {
        if (dosen.getNip() == null || dosen.getNip().trim().isEmpty())
            throw new Exception("NIP tidak boleh kosong!");
        if (dosen.getNama() == null || dosen.getNama().trim().isEmpty())
            throw new Exception("Nama tidak boleh kosong!");
        if (dosen.getEmail() == null || !dosen.getEmail().contains("@"))
            throw new Exception("Email tidak valid!");
        if (dosen.getBidangKeahlian() == null || dosen.getBidangKeahlian().trim().isEmpty())
            throw new Exception("Bidang keahlian tidak boleh kosong!");
    }
}
