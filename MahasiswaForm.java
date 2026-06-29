package ui;

import controller.MahasiswaController;
import model.Mahasiswa;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * View untuk modul Mahasiswa.
 * Menerapkan pagination dengan MahasiswaController.
 *
 * MVC yang diterapkan:
 * - View HANYA menampilkan data dan menerima input
 * - MahasiswaController mengelola state pagination (halaman saat ini, total halaman)
 * - View tidak tahu berapa total halaman — dia bertanya ke controller
 */
public class MahasiswaForm extends JFrame {

    private final MahasiswaController controller = new MahasiswaController();

    private JTextField tfNim, tfNama, tfEmail, tfJurusan, tfAngkatan, tfSearch;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblStatus, lblPaginasi;
    private JButton btnPrev, btnNext, btnFirst, btnLast;

    public MahasiswaForm() {
        initComponents();
        muatHalamanPertama();
        SwingUtilities.invokeLater(() -> { toFront(); requestFocus(); setState(Frame.NORMAL); });
    }

    private void initComponents() {
        setTitle("Manajemen Mahasiswa");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(28, 40, 70)); g.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // TOP BAR
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 30, 55));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        JLabel lblTitle = new JLabel("Manajemen Mahasiswa (Student)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20)); lblTitle.setForeground(Color.WHITE);
        JButton btnBack = makeTopBtn("← Kembali ke Dashboard");
        btnBack.addActionListener(e -> dispose());
        topBar.add(lblTitle, BorderLayout.WEST); topBar.add(btnBack, BorderLayout.EAST);

        // SEARCH BAR
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        searchBar.setBackground(new Color(30, 44, 80));
        searchBar.setBorder(BorderFactory.createEmptyBorder(4, 16, 4, 16));
        JLabel lblCari = new JLabel("🔍 Cari:"); lblCari.setForeground(new Color(180, 200, 230)); lblCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tfSearch = darkField(280, 34);
        JButton btnCari = actionBtn("Cari", new Color(52, 73, 94));
        btnCari.addActionListener(e -> muatDenganKeyword());
        tfSearch.addActionListener(e -> muatDenganKeyword());
        JButton btnReset = actionBtn("Reset", new Color(44, 62, 80));
        btnReset.addActionListener(e -> { tfSearch.setText(""); muatHalamanPertama(); });
        searchBar.add(lblCari); searchBar.add(tfSearch); searchBar.add(btnCari); searchBar.add(btnReset);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topBar, BorderLayout.NORTH); northPanel.add(searchBar, BorderLayout.SOUTH);

        // FORM PANEL
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(22, 34, 62));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        formPanel.setPreferredSize(new Dimension(310, 0));

        JLabel lblFormTitle = new JLabel("Form Data Mahasiswa");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16)); lblFormTitle.setForeground(Color.WHITE); lblFormTitle.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(lblFormTitle); formPanel.add(Box.createVerticalStrut(4));
        JSeparator sep = new JSeparator(); sep.setForeground(new Color(60, 90, 140)); sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        formPanel.add(sep); formPanel.add(Box.createVerticalStrut(16));

        tfNim      = addDarkField(formPanel, "NIM * (angka, 5-15 digit)");
        tfNama     = addDarkField(formPanel, "Nama Lengkap *");
        tfEmail    = addDarkField(formPanel, "Email *");
        tfJurusan  = addDarkField(formPanel, "Jurusan *");
        tfAngkatan = addDarkField(formPanel, "Angkatan * (contoh: 2023)");

        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(sectionLabel("Aksi:"));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("💾 Simpan Data Baru",     new Color(39, 174, 96),  e -> simpan()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("✏️  Update Data Terpilih", new Color(41, 128, 185), e -> update()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("🗑  Hapus Data Terpilih",  new Color(192, 57, 43),  e -> hapus()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("🧹 Bersihkan Form",       new Color(80, 95, 115),  e -> bersih()));
        formPanel.add(Box.createVerticalStrut(16));

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12)); lblStatus.setForeground(new Color(180, 200, 230));
        lblStatus.setAlignmentX(LEFT_ALIGNMENT); lblStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        formPanel.add(lblStatus);

        // TABLE
        String[] cols = {"NIM", "Nama", "Email", "Jurusan", "Angkatan"};
        tableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiForm(); });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(50, 70, 110)));
        scroll.getViewport().setBackground(new Color(28, 42, 75));

        // PAGINATION PANEL
        JPanel paginasiPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        paginasiPanel.setBackground(new Color(20, 32, 60));
        btnFirst = paginBtn("|◀ Pertama");
        btnPrev  = paginBtn("◀ Sebelumnya");
        lblPaginasi = new JLabel("Halaman 1 dari 1");
        lblPaginasi.setForeground(new Color(180, 210, 255)); lblPaginasi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnNext  = paginBtn("Berikutnya ▶");
        btnLast  = paginBtn("Terakhir ▶|");

        btnFirst.addActionListener(e -> { try { tampilkanData(controller.halamanPertama());    updatePaginasiUI(); } catch (Exception ex) { setStatus(ex.getMessage(), false); } });
        btnPrev.addActionListener( e -> { try { tampilkanData(controller.halamanSebelumnya()); updatePaginasiUI(); } catch (Exception ex) { setStatus(ex.getMessage(), false); } });
        btnNext.addActionListener( e -> { try { tampilkanData(controller.halamanBerikutnya()); updatePaginasiUI(); } catch (Exception ex) { setStatus(ex.getMessage(), false); } });
        btnLast.addActionListener( e -> { try { tampilkanData(controller.halamanTerakhir());   updatePaginasiUI(); } catch (Exception ex) { setStatus(ex.getMessage(), false); } });

        paginasiPanel.add(btnFirst); paginasiPanel.add(btnPrev);
        paginasiPanel.add(lblPaginasi);
        paginasiPanel.add(btnNext); paginasiPanel.add(btnLast);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(28, 40, 70));
        tablePanel.add(scroll, BorderLayout.CENTER);
        tablePanel.add(paginasiPanel, BorderLayout.SOUTH);

        root.add(northPanel, BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.WEST);
        root.add(tablePanel, BorderLayout.CENTER);
        add(root);
    }

    // ====== Data Loading — semua lewat controller ======

    private void muatHalamanPertama() {
        try {
            tampilkanData(controller.muatHalaman("", 1));
            updatePaginasiUI();
        } catch (Exception e) { setStatus(e.getMessage(), false); }
    }

    private void muatDenganKeyword() {
        try {
            tampilkanData(controller.muatHalaman(tfSearch.getText().trim(), 1));
            updatePaginasiUI();
        } catch (Exception e) { setStatus(e.getMessage(), false); }
    }

    private void tampilkanData(List<Mahasiswa> list) {
        tableModel.setRowCount(0);
        for (Mahasiswa m : list)
            tableModel.addRow(new Object[]{m.getNim(), m.getNama(), m.getEmail(), m.getJurusan(), m.getAngkatan()});
    }

    /**
     * Controller yang tahu state pagination — View hanya bertanya.
     */
    private void updatePaginasiUI() throws Exception {
        lblPaginasi.setText(controller.getInfoPaginasi());
        btnFirst.setEnabled(controller.bisaKembali());
        btnPrev.setEnabled(controller.bisaKembali());
        btnNext.setEnabled(controller.bisaMaju());
        btnLast.setEnabled(controller.bisaMaju());
        setStatus("Halaman " + controller.getHalamanSaatIni() + " / " + controller.getTotalHalaman(), true);
    }

    // ====== CRUD Actions — semua lewat controller ======

    private void simpan() {
        String result = controller.tambahMahasiswa(
            tfNim.getText(), tfNama.getText(), tfEmail.getText(), tfJurusan.getText(), tfAngkatan.getText()
        );
        boolean sukses = result.startsWith("[SUKSES]");
        setStatus(result, sukses);
        if (sukses) { bersih(); muatHalamanPertama(); }
    }

    private void update() {
        String result = controller.updateMahasiswa(
            tfNim.getText(), tfNama.getText(), tfEmail.getText(), tfJurusan.getText(), tfAngkatan.getText()
        );
        boolean sukses = result.startsWith("[SUKSES]");
        setStatus(result, sukses);
        if (sukses) { bersih(); muatDenganKeyword(); }
    }

    private void hapus() {
        String nim = tfNim.getText().trim();
        if (nim.isEmpty()) { setStatus("[ERROR] Pilih data di tabel terlebih dahulu!", false); return; }
        int c = JOptionPane.showConfirmDialog(this, "Hapus mahasiswa NIM: " + nim + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            String result = controller.hapusMahasiswa(nim);
            boolean sukses = result.startsWith("[SUKSES]");
            setStatus(result, sukses);
            if (sukses) { bersih(); muatDenganKeyword(); }
        }
    }

    private void isiForm() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            tfNim.setText(tableModel.getValueAt(row, 0).toString()); tfNim.setEditable(false);
            tfNama.setText(tableModel.getValueAt(row, 1).toString());
            tfEmail.setText(tableModel.getValueAt(row, 2).toString());
            tfJurusan.setText(tableModel.getValueAt(row, 3).toString());
            tfAngkatan.setText(tableModel.getValueAt(row, 4).toString());
            setStatus("Data dimuat ke form. Pilih aksi.", true);
        }
    }

    private void bersih() {
        tfNim.setText(""); tfNim.setEditable(true);
        tfNama.setText(""); tfEmail.setText(""); tfJurusan.setText(""); tfAngkatan.setText("");
        table.clearSelection(); lblStatus.setText(" ");
    }

    private void setStatus(String msg, boolean ok) {
        lblStatus.setForeground(ok ? new Color(100, 220, 120) : new Color(255, 100, 80));
        lblStatus.setText("<html>" + msg + "</html>");
    }

    // ========== UI Helpers ==========
    private JTextField addDarkField(JPanel p, String label) {
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(new Color(160, 185, 220)); lbl.setAlignmentX(LEFT_ALIGNMENT); p.add(lbl);
        JTextField tf = darkField(Integer.MAX_VALUE, 32); p.add(tf); p.add(Box.createVerticalStrut(8)); return tf;
    }
    private JTextField darkField(int w, int h) {
        JTextField tf = new JTextField();
        tf.setBackground(new Color(35, 52, 90)); tf.setForeground(Color.WHITE); tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(60, 90, 140)), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        tf.setMaximumSize(new Dimension(w, h)); tf.setAlignmentX(LEFT_ALIGNMENT); return tf;
    }
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(120, 160, 210)); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }
    private JButton bigBtn(String text, Color color, java.awt.event.ActionListener al) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13)); btn.setForeground(Color.WHITE);
        btn.setOpaque(false); btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36)); btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.addActionListener(al); return btn;
    }
    private JButton actionBtn(String text, Color color) {
        JButton btn = new JButton(text); btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
    private JButton paginBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(35, 55, 95)); btn.setForeground(new Color(180, 210, 255));
        btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(60, 90, 140)), BorderFactory.createEmptyBorder(5, 12, 5, 12)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
    private JButton makeTopBtn(String text) {
        JButton btn = new JButton(text); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(new Color(180, 200, 230)); btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(80, 110, 160), 1, true), BorderFactory.createEmptyBorder(5, 16, 5, 16)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
    private void styleTable(JTable t) {
        t.setBackground(new Color(28, 42, 75)); t.setForeground(new Color(210, 225, 255));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13)); t.setRowHeight(30); t.setGridColor(new Color(45, 65, 105));
        t.setSelectionBackground(new Color(39, 174, 96)); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(20, 32, 60)); t.getTableHeader().setForeground(new Color(160, 195, 240));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBorder(BorderFactory.createLineBorder(new Color(40, 60, 100)));
    }
}
