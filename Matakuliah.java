package model;

/**
 * Model class untuk entitas Matakuliah.
 */
public class Matakuliah {
    private String kodeMk;
    private String namaMk;
    private int sks;
    private int semester;
    private String nipDosen;
    private String namaDosen; // untuk JOIN query

    public Matakuliah() {}

    public Matakuliah(String kodeMk, String namaMk, int sks, int semester, String nipDosen) {
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.sks = sks;
        this.semester = semester;
        this.nipDosen = nipDosen;
    }

    public String getKodeMk() { return kodeMk; }
    public void setKodeMk(String kodeMk) { this.kodeMk = kodeMk; }

    public String getNamaMk() { return namaMk; }
    public void setNamaMk(String namaMk) { this.namaMk = namaMk; }

    public int getSks() { return sks; }
    public void setSks(int sks) { this.sks = sks; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public String getNipDosen() { return nipDosen; }
    public void setNipDosen(String nipDosen) { this.nipDosen = nipDosen; }

    public String getNamaDosen() { return namaDosen; }
    public void setNamaDosen(String namaDosen) { this.namaDosen = namaDosen; }

    @Override
    public String toString() {
        return kodeMk + " - " + namaMk;
    }
}
