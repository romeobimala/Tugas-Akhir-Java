package controller;

import model.Matakuliah;
import service.MatakuliahService;

import java.util.List;

/**
 * Controller untuk modul Matakuliah (Course).
 * Extends BaseController (Inheritance — prinsip OOP).
 *
 * Logika sederhana di controller:
 * - Validasi SKS antara 1-6 dengan pesan yang jelas
 * - Validasi semester antara 1-8
 * - Normalisasi kode MK ke uppercase
 * - Cek apakah dosen dipilih atau belum
 */
public class MatakuliahController extends BaseController {

    private final MatakuliahService matakuliahService;

    private static final int MIN_SKS      = 1;
    private static final int MAX_SKS      = 6;
    private static final int MIN_SEMESTER = 1;
    private static final int MAX_SEMESTER = 8;

    public MatakuliahController() {
        this.matakuliahService = new MatakuliahService();
    }

    /**
     * Tambah matakuliah.
     * Controller bertugas:
     * 1. Parse angka dari string (SKS, Semester) — jika gagal beri pesan jelas
     * 2. Validasi range nilai
     * 3. Normalisasi kode MK
     * 4. Deteksi apakah dosen dipilih
     */
    public String tambahMatakuliah(String kodeMk, String namaMk, String strSks,
                                   String strSemester, String nipDosen) {
        try {
            kodeMk   = normalizeKode(kodeMk);
            namaMk   = normalizeTeks(namaMk);
            nipDosen = normalizeTeks(nipDosen);

            if (isKosong(kodeMk)) return pesanError("Kode MK tidak boleh kosong!");
            if (isKosong(namaMk)) return pesanError("Nama MK tidak boleh kosong!");
            if (isKosong(nipDosen) || nipDosen.equals("-- Pilih Dosen --"))
                return pesanError("Dosen pengampu harus dipilih!");

            // Parse angka — logika controller
            int sks, semester;
            try {
                sks = Integer.parseInt(strSks.trim());
            } catch (NumberFormatException e) {
                return pesanError("SKS harus berupa angka!");
            }
            try {
                semester = Integer.parseInt(strSemester.trim());
            } catch (NumberFormatException e) {
                return pesanError("Semester harus berupa angka!");
            }

            // Validasi range di controller
            if (sks < MIN_SKS || sks > MAX_SKS)
                return pesanError("SKS harus antara " + MIN_SKS + " sampai " + MAX_SKS + "!");
            if (semester < MIN_SEMESTER || semester > MAX_SEMESTER)
                return pesanError("Semester harus antara " + MIN_SEMESTER + " sampai " + MAX_SEMESTER + "!");

            Matakuliah mk = new Matakuliah(kodeMk, namaMk, sks, semester, nipDosen);
            matakuliahService.tambahMatakuliah(mk);
            return pesanSukses("Tambah", "Matakuliah (" + kodeMk + " - " + namaMk + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Update matakuliah.
     */
    public String updateMatakuliah(String kodeMk, String namaMk, String strSks,
                                   String strSemester, String nipDosen) {
        try {
            kodeMk   = normalizeKode(kodeMk);
            namaMk   = normalizeTeks(namaMk);
            nipDosen = normalizeTeks(nipDosen);

            if (isKosong(kodeMk)) return pesanError("Kode MK tidak boleh kosong!");
            if (isKosong(namaMk)) return pesanError("Nama MK tidak boleh kosong!");
            if (isKosong(nipDosen) || nipDosen.equals("-- Pilih Dosen --"))
                return pesanError("Dosen pengampu harus dipilih!");

            int sks, semester;
            try { sks = Integer.parseInt(strSks.trim()); }
            catch (NumberFormatException e) { return pesanError("SKS harus berupa angka!"); }
            try { semester = Integer.parseInt(strSemester.trim()); }
            catch (NumberFormatException e) { return pesanError("Semester harus berupa angka!"); }

            if (sks < MIN_SKS || sks > MAX_SKS)
                return pesanError("SKS harus antara " + MIN_SKS + " sampai " + MAX_SKS + "!");
            if (semester < MIN_SEMESTER || semester > MAX_SEMESTER)
                return pesanError("Semester harus antara " + MIN_SEMESTER + " sampai " + MAX_SEMESTER + "!");

            Matakuliah mk = new Matakuliah(kodeMk, namaMk, sks, semester, nipDosen);
            matakuliahService.updateMatakuliah(mk);
            return pesanSukses("Update", "Matakuliah (" + kodeMk + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Hapus matakuliah.
     */
    public String hapusMatakuliah(String kodeMk) {
        try {
            kodeMk = normalizeKode(kodeMk);
            if (isKosong(kodeMk)) return pesanError("Pilih data di tabel terlebih dahulu!");

            matakuliahService.hapusMatakuliah(kodeMk);
            return pesanSukses("Hapus", "Matakuliah (" + kodeMk + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    public List<Matakuliah> semuaMatakuliah() throws Exception {
        return matakuliahService.semuaMatakuliah();
    }

    public List<Matakuliah> cariMatakuliah(String keyword) throws Exception {
        keyword = normalizeTeks(keyword);
        if (isKosong(keyword)) return matakuliahService.semuaMatakuliah();
        return matakuliahService.cariMatakuliah(keyword);
    }
}
