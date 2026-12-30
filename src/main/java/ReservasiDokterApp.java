import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReservasiDokterApp extends JFrame {
    private List<Reservasi> daftarReservasi;
    private List<String> riwayatAktivitas = new ArrayList<>();

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    // Komponen Dashboard
    private JLabel lblTotalReservasi = new JLabel("0");
    private JLabel lblTerjadwal = new JLabel("0");

    // Komponen List Data
    private DefaultTableModel tableModel;
    private JTable tableReservasi;
    private JTextField txtSearch = new JTextField(15);
    private JComboBox<String> cmbSort = new JComboBox<>(new String[]{
            "Urutkan: Tanggal (Terdekat)",
            "Urutkan: Nama Pasien (A-Z)",
            "Urutkan: Biaya (Tertinggi)"
    });

    // Komponen Form Input/Edit
    private JLabel lblFormTitle = new JLabel("Buat Reservasi Dokter Baru");
    private JTextField txtId = new JTextField(15);
    private JTextField txtNamaPasien = new JTextField(15);
    private JComboBox<String> cmbDokter = new JComboBox<>(new String[]{
            "dr. Andi Pratama (Poli Umum)",
            "drg. Sari Wulandari (Poli Gigi)",
            "dr. Budi Santoso, Sp.A (Poli Anak)",
            "dr. Dina Kartika, Sp.KK (Poli Kulit)"
    });
    private JTextField txtTanggal = new JTextField(15);
    private JTextField txtBiaya = new JTextField(15);
    private JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Terjadwal", "Selesai", "Batal"});
    private boolean isEditMode = false;

    // Komponen Laporan/History
    private JTextArea txtAreaHistory = new JTextArea();

    public ReservasiDokterApp() {
        daftarReservasi = FileManager.loadData();
        catatHistory("Sistem dibuka. Memuat " + daftarReservasi.size() + " data reservasi.");

        setTitle("Klinik Sehat - Sistem Pemesanan Reservasi Dokter");
        setSize(960, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        // 4 Halaman Utama
        mainPanel.add(createDashboardPanel(), "DASHBOARD");
        mainPanel.add(createListPanel(), "LIST");
        mainPanel.add(createFormPanel(), "FORM");
        mainPanel.add(createReportPanel(), "REPORT");

        add(mainPanel, BorderLayout.CENTER);
        refreshAllViews();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(15, 118, 110)); // Teal Medis
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setLayout(new GridLayout(6, 1, 10, 12));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));

        JLabel title = new JLabel("KLINIK SEHAT", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        sidebar.add(title);

        JButton btnDash = createNavButton("Dashboard");
        JButton btnList = createNavButton("Daftar Reservasi");
        JButton btnForm = createNavButton("Buat Reservasi");
        JButton btnReport = createNavButton("Laporan & History");

        btnDash.addActionListener(e -> { refreshAllViews(); cardLayout.show(mainPanel, "DASHBOARD"); });
        btnList.addActionListener(e -> { refreshTable(daftarReservasi); cardLayout.show(mainPanel, "LIST"); });
        btnForm.addActionListener(e -> { resetForm(); cardLayout.show(mainPanel, "FORM"); });
        btnReport.addActionListener(e -> { refreshHistory(); cardLayout.show(mainPanel, "REPORT"); });

        sidebar.add(btnDash);
        sidebar.add(btnList);
        sidebar.add(btnForm);
        sidebar.add(btnReport);

        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(17, 94, 89));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        return btn;
    }

    // HALAMAN 1: DASHBOARD
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.setBackground(new Color(240, 253, 250));

        JLabel header = new JLabel("Dashboard Pemesanan Reservasi Dokter");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.setForeground(new Color(19, 78, 74));
        panel.add(header, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        cardsPanel.setOpaque(false);

        cardsPanel.add(createStatCard("Total Semua Reservasi", lblTotalReservasi, new Color(2, 132, 199)));
        cardsPanel.add(createStatCard("Antrean Terjadwal", lblTerjadwal, new Color(13, 148, 136)));

        panel.add(cardsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color bgColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bgColor);
        card.setPreferredSize(new Dimension(260, 130));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.PLAIN, 15));

        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 42));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // HALAMAN 2: LIST DATA (SEARCH, SORT, EDIT, DELETE)
    private JPanel createListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSearch = new JButton("Cari");
        topBar.add(new JLabel("Cari Pasien/Dokter:"));
        topBar.add(txtSearch);
        topBar.add(btnSearch);
        topBar.add(cmbSort);

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Nama Pasien", "Dokter & Poli", "Tanggal", "Biaya (Rp)", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tableReservasi = new JTable(tableModel);
        tableReservasi.setRowHeight(26);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnEdit = new JButton("Edit Reservasi");
        JButton btnDelete = new JButton("Hapus Reservasi");
        btnDelete.setBackground(new Color(220, 38, 38));
        btnDelete.setForeground(Color.WHITE);

        bottomBar.add(btnEdit);
        bottomBar.add(btnDelete);

        // Searching
        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText().trim().toLowerCase();
            List<Reservasi> filtered = new ArrayList<>();
            for (Reservasi r : daftarReservasi) {
                if (r.getNamaPasien().toLowerCase().contains(keyword) ||
                        r.getDokter().toLowerCase().contains(keyword)) {
                    filtered.add(r);
                }
            }
            refreshTable(filtered);
        });

        // Sorting dengan Comparator
        cmbSort.addActionListener(e -> {
            int idx = cmbSort.getSelectedIndex();
            if (idx == 0) {
                daftarReservasi.sort(Comparator.comparing(Reservasi::getTanggalKunjungan));
            } else if (idx == 1) {
                daftarReservasi.sort(Comparator.comparing(Reservasi::getNamaPasien, String.CASE_INSENSITIVE_ORDER));
            } else {
                daftarReservasi.sort(Comparator.comparingInt(Reservasi::getBiayaKonsultasi).reversed());
            }
            refreshTable(daftarReservasi);
        });

        // Edit
        btnEdit.addActionListener(e -> {
            int row = tableReservasi.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris reservasi yang ingin diedit!");
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            for (Reservasi r : daftarReservasi) {
                if (r.getIdReservasi().equals(id)) {
                    isEditMode = true;
                    lblFormTitle.setText("Edit Data Reservasi");
                    txtId.setText(r.getIdReservasi());
                    txtId.setEditable(false);
                    txtNamaPasien.setText(r.getNamaPasien());
                    cmbDokter.setSelectedItem(r.getDokter());
                    txtTanggal.setText(r.getTanggalKunjungan().toString());
                    txtBiaya.setText(String.valueOf(r.getBiayaKonsultasi()));
                    cmbStatus.setSelectedItem(r.getStatus());
                    cardLayout.show(mainPanel, "FORM");
                    break;
                }
            }
        });

        // Delete
        btnDelete.addActionListener(e -> {
            int row = tableReservasi.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris reservasi yang ingin dihapus!");
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            daftarReservasi.removeIf(r -> r.getIdReservasi().equals(id));
            FileManager.saveData(daftarReservasi);
            catatHistory("Menghapus reservasi ID: " + id);
            refreshAllViews();
            JOptionPane.showMessageDialog(this, "Reservasi berhasil dihapus!");
        });

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(tableReservasi), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    // HALAMAN 3: FORM INPUT / EDIT
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        lblFormTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        panel.add(lblFormTitle, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridLayout(7, 2, 10, 12));
        formGrid.add(new JLabel("ID Reservasi (Contoh: RSV001):")); formGrid.add(txtId);
        formGrid.add(new JLabel("Nama Pasien:")); formGrid.add(txtNamaPasien);
        formGrid.add(new JLabel("Pilih Dokter & Poli:")); formGrid.add(cmbDokter);
        formGrid.add(new JLabel("Tanggal Kunjungan (YYYY-MM-DD):")); formGrid.add(txtTanggal);
        formGrid.add(new JLabel("Biaya Konsultasi (Angka, Rp):")); formGrid.add(txtBiaya);
        formGrid.add(new JLabel("Status Reservasi:")); formGrid.add(cmbStatus);

        JButton btnSimpan = new JButton("Simpan Reservasi");
        btnSimpan.setBackground(new Color(15, 118, 110));
        btnSimpan.setForeground(Color.WHITE);
        JButton btnReset = new JButton("Reset Form");

        formGrid.add(btnReset);
        formGrid.add(btnSimpan);

        btnReset.addActionListener(e -> resetForm());

        btnSimpan.addActionListener(e -> {
            String id = txtId.getText().trim();
            String nama = txtNamaPasien.getText().trim();
            String dokter = (String) cmbDokter.getSelectedItem();
            String tanggalStr = txtTanggal.getText().trim();
            String biayaStr = txtBiaya.getText().trim();
            String status = (String) cmbStatus.getSelectedItem();

            if (id.isEmpty() || nama.isEmpty() || tanggalStr.isEmpty() || biayaStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua field wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Exception Handling 1: Validasi format tanggal
            LocalDate tanggal;
            try {
                tanggal = LocalDate.parse(tanggalStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Format tanggal salah! Gunakan YYYY-MM-DD (contoh: 2026-12-30).", "Error Tanggal", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Exception Handling 2: Validasi angka biaya
            int biaya;
            try {
                biaya = Integer.parseInt(biayaStr);
                if (biaya < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Biaya konsultasi harus berupa angka positif!", "Error Biaya", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (isEditMode) {
                for (Reservasi r : daftarReservasi) {
                    if (r.getIdReservasi().equals(id)) {
                        r.setNamaPasien(nama);
                        r.setDokter(dokter);
                        r.setTanggalKunjungan(tanggal);
                        r.setBiayaKonsultasi(biaya);
                        r.setStatus(status);
                        break;
                    }
                }
                catatHistory("Memperbarui reservasi ID: " + id + " (" + status + ")");
            } else {
                for (Reservasi r : daftarReservasi) {
                    if (r.getIdReservasi().equalsIgnoreCase(id)) {
                        JOptionPane.showMessageDialog(this, "ID Reservasi sudah terdaftar!", "Duplikat", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                daftarReservasi.add(new Reservasi(id, nama, dokter, tanggal, biaya, status));
                catatHistory("Menambahkan reservasi baru: " + nama + " ke " + dokter);
            }

            FileManager.saveData(daftarReservasi);
            refreshAllViews();
            resetForm();
            JOptionPane.showMessageDialog(this, "Data reservasi berhasil disimpan ke data_reservasi.csv!");
            cardLayout.show(mainPanel, "LIST");
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(formGrid, BorderLayout.NORTH);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // HALAMAN 4: LAPORAN & HISTORY
    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Laporan Ringkasan & Riwayat Aktivitas");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        txtAreaHistory.setEditable(false);
        txtAreaHistory.setFont(new Font("Monospaced", Font.PLAIN, 13));

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtAreaHistory), BorderLayout.CENTER);
        return panel;
    }

    private void resetForm() {
        isEditMode = false;
        lblFormTitle.setText("Buat Reservasi Dokter Baru");
        txtId.setText("");
        txtId.setEditable(true);
        txtNamaPasien.setText("");
        cmbDokter.setSelectedIndex(0);
        txtTanggal.setText(LocalDate.now().toString());
        txtBiaya.setText("150000");
        cmbStatus.setSelectedIndex(0);
    }

    private void refreshTable(List<Reservasi> data) {
        tableModel.setRowCount(0);
        for (Reservasi r : data) {
            tableModel.addRow(new Object[]{
                    r.getIdReservasi(),
                    r.getNamaPasien(),
                    r.getDokter(),
                    r.getTanggalKunjungan(),
                    r.getBiayaKonsultasi(),
                    r.getStatus()
            });
        }
    }

    private void refreshHistory() {
        long terjadwal = daftarReservasi.stream().filter(r -> r.getStatus().equals("Terjadwal")).count();
        long selesai = daftarReservasi.stream().filter(r -> r.getStatus().equals("Selesai")).count();
        long batal = daftarReservasi.stream().filter(r -> r.getStatus().equals("Batal")).count();

        StringBuilder sb = new StringBuilder();
        sb.append("=== RINGKASAN RESERVASI ===\n");
        sb.append("Total Reservasi : ").append(daftarReservasi.size()).append("\n");
        sb.append("- Terjadwal     : ").append(terjadwal).append("\n");
        sb.append("- Selesai       : ").append(selesai).append("\n");
        sb.append("- Batal         : ").append(batal).append("\n\n");
        sb.append("=== RIWAYAT AKTIVITAS SESI INI ===\n");
        for (String log : riwayatAktivitas) {
            sb.append(log).append("\n");
        }
        txtAreaHistory.setText(sb.toString());
    }

    private void refreshAllViews() {
        long terjadwal = daftarReservasi.stream().filter(r -> r.getStatus().equals("Terjadwal")).count();
        lblTotalReservasi.setText(String.valueOf(daftarReservasi.size()));
        lblTerjadwal.setText(String.valueOf(terjadwal));
        refreshTable(daftarReservasi);
        refreshHistory();
    }

    private void catatHistory(String pesan) {
        String waktu = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        riwayatAktivitas.add("[" + waktu + "] " + pesan);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReservasiDokterApp().setVisible(true));
    }
}