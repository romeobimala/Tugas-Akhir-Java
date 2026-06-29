package controller;

import model.Mahasiswa;
import service.MahasiswaService;

import java.util.List;

/**
 * Controller untuk modul Mahasiswa.
 * Extends BaseController (Inheritance — prinsip OOP).
 *
 * Logika sederhana di controller:
 * - Validasi format NIM (harus numerik, panjang 7-15 digit)
 * - Validasi angkatan yang masuk akal (2000 s.d. tahun saat ini)
 * - Manajemen state pagination (halaman saat ini, total halaman)
 * - Kalkulasi info pagination untuk ditampilkan ke View
 */
public class MahasiswaController extends BaseController {

    private final MahasiswaService mahasiswaService;

    // State pagination dikelola controller
    private int halamanSaatIni    = 1;
    private int totalHalaman      = 1;
    private int dataPerHalaman    = 10;
    private String keywordAktif   = "";

    private static final int MIN_ANGKATAN = 2000;
    private static final int MAX_ANGKATAN = 2100;
    private static final int MIN_PANJANG_NIM = 5;
    private static final int MAX_PANJANG_NIM = 15;

    public MahasiswaController() {
        this.mahasiswaService = new MahasiswaService();
    }

    /**
     * Tambah mahasiswa.
     *
     * Logika controller:
     * - Validasi NIM hanya mengandung digit
     * - Validasi panjang NIM
     * - Validasi angkatan dalam range yang masuk akal
     */
    public String tambahMahasiswa(String nim, String nama, String email,
                                   String jurusan, String strAngkatan) {
        try {
            nim      = normalizeTeks(nim);
            nama     = normalizeTeks(nama);
            email    = normalizeTeks(email).toLowerCase();
            jurusan  = normalizeTeks(jurusan);

            if (isKosong(nim))      return pesanError("NIM tidak boleh kosong!");
            if (isKosong(nama))     return pesanError("Nama tidak boleh kosong!");
            if (!isEmailValid(email)) return pesanError("Format email tidak valid! Harus mengandung '@' dan '.'");
            if (isKosong(jurusan))  return pesanError("Jurusan tidak boleh kosong!");

            // *** LOGIKA: Validasi NIM hanya angka
            if (!nim.matches("\\d+"))
                return pesanError("NIM harus berupa angka saja!");

            // *** LOGIKA: Validasi panjang NIM
            if (nim.length() < MIN_PANJANG_NIM || nim.length() > MAX_PANJANG_NIM)
                return pesanError("NIM harus antara " + MIN_PANJANG_NIM + " sampai " + MAX_PANJANG_NIM + " digit!");

            // *** LOGIKA: Parse dan validasi angkatan
            int angkatan;
            try { angkatan = Integer.parseInt(strAngkatan.trim()); }
            catch (NumberFormatException e) { return pesanError("Angkatan harus berupa angka!"); }

            if (angkatan < MIN_ANGKATAN || angkatan > MAX_ANGKATAN)
                return pesanError("Angkatan harus antara " + MIN_ANGKATAN + " sampai " + MAX_ANGKATAN + "!");

            Mahasiswa mhs = new Mahasiswa(nim, nama, email, jurusan, angkatan);
            mahasiswaService.tambahMahasiswa(mhs);
            return pesanSukses("Tambah", "Mahasiswa (" + nim + " - " + nama + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Update mahasiswa.
     */
    public String updateMahasiswa(String nim, String nama, String email,
                                   String jurusan, String strAngkatan) {
        try {
            nim     = normalizeTeks(nim);
            nama    = normalizeTeks(nama);
            email   = normalizeTeks(email).toLowerCase();
            jurusan = normalizeTeks(jurusan);

            if (isKosong(nim))        return pesanError("NIM tidak boleh kosong!");
            if (isKosong(nama))       return pesanError("Nama tidak boleh kosong!");
            if (!isEmailValid(email)) return pesanError("Format email tidak valid!");
            if (isKosong(jurusan))    return pesanError("Jurusan tidak boleh kosong!");

            int angkatan;
            try { angkatan = Integer.parseInt(strAngkatan.trim()); }
            catch (NumberFormatException e) { return pesanError("Angkatan harus berupa angka!"); }

            if (angkatan < MIN_ANGKATAN || angkatan > MAX_ANGKATAN)
                return pesanError("Angkatan harus antara " + MIN_ANGKATAN + " sampai " + MAX_ANGKATAN + "!");

            Mahasiswa mhs = new Mahasiswa(nim, nama, email, jurusan, angkatan);
            mahasiswaService.updateMahasiswa(mhs);
            return pesanSukses("Update", "Mahasiswa (" + nim + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Hapus mahasiswa.
     */
    public String hapusMahasiswa(String nim) {
        try {
            nim = normalizeTeks(nim);
            if (isKosong(nim)) return pesanError("Pilih data di tabel terlebih dahulu!");

            mahasiswaService.hapusMahasiswa(nim);
            return pesanSukses("Hapus", "Mahasiswa (" + nim + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    // =========================================================
    // PAGINATION — dikelola sepenuhnya oleh controller
    // =========================================================

    /**
     * Muat data halaman tertentu.
     * Controller bertanggung jawab atas state pagination.
     */
    public List<Mahasiswa> muatHalaman(String keyword, int halaman) throws Exception {
        this.keywordAktif  = normalizeTeks(keyword);
        this.halamanSaatIni = halaman;
        this.totalHalaman   = mahasiswaService.totalHalaman(keywordAktif, dataPerHalaman);

        // *** LOGIKA: Pastikan halaman tidak out of bounds
        if (halamanSaatIni < 1) halamanSaatIni = 1;
        if (totalHalaman < 1)   totalHalaman   = 1;
        if (halamanSaatIni > totalHalaman) halamanSaatIni = totalHalaman;

        return mahasiswaService.cariMahasiswaDenganPaginasi(keywordAktif, halamanSaatIni, dataPerHalaman);
    }

    public List<Mahasiswa> halamanBerikutnya() throws Exception {
        return muatHalaman(keywordAktif, halamanSaatIni + 1);
    }

    public List<Mahasiswa> halamanSebelumnya() throws Exception {
        return muatHalaman(keywordAktif, halamanSaatIni - 1);
    }

    public List<Mahasiswa> halamanPertama() throws Exception {
        return muatHalaman(keywordAktif, 1);
    }

    public List<Mahasiswa> halamanTerakhir() throws Exception {
        return muatHalaman(keywordAktif, totalHalaman);
    }

    /** Info pagination untuk ditampilkan di View. */
    public String getInfoPaginasi() throws Exception {
        int total = mahasiswaService.totalData(keywordAktif);
        return "Halaman " + halamanSaatIni + " dari " + totalHalaman +
               " | Total data: " + total;
    }

    public int getHalamanSaatIni()  { return halamanSaatIni; }
    public int getTotalHalaman()    { return totalHalaman;    }
    public boolean bisaKembali()    { return halamanSaatIni > 1; }
    public boolean bisaMaju()       { return halamanSaatIni < totalHalaman; }

    public List<Mahasiswa> semuaMahasiswa() throws Exception {
        return mahasiswaService.semuaMahasiswa();
    }

    public List<Mahasiswa> cariMahasiswa(String keyword) throws Exception {
        keyword = normalizeTeks(keyword);
        if (isKosong(keyword)) return mahasiswaService.semuaMahasiswa();
        return mahasiswaService.cariMahasiswa(keyword);
    }
}
