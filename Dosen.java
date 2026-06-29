package model;

/**
 * Model class untuk entitas Dosen.
 */
public class Dosen {
    private String nip;
    private String nama;
    private String email;
    private String bidangKeahlian;

    public Dosen() {}

    public Dosen(String nip, String nama, String email, String bidangKeahlian) {
        this.nip = nip;
        this.nama = nama;
        this.email = email;
        this.bidangKeahlian = bidangKeahlian;
    }

    public String getNip() { return nip; }
    public void setNip(String nip) { this.nip = nip; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBidangKeahlian() { return bidangKeahlian; }
    public void setBidangKeahlian(String bidangKeahlian) { this.bidangKeahlian = bidangKeahlian; }

    @Override
    public String toString() {
        return nip + " - " + nama;
    }
}
