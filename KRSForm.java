package ui;

import controller.KRSController;
import model.KRS;
import model.Mahasiswa;
import model.Matakuliah;
import service.MahasiswaService;
import service.MatakuliahService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * View untuk modul KRS.
 *
 * Logika penting yang dikerjakan KRSController (bukan di sini):
 * - Cek batas 24 SKS per tahun akademik
 * - Cek duplikasi KRS
 * - Validasi format tahun akademik
 * - Validasi nilai (A, B+, dll)
 *
 * View hanya menampilkan hasilnya.
 */
public class KRSForm extends JFrame {

    private final KRSController controller = new KRSController();
    private final MahasiswaService mahasiswaService = new MahasiswaService();
    private final MatakuliahService matakuliahService = new MatakuliahService();

    private JComboBox<String> cbMahasiswa, cbMatakuliah;
    private JTextField tfTahunAkademik, tfNilai, tfSearch;
    private JTextField tfIdSelected; // hidden field simpan id yang dipilih
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblStatus, lblInfoSks;
    private List<Mahasiswa> mahasiswaList;
    private List<Matakuliah> matakuliahList;

    public KRSForm() {
        initComponents();
        loadComboData();
        loadData();
        SwingUtilities.invokeLater(() -> { toFront(); requestFocus(); setState(Frame.NORMAL); });
    }

    private void initComponents() {
        setTitle("Manajemen KRS (Kartu Rencana Studi)");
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
        JLabel lblTitle = new JLabel("Manajemen KRS (Kartu Rencana Studi)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20)); lblTitle.setForeground(Color.WHITE);
        JButton btnBack = makeTopBtn("← Kembali ke Dashboard");
        btnBack.addActionListener(e -> dispose());
        topBar.add(lblTitle, BorderLayout.WEST); topBar.add(btnBack, BorderLayout.EAST);

        // SEARCH BAR
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        searchBar.setBackground(new Color(30, 44, 80));
        searchBar.setBorder(BorderFactory.createEmptyBorder(4, 16, 4, 16));
        JLabel lblCari = new JLabel("🔍 Cari (NIM/Nama/MK/Tahun):"); lblCari.setForeground(new Color(180, 200, 230)); lblCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tfSearch = darkField(280, 34);
        JButton btnCari = actionBtn("Cari", new Color(52, 73, 94));
        btnCari.addActionListener(e -> loadFiltered()); tfSearch.addActionListener(e -> loadFiltered());
        JButton btnReset = actionBtn("Tampilkan Semua", new Color(44, 62, 80));
        btnReset.addActionListener(e -> { tfSearch.setText(""); loadData(); });
        searchBar.add(lblCari); searchBar.add(tfSearch); searchBar.add(btnCari); searchBar.add(btnReset);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topBar, BorderLayout.NORTH); northPanel.add(searchBar, BorderLayout.SOUTH);

        // FORM PANEL
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(22, 34, 62));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        formPanel.setPreferredSize(new Dimension(330, 0));

        JLabel lblFormTitle = new JLabel("Form KRS");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16)); lblFormTitle.setForeground(Color.WHITE); lblFormTitle.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(lblFormTitle); formPanel.add(Box.createVerticalStrut(4));
        JSeparator sep = new JSeparator(); sep.setForeground(new Color(60, 90, 140)); sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        formPanel.add(sep); formPanel.add(Box.createVerticalStrut(16));

        // Mahasiswa Combo
        formPanel.add(makeLabel("Mahasiswa *"));
        cbMahasiswa = darkCombo(); cbMahasiswa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        formPanel.add(cbMahasiswa); formPanel.add(Box.createVerticalStrut(10));

        // Matakuliah Combo
        formPanel.add(makeLabel("Matakuliah *"));
        cbMatakuliah = darkCombo(); cbMatakuliah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        formPanel.add(cbMatakuliah); formPanel.add(Box.createVerticalStrut(10));

        // Info SKS label
        lblInfoSks = new JLabel("Pilih mahasiswa & matakuliah untuk info SKS");
        lblInfoSks.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfoSks.setForeground(new Color(140, 200, 160)); lblInfoSks.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(lblInfoSks); formPanel.add(Box.createVerticalStrut(10));

        tfTahunAkademik = addDarkField(formPanel, "Tahun Akademik * (contoh: 2024/2025)");
        tfNilai         = addDarkField(formPanel, "Nilai (A/A-/B+/B/B-/C+/C/D/E atau kosong)");

        // Hidden field
        tfIdSelected = new JTextField(); tfIdSelected.setVisible(false); formPanel.add(tfIdSelected);

        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(sectionLabel("Aksi:"));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("💾 Daftarkan KRS Baru",    new Color(39, 174, 96),  e -> simpan()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("✏️  Update Nilai / TA",     new Color(41, 128, 185), e -> update()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("🗑  Hapus KRS Terpilih",    new Color(192, 57, 43),  e -> hapus()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("🧹 Bersihkan Form",        new Color(80, 95, 115),  e -> bersih()));
        formPanel.add(Box.createVerticalStrut(16));

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 11)); lblStatus.setForeground(new Color(180, 200, 230));
        lblStatus.setAlignmentX(LEFT_ALIGNMENT); lblStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        formPanel.add(lblStatus);

        // TABLE
        String[] cols = {"ID", "NIM", "Nama Mahasiswa", "Kode MK", "Nama Matakuliah", "SKS", "Tahun Akademik", "Nilai"};
        tableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiForm(); });
        table.getColumnModel().getColumn(0).setPreferredWidth(40);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(50, 70, 110)));
        scroll.getViewport().setBackground(new Color(28, 42, 75));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(28, 40, 70));
        tablePanel.add(scroll, BorderLayout.CENTER);

        root.add(northPanel, BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.WEST);
        root.add(tablePanel, BorderLayout.CENTER);
        add(root);
    }

    private void loadComboData() {
        try {
            mahasiswaList = mahasiswaService.semuaMahasiswa();
            cbMahasiswa.addItem("-- Pilih Mahasiswa --");
            for (Mahasiswa m : mahasiswaList) cbMahasiswa.addItem(m.getNim() + " - " + m.getNama());

            matakuliahList = matakuliahService.semuaMatakuliah();
            cbMatakuliah.addItem("-- Pilih Matakuliah --");
            for (Matakuliah mk : matakuliahList) cbMatakuliah.addItem(mk.getKodeMk() + " - " + mk.getNamaMk() + " (" + mk.getSks() + " SKS)");
        } catch (Exception e) { setStatus("[ERROR] " + e.getMessage(), false); }
    }

    private void loadData() {
        try {
            tableModel.setRowCount(0);
            for (KRS k : controller.semuaKRS())
                tableModel.addRow(new Object[]{k.getId(), k.getNim(), k.getNamaMahasiswa(),
                    k.getKodeMk(), k.getNamaMatakuliah(), k.getSks() + " SKS",
                    k.getTahunAkademik(), k.getNilai() != null ? k.getNilai() : "-"});
            setStatus("Total " + tableModel.getRowCount() + " entri KRS.", true);
        } catch (Exception e) { setStatus(e.getMessage(), false); }
    }

    private void loadFiltered() {
        try {
            tableModel.setRowCount(0);
            String kw = tfSearch.getText().trim();
            List<KRS> list = controller.cariKRS(kw);
            for (KRS k : list)
                tableModel.addRow(new Object[]{k.getId(), k.getNim(), k.getNamaMahasiswa(),
                    k.getKodeMk(), k.getNamaMatakuliah(), k.getSks() + " SKS",
                    k.getTahunAkademik(), k.getNilai() != null ? k.getNilai() : "-"});
            setStatus("Ditemukan " + list.size() + " entri KRS.", true);
        } catch (Exception e) { setStatus(e.getMessage(), false); }
    }

    private void simpan() {
        String nim     = getNimSelected();
        String kodeMk  = getKodeMkSelected();
        String tahun   = tfTahunAkademik.getText();
        String nilai   = tfNilai.getText();

        // Kirim ke controller — controller yang punya semua logika (SKS limit, duplikasi, dll)
        String result = controller.tambahKRS(nim, kodeMk, tahun, nilai);
        boolean sukses = result.startsWith("[SUKSES]");
        setStatus(result, sukses);
        if (sukses) { bersih(); loadData(); }
    }

    private void update() {
        String id     = tfIdSelected.getText();
        String tahun  = tfTahunAkademik.getText();
        String nilai  = tfNilai.getText();
        String result = controller.updateKRS(id, tahun, nilai);
        boolean sukses = result.startsWith("[SUKSES]");
        setStatus(result, sukses);
        if (sukses) { bersih(); loadData(); }
    }

    private void hapus() {
        String id = tfIdSelected.getText();
        if (id.isEmpty()) { setStatus("[ERROR] Pilih data KRS di tabel terlebih dahulu!", false); return; }
        int c = JOptionPane.showConfirmDialog(this, "Hapus KRS ID: " + id + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            String result = controller.hapusKRS(id);
            boolean sukses = result.startsWith("[SUKSES]");
            setStatus(result, sukses);
            if (sukses) { bersih(); loadData(); }
        }
    }

    private void isiForm() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String id   = tableModel.getValueAt(row, 0).toString();
            String nim  = tableModel.getValueAt(row, 1).toString();
            String kodeMk = tableModel.getValueAt(row, 3).toString();
            String tahun= tableModel.getValueAt(row, 6).toString();
            String nilai= tableModel.getValueAt(row, 7).toString();

            tfIdSelected.setText(id);
            tfTahunAkademik.setText(tahun);
            tfNilai.setText(nilai.equals("-") ? "" : nilai);

            // Set combo ke nilai yang sesuai
            pilihCombo(cbMahasiswa, nim);
            pilihCombo(cbMatakuliah, kodeMk);
            cbMahasiswa.setEnabled(false);
            cbMatakuliah.setEnabled(false);

            setStatus("KRS ID " + id + " dimuat. Hanya Nilai dan Tahun Akademik yang dapat diubah.", true);
        }
    }

    private void bersih() {
        tfIdSelected.setText(""); tfTahunAkademik.setText(""); tfNilai.setText("");
        cbMahasiswa.setSelectedIndex(0); cbMahasiswa.setEnabled(true);
        cbMatakuliah.setSelectedIndex(0); cbMatakuliah.setEnabled(true);
        lblInfoSks.setText("Pilih mahasiswa & matakuliah untuk info SKS");
        table.clearSelection(); lblStatus.setText(" ");
    }

    private String getNimSelected() {
        int idx = cbMahasiswa.getSelectedIndex();
        if (idx <= 0 || mahasiswaList == null || idx > mahasiswaList.size()) return "";
        return mahasiswaList.get(idx - 1).getNim();
    }

    private String getKodeMkSelected() {
        int idx = cbMatakuliah.getSelectedIndex();
        if (idx <= 0 || matakuliahList == null || idx > matakuliahList.size()) return "";
        return matakuliahList.get(idx - 1).getKodeMk();
    }

    private void pilihCombo(JComboBox<String> cb, String kode) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).startsWith(kode)) { cb.setSelectedIndex(i); return; }
        }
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
    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(new Color(160, 185, 220)); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }
    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(120, 160, 210)); l.setAlignmentX(LEFT_ALIGNMENT); return l;
    }
    private JComboBox<String> darkCombo() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setBackground(new Color(35, 52, 90)); cb.setForeground(Color.WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 12)); cb.setAlignmentX(LEFT_ALIGNMENT);
        cb.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer() {
            @Override public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? new Color(52, 80, 130) : new Color(35, 52, 90));
                setForeground(Color.WHITE); setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8)); return this;
            }
        }); return cb;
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
    private JButton makeTopBtn(String text) {
        JButton btn = new JButton(text); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(new Color(180, 200, 230)); btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(80, 110, 160), 1, true), BorderFactory.createEmptyBorder(5, 16, 5, 16)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); return btn;
    }
    private void styleTable(JTable t) {
        t.setBackground(new Color(28, 42, 75)); t.setForeground(new Color(210, 225, 255));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13)); t.setRowHeight(30); t.setGridColor(new Color(45, 65, 105));
        t.setSelectionBackground(new Color(41, 128, 185)); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(20, 32, 60)); t.getTableHeader().setForeground(new Color(160, 195, 240));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBorder(BorderFactory.createLineBorder(new Color(40, 60, 100)));
    }
}
