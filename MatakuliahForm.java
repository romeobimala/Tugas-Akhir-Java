package ui;

import controller.MatakuliahController;
import model.Dosen;
import model.Matakuliah;
import service.DosenService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * View untuk modul Matakuliah (Course).
 * Semua input dikirim ke MatakuliahController — View tidak punya logika bisnis.
 */
public class MatakuliahForm extends JFrame {

    private final MatakuliahController controller = new MatakuliahController();
    private final DosenService dosenService = new DosenService();

    private JTextField tfKode, tfNama, tfSks, tfSemester, tfSearch;
    private JComboBox<String> cbDosen;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblStatus;
    private List<Dosen> dosenList;

    public MatakuliahForm() {
        initComponents();
        loadDosenCombo();
        loadData();
        SwingUtilities.invokeLater(() -> { toFront(); requestFocus(); setState(Frame.NORMAL); });
    }

    private void initComponents() {
        setTitle("Manajemen Matakuliah (Course)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) { g.setColor(new Color(28, 40, 70)); g.fillRect(0, 0, getWidth(), getHeight()); }
        };

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 30, 55));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        JLabel lblTitle = new JLabel("Manajemen Matakuliah (Course)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20)); lblTitle.setForeground(Color.WHITE);
        JButton btnBack = makeTopBtn("← Kembali ke Dashboard");
        btnBack.addActionListener(e -> dispose());
        topBar.add(lblTitle, BorderLayout.WEST); topBar.add(btnBack, BorderLayout.EAST);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        searchBar.setBackground(new Color(30, 44, 80));
        searchBar.setBorder(BorderFactory.createEmptyBorder(4, 16, 4, 16));
        JLabel lblCari = new JLabel("🔍 Cari:"); lblCari.setForeground(new Color(180, 200, 230)); lblCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tfSearch = darkField(300, 34);
        JButton btnCari = actionBtn("Cari", new Color(52, 73, 94));
        btnCari.addActionListener(e -> loadFiltered()); tfSearch.addActionListener(e -> loadFiltered());
        JButton btnReset = actionBtn("Tampilkan Semua", new Color(44, 62, 80));
        btnReset.addActionListener(e -> { tfSearch.setText(""); loadData(); });
        searchBar.add(lblCari); searchBar.add(tfSearch); searchBar.add(btnCari); searchBar.add(btnReset);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topBar, BorderLayout.NORTH); northPanel.add(searchBar, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(22, 34, 62));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        formPanel.setPreferredSize(new Dimension(310, 0));

        JLabel lblFormTitle = new JLabel("Form Data Matakuliah");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16)); lblFormTitle.setForeground(Color.WHITE); lblFormTitle.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(lblFormTitle); formPanel.add(Box.createVerticalStrut(4));
        JSeparator sep = new JSeparator(); sep.setForeground(new Color(60, 90, 140)); sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        formPanel.add(sep); formPanel.add(Box.createVerticalStrut(16));

        tfKode     = addDarkField(formPanel, "Kode MK *");
        tfNama     = addDarkField(formPanel, "Nama Matakuliah *");
        tfSks      = addDarkField(formPanel, "SKS * (1-6)");
        tfSemester = addDarkField(formPanel, "Semester * (1-8)");

        JLabel lblDosen = new JLabel("Dosen Pengampu *");
        lblDosen.setFont(new Font("Segoe UI", Font.PLAIN, 11)); lblDosen.setForeground(new Color(160, 185, 220)); lblDosen.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(lblDosen);
        cbDosen = new JComboBox<>(); cbDosen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbDosen.setBackground(new Color(35, 52, 90)); cbDosen.setForeground(Color.WHITE); cbDosen.setAlignmentX(LEFT_ALIGNMENT);
        cbDosen.setRenderer(new javax.swing.plaf.basic.BasicComboBoxRenderer() {
            @Override public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? new Color(52, 80, 130) : new Color(35, 52, 90));
                setForeground(Color.WHITE); setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8)); return this;
            }
        });
        formPanel.add(cbDosen); formPanel.add(Box.createVerticalStrut(20));

        formPanel.add(sectionLabel("Aksi:"));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("💾 Simpan Data Baru",     new Color(142, 68, 173), e -> simpan()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("✏️  Update Data Terpilih", new Color(41, 128, 185), e -> update()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("🗑  Hapus Data Terpilih",  new Color(192, 57, 43),  e -> hapus()));
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(bigBtn("🧹 Bersihkan Form",       new Color(80, 95, 115),  e -> bersih()));
        formPanel.add(Box.createVerticalStrut(16));

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12)); lblStatus.setForeground(new Color(180, 200, 230));
        lblStatus.setAlignmentX(LEFT_ALIGNMENT); lblStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        formPanel.add(lblStatus);

        String[] cols = {"Kode MK", "Nama Matakuliah", "SKS", "Semester", "Dosen Pengampu"};
        tableModel = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        table = new JTable(tableModel);
        styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiForm(); });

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

    private void loadDosenCombo() {
        try {
            dosenList = dosenService.semuaDosen();
            cbDosen.addItem("-- Pilih Dosen --");
            for (Dosen d : dosenList) cbDosen.addItem(d.getNip() + " - " + d.getNama());
        } catch (Exception e) { setStatus(e.getMessage(), false); }
    }

    private void loadData() {
        try {
            tableModel.setRowCount(0);
            for (Matakuliah m : controller.semuaMatakuliah())
                tableModel.addRow(new Object[]{m.getKodeMk(), m.getNamaMk(), m.getSks(), m.getSemester(), m.getNamaDosen()});
            setStatus("Total " + tableModel.getRowCount() + " matakuliah.", true);
        } catch (Exception e) { setStatus(e.getMessage(), false); }
    }

    private void loadFiltered() {
        try {
            tableModel.setRowCount(0);
            String kw = tfSearch.getText().trim();
            List<Matakuliah> list = controller.cariMatakuliah(kw);
            for (Matakuliah m : list)
                tableModel.addRow(new Object[]{m.getKodeMk(), m.getNamaMk(), m.getSks(), m.getSemester(), m.getNamaDosen()});
            setStatus("Ditemukan " + list.size() + " matakuliah.", true);
        } catch (Exception e) { setStatus(e.getMessage(), false); }
    }

    private void simpan() {
        String nipDosen = getNipDosenSelected();
        String result = controller.tambahMatakuliah(
            tfKode.getText(), tfNama.getText(), tfSks.getText(), tfSemester.getText(), nipDosen
        );
        boolean sukses = result.startsWith("[SUKSES]");
        setStatus(result, sukses);
        if (sukses) { bersih(); loadData(); }
    }

    private void update() {
        String nipDosen = getNipDosenSelected();
        String result = controller.updateMatakuliah(
            tfKode.getText(), tfNama.getText(), tfSks.getText(), tfSemester.getText(), nipDosen
        );
        boolean sukses = result.startsWith("[SUKSES]");
        setStatus(result, sukses);
        if (sukses) { bersih(); loadData(); }
    }

    private void hapus() {
        String kode = tfKode.getText().trim();
        if (kode.isEmpty()) { setStatus("[ERROR] Pilih data di tabel terlebih dahulu!", false); return; }
        int c = JOptionPane.showConfirmDialog(this, "Hapus matakuliah kode: " + kode + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            String result = controller.hapusMatakuliah(kode);
            boolean sukses = result.startsWith("[SUKSES]");
            setStatus(result, sukses);
            if (sukses) { bersih(); loadData(); }
        }
    }

    private void isiForm() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            tfKode.setText(tableModel.getValueAt(row, 0).toString()); tfKode.setEditable(false);
            tfNama.setText(tableModel.getValueAt(row, 1).toString());
            tfSks.setText(tableModel.getValueAt(row, 2).toString());
            tfSemester.setText(tableModel.getValueAt(row, 3).toString());
            String namaDosen = tableModel.getValueAt(row, 4) != null ? tableModel.getValueAt(row, 4).toString() : "";
            for (int i = 0; i < cbDosen.getItemCount(); i++) {
                if (cbDosen.getItemAt(i).contains(namaDosen)) { cbDosen.setSelectedIndex(i); break; }
            }
            setStatus("Data dimuat. Pilih aksi.", true);
        }
    }

    private String getNipDosenSelected() {
        int idx = cbDosen.getSelectedIndex();
        if (idx <= 0 || dosenList == null || idx > dosenList.size()) return "-- Pilih Dosen --";
        return dosenList.get(idx - 1).getNip();
    }

    private void bersih() {
        tfKode.setText(""); tfKode.setEditable(true);
        tfNama.setText(""); tfSks.setText(""); tfSemester.setText("");
        cbDosen.setSelectedIndex(0); table.clearSelection(); lblStatus.setText(" ");
    }

    private void setStatus(String msg, boolean ok) {
        lblStatus.setForeground(ok ? new Color(100, 220, 120) : new Color(255, 100, 80));
        lblStatus.setText("<html>" + msg + "</html>");
    }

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
    private JLabel sectionLabel(String text) { JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 13)); l.setForeground(new Color(120, 160, 210)); l.setAlignmentX(LEFT_ALIGNMENT); return l; }
    private JButton bigBtn(String text, Color color, java.awt.event.ActionListener al) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.brighter() : color); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8); super.paintComponent(g);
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
        t.setSelectionBackground(new Color(142, 68, 173)); t.setSelectionForeground(Color.WHITE);
        t.getTableHeader().setBackground(new Color(20, 32, 60)); t.getTableHeader().setForeground(new Color(160, 195, 240));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setBorder(BorderFactory.createLineBorder(new Color(40, 60, 100)));
    }
}
