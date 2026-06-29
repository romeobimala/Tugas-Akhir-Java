package model;

/**
 * Model class untuk entitas KRS (Kartu Rencana Studi).
 */
public class KRS {
    private int id;
    private String nim;
    private String kodeMk;
    private String tahunAkademik;
    private String nilai;

    // Untuk tampilan JOIN
    private String namaMahasiswa;
    private String namaMatakuliah;
    private int sks;

    public KRS() {}

    public KRS(String nim, String kodeMk, String tahunAkademik, String nilai) {
        this.nim = nim;
        this.kodeMk = kodeMk;
        this.tahunAkademik = tahunAkademik;
        this.nilai = nilai;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getKodeMk() { return kodeMk; }
    public void setKodeMk(String kodeMk) { this.kodeMk = kodeMk; }

    public String getTahunAkademik() { return tahunAkademik; }
    public void setTahunAkademik(String tahunAkademik) { this.tahunAkademik = tahunAkademik; }

    public String getNilai() { return nilai; }
    public void setNilai(String nilai) { this.nilai = nilai; }

    public String getNamaMahasiswa() { return namaMahasiswa; }
    public void setNamaMahasiswa(String namaMahasiswa) { this.namaMahasiswa = namaMahasiswa; }

    public String getNamaMatakuliah() { return namaMatakuliah; }
    public void setNamaMatakuliah(String namaMatakuliah) { this.namaMatakuliah = namaMatakuliah; }

    public int getSks() { return sks; }
    public void setSks(int sks) { this.sks = sks; }
}
