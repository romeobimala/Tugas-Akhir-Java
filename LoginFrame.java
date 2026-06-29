package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Login page sebelum masuk ke dashboard utama.
 */
public class LoginFrame extends JFrame {

    private JTextField tfUsername;
    private JPasswordField tfPassword;
    private JLabel lblError;

    // Kredensial default (bisa dikembangkan dengan database)
    private static final String DEFAULT_USER = "admin";
    private static final String DEFAULT_PASS = "admin123";

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Login - Sistem Akademik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true); // hapus border window untuk tampilan custom
        setSize(420, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(25, 42, 86), 0, getHeight(), new Color(53, 92, 125));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        mainPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 50), 1));

        // Drag to move window
        MouseAdapter drag = new MouseAdapter() {
            private Point start;
            @Override public void mousePressed(MouseEvent e) { start = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - start.x, loc.y + e.getY() - start.y);
            }
        };
        mainPanel.addMouseListener(drag);
        mainPanel.addMouseMotionListener(drag);

        // ── CONTENT PANEL ──────────────────────────────────────
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(40, 45, 40, 45));

        // Logo / icon area
        JPanel logoPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 60));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
            }
        };
        logoPanel.setOpaque(false);
        logoPanel.setPreferredSize(new Dimension(80, 80));
        logoPanel.setMaximumSize(new Dimension(80, 80));
        logoPanel.setLayout(new GridBagLayout());
        JLabel iconLabel = new JLabel("S");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        iconLabel.setForeground(Color.WHITE);
        logoPanel.add(iconLabel);
        logoPanel.setAlignmentX(CENTER_ALIGNMENT);

        // Title
        JLabel lblTitle = new JLabel("Sistem Akademik");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Silakan masuk untuk melanjutkan");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(180, 200, 230));
        lblSub.setAlignmentX(CENTER_ALIGNMENT);

        // Form fields
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setAlignmentX(CENTER_ALIGNMENT);

        // Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setForeground(new Color(180, 200, 230));
        lblUser.setAlignmentX(LEFT_ALIGNMENT);

        tfUsername = new JTextField("admin");
        styleField(tfUsername);

        // Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPass.setForeground(new Color(180, 200, 230));
        lblPass.setAlignmentX(LEFT_ALIGNMENT);

        tfPassword = new JPasswordField("admin123");
        styleField(tfPassword);
        tfPassword.addActionListener(e -> doLogin());

        // Show/hide password checkbox
        JCheckBox cbShow = new JCheckBox("Tampilkan password");
        cbShow.setOpaque(false);
        cbShow.setForeground(new Color(180, 200, 230));
        cbShow.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        cbShow.setAlignmentX(LEFT_ALIGNMENT);
        cbShow.addActionListener(e -> tfPassword.setEchoChar(cbShow.isSelected() ? (char) 0 : '*'));

        // Error label
        lblError = new JLabel(" ");
        lblError.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblError.setForeground(new Color(255, 120, 100));
        lblError.setAlignmentX(CENTER_ALIGNMENT);

        // Login button
        JButton btnLogin = new JButton("MASUK") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(new Color(20, 80, 160));
                else if (getModel().isRollover()) g2.setColor(new Color(50, 130, 220));
                else g2.setColor(new Color(41, 128, 185));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
            }
        };
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin());

        // Hint
        JLabel lblHint = new JLabel("Default: admin / admin123");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblHint.setForeground(new Color(130, 160, 200));
        lblHint.setAlignmentX(CENTER_ALIGNMENT);

        // Close button (X)
        JButton btnClose = new JButton("X");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnClose.setForeground(new Color(180, 200, 230));
        btnClose.setOpaque(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setBorderPainted(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> System.exit(0));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        topBar.setOpaque(false);
        topBar.add(btnClose);

        // Assemble form
        formPanel.add(lblUser);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(tfUsername);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(lblPass);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(tfPassword);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(cbShow);

        // Assemble content
        content.add(logoPanel);
        content.add(Box.createVerticalStrut(16));
        content.add(lblTitle);
        content.add(Box.createVerticalStrut(4));
        content.add(lblSub);
        content.add(Box.createVerticalStrut(30));
        content.add(formPanel);
        content.add(Box.createVerticalStrut(8));
        content.add(lblError);
        content.add(Box.createVerticalStrut(16));
        content.add(btnLogin);
        content.add(Box.createVerticalStrut(12));
        content.add(lblHint);

        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(new Color(35, 52, 90));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 90, 140)),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        tf.setOpaque(true);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setAlignmentX(LEFT_ALIGNMENT);

        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(100, 160, 255)),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(60, 90, 140)),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
                ));
            }
        });
    }

    private void doLogin() {
        String user = tfUsername.getText().trim();
        String pass = new String(tfPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Username dan password tidak boleh kosong!");
            return;
        }

        if (user.equals(DEFAULT_USER) && pass.equals(DEFAULT_PASS)) {
            dispose();
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        } else {
            lblError.setText("Username atau password salah!");
            tfPassword.setText("");
            tfPassword.requestFocus();
        }
    }

    public static void main(String[] args) {
        try {
            // Gunakan Metal LAF agar warna custom tidak di-override sistem
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            // Override warna komponen agar konsisten dengan tema gelap
            UIManager.put("TextField.background",        new Color(35, 52, 90));
            UIManager.put("TextField.foreground",        Color.WHITE);
            UIManager.put("TextField.caretForeground",   Color.WHITE);
            UIManager.put("TextField.selectionBackground", new Color(70, 110, 180));
            UIManager.put("TextField.selectionForeground", Color.WHITE);
            UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 90, 140)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
            UIManager.put("PasswordField.background",    new Color(35, 52, 90));
            UIManager.put("PasswordField.foreground",    Color.WHITE);
            UIManager.put("PasswordField.caretForeground", Color.WHITE);
            UIManager.put("ComboBox.background",         new Color(35, 52, 90));
            UIManager.put("ComboBox.foreground",         Color.WHITE);
            UIManager.put("ComboBox.selectionBackground", new Color(52, 80, 130));
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
            UIManager.put("ComboBox.buttonBackground",   new Color(35, 52, 90));
            UIManager.put("ComboBox.disabledBackground", new Color(28, 42, 75));
            UIManager.put("List.background",             new Color(35, 52, 90));
            UIManager.put("List.foreground",             Color.WHITE);
            UIManager.put("List.selectionBackground",    new Color(52, 80, 130));
            UIManager.put("List.selectionForeground",    Color.WHITE);
            UIManager.put("ScrollBar.background",        new Color(28, 42, 75));
            UIManager.put("ScrollBar.thumb",             new Color(55, 80, 130));
            UIManager.put("ScrollBar.thumbDarkShadow",   new Color(20, 30, 60));
            UIManager.put("ScrollBar.thumbHighlight",    new Color(70, 100, 160));
            UIManager.put("ScrollBar.thumbShadow",       new Color(30, 50, 90));
            UIManager.put("ScrollBar.track",             new Color(22, 34, 62));
            UIManager.put("Panel.background",            new Color(28, 40, 70));
            UIManager.put("OptionPane.background",       new Color(28, 40, 70));
            UIManager.put("OptionPane.messageForeground", Color.WHITE);
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
