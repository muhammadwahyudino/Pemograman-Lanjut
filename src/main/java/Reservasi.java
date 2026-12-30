import java.time.LocalDate;

public class Reservasi {
    private String idReservasi;
    private String namaPasien;
    private String dokter;
    private LocalDate tanggalKunjungan;
    private int biayaKonsultasi;
    private String status;

    public Reservasi(String idReservasi, String namaPasien, String dokter,
                     LocalDate tanggalKunjungan, int biayaKonsultasi, String status) {
        this.idReservasi = idReservasi;
        this.namaPasien = namaPasien;
        this.dokter = dokter;
        this.tanggalKunjungan = tanggalKunjungan;
        this.biayaKonsultasi = biayaKonsultasi;
        this.status = status;
    }

    public String getIdReservasi() { return idReservasi; }
    public String getNamaPasien() { return namaPasien; }
    public String getDokter() { return dokter; }
    public LocalDate getTanggalKunjungan() { return tanggalKunjungan; }
    public int getBiayaKonsultasi() { return biayaKonsultasi; }
    public String getStatus() { return status; }

    public void setNamaPasien(String namaPasien) { this.namaPasien = namaPasien; }
    public void setDokter(String dokter) { this.dokter = dokter; }
    public void setTanggalKunjungan(LocalDate tanggalKunjungan) { this.tanggalKunjungan = tanggalKunjungan; }
    public void setBiayaKonsultasi(int biayaKonsultasi) { this.biayaKonsultasi = biayaKonsultasi; }
    public void setStatus(String status) { this.status = status; }

    public String toCsvRow() {
        return idReservasi + "," +
                namaPasien.replace(",", ";") + "," +
                dokter.replace(",", ";") + "," +
                tanggalKunjungan + "," +
                biayaKonsultasi + "," +
                status;
    }

    public static Reservasi fromCsvRow(String line) {
        String[] parts = line.split(",");
        if (parts.length < 6) return null;
        return new Reservasi(
                parts[0],
                parts[1],
                parts[2],
                LocalDate.parse(parts[3]),
                Integer.parseInt(parts[4]),
                parts[5]
        );
    }
}
