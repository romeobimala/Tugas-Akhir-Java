package controller;

import model.Dosen;
import service.DosenService;

import java.util.List;

/**
 * Controller untuk modul Dosen.
 * Extends BaseController (Inheritance — prinsip OOP).
 *
 * Peran Controller:
 * 1. Menerima input mentah dari View (string dari form)
 * 2. Melakukan pre-processing / logika sederhana
 * 3. Membentuk objek Model
 * 4. Mendelegasikan ke Service layer
 * 5. Mengembalikan pesan hasil ke View
 */
public class DosenController extends BaseController {

    private final DosenService dosenService;

    // Konstanta logika bisnis controller
    private static final int MAX_PANJANG_NIP  = 20;
    private static final int MAX_PANJANG_NAMA = 100;

    public DosenController() {
        this.dosenService = new DosenService();
    }

    /**
     * Logika tambah dosen:
     * - Normalisasi input (controller logic)
     * - Validasi format NIP (controller logic)
     * - Batas panjang karakter (controller logic)
     * - Delegasi ke service untuk validasi bisnis dan persistence
     */
    public String tambahDosen(String nip, String nama, String email, String bidang) {
        try {
            // Pre-processing di controller
            nip    = normalizeKode(nip);
            nama   = normalizeTeks(nama);
            email  = normalizeTeks(email);
            bidang = normalizeTeks(bidang);

            // Logika validasi sederhana di controller
            if (isKosong(nip))    return pesanError("NIP tidak boleh kosong!");
            if (isKosong(nama))   return pesanError("Nama tidak boleh kosong!");
            if (!isEmailValid(email)) return pesanError("Format email tidak valid! Harus mengandung '@' dan '.'");
            if (isKosong(bidang)) return pesanError("Bidang keahlian tidak boleh kosong!");

            if (nip.length() > MAX_PANJANG_NIP)
                return pesanError("NIP maksimal " + MAX_PANJANG_NIP + " karakter!");
            if (nama.length() > MAX_PANJANG_NAMA)
                return pesanError("Nama maksimal " + MAX_PANJANG_NAMA + " karakter!");

            // Normalisasi email ke lowercase
            email = email.toLowerCase();

            // Bentuk objek Model
            Dosen dosen = new Dosen(nip, nama, email, bidang);

            // Delegasi ke Service
            dosenService.tambahDosen(dosen);
            return pesanSukses("Tambah", "Dosen (" + nip + " - " + nama + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Logika update dosen dengan normalisasi yang sama.
     */
    public String updateDosen(String nip, String nama, String email, String bidang) {
        try {
            nip    = normalizeKode(nip);
            nama   = normalizeTeks(nama);
            email  = normalizeTeks(email).toLowerCase();
            bidang = normalizeTeks(bidang);

            if (isKosong(nip))        return pesanError("NIP tidak boleh kosong!");
            if (isKosong(nama))       return pesanError("Nama tidak boleh kosong!");
            if (!isEmailValid(email)) return pesanError("Format email tidak valid!");
            if (isKosong(bidang))     return pesanError("Bidang keahlian tidak boleh kosong!");

            Dosen dosen = new Dosen(nip, nama, email, bidang);
            dosenService.updateDosen(dosen);
            return pesanSukses("Update", "Dosen (" + nip + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Logika hapus dosen: validasi NIP tidak kosong sebelum lanjut.
     */
    public String hapusDosen(String nip) {
        try {
            nip = normalizeKode(nip);
            if (isKosong(nip)) return pesanError("Pilih data di tabel terlebih dahulu!");

            dosenService.hapusDosen(nip);
            return pesanSukses("Hapus", "Dosen (" + nip + ")");

        } catch (Exception e) {
            return pesanError(e.getMessage());
        }
    }

    /**
     * Ambil semua data dosen.
     */
    public List<Dosen> semuaDosen() throws Exception {
        return dosenService.semuaDosen();
    }

    /**
     * Cari dosen: jika keyword kosong tampilkan semua.
     */
    public List<Dosen> cariDosen(String keyword) throws Exception {
        keyword = normalizeTeks(keyword);
        if (isKosong(keyword)) {
            return dosenService.semuaDosen();
        }
        return dosenService.cariDosen(keyword);
    }
}
