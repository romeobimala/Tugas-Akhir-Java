package controller;

import dao.KRSDAO;
import model.KRS;
import service.KRSService;

import java.util.List;

/**
 * Controller untuk modul KRS (Kartu Rencana Studi).
 * Extends BaseController (Inheritance — prinsip OOP).
 *
 * *** LOGIKA SEDERHANA TERPENTING DI CONTROLLER INI ***
 *
 * 1. Validasi batas maksimum SKS per tahun akademik (24 SKS)
 * 2. Cek duplikasi KRS (mahasiswa + matakuliah + tahun akademik)
 * 3. Validasi format nilai (A, A-, B+, B, B-, C+, C, D, E)
 * 4. Normalisasi nilai ke uppercase
 * 5. Format validasi tahun akademik (contoh: 2024/2025)
 *
 * Peran jelas controller: memutuskan apakah suatu aksi boleh
 * dilanjutkan ke service/DAO atau ditolak, TANPA menyentuh DB secara langsung.
 */
public class KRSController extends BaseController {

    private final KRSService krsService;
    private final KRSDAO krsDAO; // untuk cek duplikasi & hitung SKS

    // Konstanta aturan bisnis KRS
    private static final int  MAKS_SKS_PER_SEMESTER = 24;
    private static final String[] NILAI_VALID = {"A", "A-", "B+", "B", "B-", "C+", "C", "D", "E", "-"};

    public KRSController() {
        this.krsService = new KRSService();
        this.krsDAO     = new KRSDAO();
    }

    /**
     * Tambah KRS.
     *
     * LOGIKA CONTROLLER:
     * a) Normalisasi & validasi input dasar
     * b) Validasi format tahun akademik
     * c) Cek duplikasi: satu mahasiswa tidak boleh daftar MK yang sama di tahun yang sama
     * d) Hitung total SKS mahasiswa di tahun akademik tersebut,
     *    tolak jika melebihi MAKS_SKS_PER_SEMESTER
     */
    public String tambahKRS(String nim, String kodeMk, String tahunAkademik, String nilai) {
        try {
            nim           = normalizeTeks(nim);
            kodeMk        = normalizeKode(kodeMk);
            tahunAkademik = normalizeTeks(tahunAkademik);
            nilai         = normalizeTeks(nilai).toUpperCase();
            if (nilai.isEmpty()) nilai = "-";

            // Validasi input dasar
            if (isKosong(nim))           return pesanError("Mahasiswa harus dipilih!");
            if (isKosong(kodeMk))        return pesanError("Matakuliah harus dipilih!");
            if (isKosong(tahunAkademik)) return pesanError("Tahun akademik tidak boleh kosong!");

            // *** LOGIKA 1: Validasi format tahun akademik (misal: 2024/2025)
            if (!isTahunAkademikValid(tahunAkademik))
                return pesanError("Format tahun akademik tidak valid! Gunakan format: YYYY/YYYY (contoh: 2024/2025)");

            // *** LOGIKA 2: Validasi nilai jika diisi
            if (!nilai.equals("-") && !isNilaiValid(nilai))
                return pesanError("Nilai tidak valid! Nilai yang diperbolehkan: A, A-, B+, B, B-, C+, C, D, E, atau kosongkan.");

            // *** LOGIKA 3: Cek duplikasi KRS di controller sebelum ke service
            boolean sudahAda = krsDAO.isDuplicate(nim, kodeMk, tahunAkademik);
            if (sudahAda)
                return pesanError("Mahasiswa sudah mendaftar matakuliah ini pada tahun akademik " + tahunAkademik + "!");

            // *** LOGIKA 4: Hitung total SKS di tahun akademik ini
            int totalSksSekarang = krsDAO.hitungTotalSks(nim, tahunAkademik);
            int sksMatakuliahBaru = krsDAO.getSksFromMatakuliah(kodeMk);
            int totalSksSetelahTambah = totalSksSekarang + sksMatakuliahBaru;

            if (totalSksSetelahTambah > MAKS_SKS_PER_SEMESTER) {
                return pesanError("Total SKS melebihi batas! " +
                    "SKS saat ini: " + totalSksSekarang + " SKS. " +
                    "MK ini: " + sksMatakuliahBaru + " SKS. " +
                    "Total: " + totalSksSetelahTambah + " SKS (maks " + MAKS_SKS_PER_SEMESTER + " SKS).");
            }

            KRS krs = new KRS(nim, kodeMk, tahunAkademik, nilai.equals("-") ? null : nilai);
            krsService.tambahKRS(krs);

            return pesanSukses("Tambah", "KRS") +
                   " | Total SKS: " + totalSksSetelahTambah + "/" + MAKS_SKS_PER_SEMESTER;

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Update KRS — hanya nilai dan tahun akademik yang bisa diubah.
     */
    public String updateKRS(String idStr, String tahunAkademik, String nilai) {
        try {
            tahunAkademik = normalizeTeks(tahunAkademik);
            nilai         = normalizeTeks(nilai).toUpperCase();
            if (nilai.isEmpty()) nilai = "-";

            if (isKosong(idStr)) return pesanError("Pilih data KRS di tabel terlebih dahulu!");

            int id;
            try { id = Integer.parseInt(idStr); }
            catch (NumberFormatException e) { return pesanError("ID KRS tidak valid!"); }

            if (isKosong(tahunAkademik))
                return pesanError("Tahun akademik tidak boleh kosong!");

            if (!isTahunAkademikValid(tahunAkademik))
                return pesanError("Format tahun akademik tidak valid! Contoh: 2024/2025");

            // Validasi nilai
            if (!nilai.equals("-") && !isNilaiValid(nilai))
                return pesanError("Nilai tidak valid! Gunakan: A, A-, B+, B, B-, C+, C, D, atau E.");

            KRS krs = new KRS();
            krs.setId(id);
            krs.setTahunAkademik(tahunAkademik);
            krs.setNilai(nilai.equals("-") ? null : nilai);

            krsService.updateKRS(krs);
            return pesanSukses("Update", "KRS (ID: " + id + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Hapus KRS.
     */
    public String hapusKRS(String idStr) {
        try {
            if (isKosong(idStr)) return pesanError("Pilih data KRS di tabel terlebih dahulu!");

            int id;
            try { id = Integer.parseInt(idStr); }
            catch (NumberFormatException e) { return pesanError("ID KRS tidak valid!"); }

            krsService.hapusKRS(id);
            return pesanSukses("Hapus", "KRS (ID: " + id + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    public List<KRS> semuaKRS() throws Exception {
        return krsService.semuaKRS();
    }

    public List<KRS> cariKRS(String keyword) throws Exception {
        keyword = normalizeTeks(keyword);
        if (isKosong(keyword)) return krsService.semuaKRS();
        return krsService.cariKRS(keyword);
    }

    public List<KRS> krsByMahasiswa(String nim) throws Exception {
        return krsService.krsByMahasiswa(nim);
    }

    // =========================================================
    // HELPER METHODS — logika private di controller
    // =========================================================

    /**
     * Validasi format tahun akademik: YYYY/YYYY
     * Contoh valid: 2024/2025, 2023/2024
     */
    private boolean isTahunAkademikValid(String tahun) {
        if (tahun == null || !tahun.matches("\\d{4}/\\d{4}")) return false;
        String[] parts = tahun.split("/");
        int tahun1 = Integer.parseInt(parts[0]);
        int tahun2 = Integer.parseInt(parts[1]);
        // Tahun kedua harus tepat 1 lebih dari tahun pertama
        return tahun2 == tahun1 + 1;
    }

    /**
     * Validasi nilai akademik yang diperbolehkan.
     */
    private boolean isNilaiValid(String nilai) {
        for (String v : NILAI_VALID) {
            if (v.equalsIgnoreCase(nilai)) return true;
        }
        return false;
    }
}
