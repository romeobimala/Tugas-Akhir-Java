package controller;

/**
 * Abstract base controller yang menjadi fondasi OOP untuk semua controller.
 * Menerapkan prinsip OOP: Abstraksi dan Inheritance.
 *
 * Peran Controller dalam MVC:
 * - Menerima input dari View (UI)
 * - Memproses logika sederhana sebelum diteruskan ke Service
 * - Mengembalikan hasil ke View
 *
 * @author SistemAkademik
 */
public abstract class BaseController {

    /**
     * Method template untuk memformat pesan sukses secara konsisten.
     */
    protected String pesanSukses(String operasi, String entitas) {
        return "[SUKSES] " + operasi + " data " + entitas + " berhasil!";
    }

    /**
     * Method template untuk memformat pesan error secara konsisten.
     */
    protected String pesanError(String detail) {
        return "[ERROR] " + detail;
    }

    /**
     * Validasi string tidak boleh kosong — logika umum dipakai semua controller.
     */
    protected boolean isKosong(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Validasi format email dasar.
     */
    protected boolean isEmailValid(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    /**
     * Normalisasi input string: trim dan uppercase untuk kode-kode tertentu.
     */
    protected String normalizeKode(String kode) {
        return kode == null ? "" : kode.trim().toUpperCase();
    }

    /**
     * Normalisasi input string: trim saja.
     */
    protected String normalizeTeks(String teks) {
        return teks == null ? "" : teks.trim();
    }
}
