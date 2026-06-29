package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    private GraphicsDevice gd;

    public MainFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistem Akademik - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        gd = ge.getDefaultScreenDevice();

        if (gd.isFullScreenSupported()) {
            gd.setFullScreenWindow(this);
        } else {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            setVisible(true);
        }

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "exitFullscreen");
        getRootPane().getActionMap().put("exitFullscreen", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                int confirm = JOptionPane.showConfirmDialog(MainFrame.this,
                    "Keluar dari aplikasi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    gd.setFullScreenWindow(null);
                    System.exit(0);
                }
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(18, 30, 65), 0, getHeight(), new Color(40, 75, 110));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // TOP BAR
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 24, 0, 24));

        JLabel lblWelcome = new JLabel("Selamat datang, Admin");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblWelcome.setForeground(new Color(160, 185, 220));

        JButton btnLogout = new JButton("Keluar");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setForeground(new Color(220, 100, 80));
        btnLogout.setOpaque(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 100, 80, 150), 1, true),
            BorderFactory.createEmptyBorder(4, 14, 4, 14)
        ));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                gd.setFullScreenWindow(null);
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        topBar.add(lblWelcome, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);

        // HEADER
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));

        JPanel logoCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(41, 128, 185, 80));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(100, 180, 255, 120));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(1, 1, getWidth() - 2, getHeight() - 2);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 40));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String t = "SA";
                g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        logoCircle.setOpaque(false);
        logoCircle.setPreferredSize(new Dimension(90, 90));
        logoCircle.setMaximumSize(new Dimension(90, 90));
        logoCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("SISTEM AKADEMIK");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Manajemen Data Mahasiswa, Dosen, Matakuliah & KRS");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(new Color(160, 185, 220));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(logoCircle);
        headerPanel.add(Box.createVerticalStrut(16));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitleLabel);

        // MENU CARDS
        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 24, 24));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 120, 10, 120));

        menuPanel.add(createMenuCard("Mahasiswa",  "CRUD + Pencarian & Pagination", new Color(41, 128, 185), "MHS"));
        menuPanel.add(createMenuCard("Dosen",      "Manajemen Data Dosen",          new Color(39, 174, 96),  "DSN"));
        menuPanel.add(createMenuCard("Matakuliah", "Manajemen Data Matakuliah",     new Color(142, 68, 173), "MK"));
        menuPanel.add(createMenuCard("KRS",        "Kartu Rencana Studi",           new Color(211, 84, 0),   "KRS"));

        // FOOTER
        JLabel footerLabel = new JLabel("Tekan ESC untuk keluar  |  © 2024 Sistem Akademik  |  OOP & Clean Code", SwingConstants.CENTER);
        footerLabel.setForeground(new Color(100, 130, 170));
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 14, 0));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(headerPanel, BorderLayout.NORTH);
        centerPanel.add(menuPanel, BorderLayout.CENTER);

        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(footerLabel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createMenuCard(String title, String subtitle, Color color, String iconText) {
        JPanel card = new JPanel(new BorderLayout()) {
            private boolean hovering = false, pressing = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(
                    color.getRed(), color.getGreen(), color.getBlue(),
                    pressing ? 200 : hovering ? 240 : 210
                ));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillRoundRect(0, 0, getWidth(), 6, 18, 18);
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovering = true; repaint(); setCursor(new Cursor(Cursor.HAND_CURSOR)); }
                    @Override public void mouseExited(MouseEvent e)  { hovering = false; repaint(); }
                    @Override public void mousePressed(MouseEvent e) { pressing = true; repaint(); }
                    @Override public void mouseReleased(MouseEvent e){ pressing = false; repaint(); openForm(title); }
                });
            }
        };
        card.setOpaque(false);

        JPanel iconCircle = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setFont(new Font("Segoe UI", Font.BOLD, iconText.length() > 2 ? 16 : 20));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(iconText, (getWidth() - fm.stringWidth(iconText)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(64, 64));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLbl.setForeground(Color.WHITE);

        JLabel subLbl = new JLabel(subtitle, SwingConstants.CENTER);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(new Color(220, 235, 255));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        subLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        textPanel.add(Box.createVerticalGlue());
        textPanel.add(iconCircle);
        textPanel.add(Box.createVerticalStrut(12));
        textPanel.add(titleLbl);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subLbl);
        textPanel.add(Box.createVerticalGlue());

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private void openForm(String name) {
        // Lepas fullscreen agar form child bisa tampil di depan
        gd.setFullScreenWindow(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JFrame form = null;
        switch (name) {
            case "Mahasiswa":  form = new MahasiswaForm();  break;
            case "Dosen":      form = new DosenForm();      break;
            case "Matakuliah": form = new MatakuliahForm(); break;
            case "KRS":        form = new KRSForm();        break;
        }
        if (form == null) return;

        final JFrame finalForm = form;
        // Tambahkan listener: saat form ditutup, kembalikan MainFrame ke fullscreen
        finalForm.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                setVisible(true);
                SwingUtilities.invokeLater(() -> {
                    gd.setFullScreenWindow(MainFrame.this);
                    toFront();
                    requestFocus();
                });
            }
        });

        finalForm.setVisible(true);
        SwingUtilities.invokeLater(() -> {
            finalForm.toFront();
            finalForm.requestFocus();
            finalForm.setState(Frame.NORMAL);
        });
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("TextField.background",         new Color(35, 52, 90));
            UIManager.put("TextField.foreground",         Color.WHITE);
            UIManager.put("TextField.caretForeground",    Color.WHITE);
            UIManager.put("TextField.selectionBackground",new Color(70, 110, 180));
            UIManager.put("TextField.selectionForeground",Color.WHITE);
            UIManager.put("PasswordField.background",     new Color(35, 52, 90));
            UIManager.put("PasswordField.foreground",     Color.WHITE);
            UIManager.put("ComboBox.background",          new Color(35, 52, 90));
            UIManager.put("ComboBox.foreground",          Color.WHITE);
            UIManager.put("ComboBox.selectionBackground", new Color(52, 80, 130));
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
            UIManager.put("ComboBox.buttonBackground",    new Color(35, 52, 90));
            UIManager.put("List.background",              new Color(35, 52, 90));
            UIManager.put("List.foreground",              Color.WHITE);
            UIManager.put("List.selectionBackground",     new Color(52, 80, 130));
            UIManager.put("List.selectionForeground",     Color.WHITE);
            UIManager.put("ScrollBar.background",         new Color(28, 42, 75));
            UIManager.put("ScrollBar.thumb",              new Color(55, 80, 130));
            UIManager.put("Panel.background",             new Color(28, 40, 70));
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
