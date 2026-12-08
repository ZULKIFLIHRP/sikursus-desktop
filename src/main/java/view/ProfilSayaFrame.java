package view;

import Model.User;
import dao.UserProfileDao;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.UserProfile;
import util.UserSession;

public class ProfilSayaFrame extends JFrame {

    private static final Color BG_PAGE = new Color(248, 250, 252);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BLUE_PRIMARY = new Color(37, 99, 235);
    private static final Color BLUE_HOVER = new Color(29, 78, 216);
    private static final Color BLUE_SOFT = new Color(239, 246, 255);
    private static final Color BORDER_BLUE_SOFT = new Color(147, 197, 253);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_LIGHT = new Color(226, 232, 240);

    private static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_BTN = new Font("Segoe UI", Font.BOLD, 12);

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private UserProfile aktifProfile;
    private String pathFotoTerpilih = "";
    private char defaultEchoChar;

    private JLabel lblUsernameVal;
    private JLabel lblRoleVal;
    private JLabel lblStatusVal;
    private JLabel lblFotoPreview;
    private JLabel lblPathFoto;

    private JTextField txtNamaLengkap;
    private JTextField txtEmail;
    private JTextField txtNoHp;

    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasiPassword;

    private JToggleButton btnTampilkanSandi;
    private JButton btnPilihFoto;
    private JButton btnSimpanProfil;
    private JButton btnSimpanPerubahan;

    public ProfilSayaFrame() {
        initUI();
        setLocationRelativeTo(null);
        muatProfilDariSession();
    }

    private void initUI() {
        setTitle("Profil Saya - SIKURSUS DESKTOP");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(740, 670);
        setMinimumSize(new Dimension(680, 560));
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_PAGE);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(BG_PAGE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(20, 24, 24, 24));

        content.add(buildProfilCard());
        content.add(Box.createVerticalStrut(16));
        content.add(buildPasswordCard());

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_CARD);
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel lblTitle = new JLabel("Profil Saya");
        lblTitle.setFont(FONT_BRAND);
        lblTitle.setForeground(TEXT_DARK);

        JLabel lblSubtitle = new JLabel("Kelola informasi akun dan keamanan password Anda");
        lblSubtitle.setFont(FONT_SMALL);
        lblSubtitle.setForeground(TEXT_MUTED);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(lblTitle);
        left.add(Box.createVerticalStrut(2));
        left.add(lblSubtitle);

        JLabel lblBadge = new JLabel("AKUN SAYA");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBadge.setForeground(BLUE_PRIMARY);
        lblBadge.setBackground(BLUE_SOFT);
        lblBadge.setOpaque(true);
        lblBadge.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE_SOFT, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        header.add(left, BorderLayout.WEST);
        header.add(lblBadge, BorderLayout.EAST);
        return header;
    }

    private JPanel buildProfilCard() {
        JPanel card = createCard("Informasi & Edit Profil");
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel body = new JPanel(new BorderLayout(24, 0));
        body.setOpaque(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        lblUsernameVal = createInfoBadge("-");
        lblRoleVal = createInfoBadge("-");
        lblStatusVal = createInfoBadge("-");

        txtNamaLengkap = createTextField();
        txtEmail = createTextField();
        txtNoHp = createTextField();

        int row = 0;
        addFormRow(formPanel, row++, "Username", lblUsernameVal);
        addFormRow(formPanel, row++, "Role", lblRoleVal);
        addFormRow(formPanel, row++, "Status Akun", lblStatusVal);
        addFormRow(formPanel, row++, "Nama Lengkap", txtNamaLengkap);
        addFormRow(formPanel, row++, "Email", txtEmail);
        addFormRow(formPanel, row++, "No. HP", txtNoHp);

        btnSimpanProfil = createPrimaryButton("Simpan Profil");
        btnSimpanProfil.addActionListener(e -> handleSimpanProfil());

        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.gridx = 1;
        gbcBtn.gridy = row;
        gbcBtn.anchor = GridBagConstraints.WEST;
        gbcBtn.insets = new Insets(10, 0, 0, 0);
        formPanel.add(btnSimpanProfil, gbcBtn);

        JPanel fotoPanel = buildFotoPanel();

        body.add(formPanel, BorderLayout.CENTER);
        body.add(fotoPanel, BorderLayout.EAST);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFotoPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(160, 195));

        lblFotoPreview = new JLabel("Tanpa Foto", SwingConstants.CENTER);
        lblFotoPreview.setFont(FONT_SMALL);
        lblFotoPreview.setForeground(TEXT_MUTED);
        lblFotoPreview.setBackground(BG_PAGE);
        lblFotoPreview.setOpaque(true);
        lblFotoPreview.setPreferredSize(new Dimension(120, 120));
        lblFotoPreview.setMaximumSize(new Dimension(120, 120));
        lblFotoPreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblFotoPreview.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(4, 4, 4, 4)
        ));

        btnPilihFoto = createSecondaryButton("Pilih Foto");
        btnPilihFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPilihFoto.addActionListener(e -> handlePilihFoto());

        lblPathFoto = new JLabel("Belum ada foto dipilih", SwingConstants.CENTER);
        lblPathFoto.setFont(FONT_SMALL);
        lblPathFoto.setForeground(TEXT_MUTED);
        lblPathFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPathFoto.setMaximumSize(new Dimension(156, 20));

        panel.add(lblFotoPreview);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnPilihFoto);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblPathFoto);
        return panel;
    }

    private JPanel buildPasswordCard() {
        JPanel card = createCard("Ganti Password");
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        txtPasswordLama = createPasswordField();
        txtPasswordBaru = createPasswordField();
        txtKonfirmasiPassword = createPasswordField();
        defaultEchoChar = txtPasswordLama.getEchoChar();

        btnTampilkanSandi = new JToggleButton("Tampilkan Sandi");
        btnTampilkanSandi.setFont(FONT_BTN);
        btnTampilkanSandi.setForeground(BLUE_PRIMARY);
        btnTampilkanSandi.setBackground(BLUE_SOFT);
        btnTampilkanSandi.setFocusPainted(false);
        btnTampilkanSandi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTampilkanSandi.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE_SOFT, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        btnTampilkanSandi.addActionListener(e -> toggleTampilkanSandi());

        int row = 0;
        addFormRow(formPanel, row++, "Password Lama", txtPasswordLama);
        addFormRow(formPanel, row++, "Password Baru", txtPasswordBaru);
        addFormRow(formPanel, row++, "Konfirmasi Password Baru", txtKonfirmasiPassword);

        btnSimpanPerubahan = createPrimaryButton("Simpan Perubahan");
        btnSimpanPerubahan.addActionListener(e -> handleGantiPassword());

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actionRow.setOpaque(false);
        actionRow.add(btnSimpanPerubahan);

        JPanel toggleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toggleWrap.setOpaque(false);
        toggleWrap.add(btnTampilkanSandi);
        actionRow.add(toggleWrap);

        JLabel lblHint = new JLabel("Password baru tidak boleh kosong dan tidak boleh sama dengan password lama.");
        lblHint.setFont(FONT_SMALL);
        lblHint.setForeground(TEXT_MUTED);
        lblHint.setBorder(new EmptyBorder(0, 6, 0, 0));
        actionRow.add(lblHint);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 0, 0, 0);
        formPanel.add(actionRow, gbc);

        card.add(formPanel, BorderLayout.CENTER);
        return card;
    }

    private void toggleTampilkanSandi() {
        boolean terlihat = btnTampilkanSandi.isSelected();
        char echo = terlihat ? (char) 0 : defaultEchoChar;
        txtPasswordLama.setEchoChar(echo);
        txtPasswordBaru.setEchoChar(echo);
        txtKonfirmasiPassword.setEchoChar(echo);
        btnTampilkanSandi.setText(terlihat ? "Sembunyikan Sandi" : "Tampilkan Sandi");
        btnTampilkanSandi.setBackground(terlihat ? BORDER_BLUE_SOFT : BLUE_SOFT);
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(16, 20, 18, 20)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_SECTION);
        lblTitle.setForeground(BLUE_PRIMARY);
        lblTitle.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_LIGHT),
                new EmptyBorder(0, 0, 8, 0)
        ));

        card.add(lblTitle, BorderLayout.NORTH);
        return card;
    }

    private void addFormRow(JPanel panel, int row, String labelText, Component field) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = row;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(5, 0, 5, 16);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_DARK);
        lbl.setPreferredSize(new Dimension(150, 24));
        panel.add(lbl, gbcLabel);

        GridBagConstraints gbcField = new GridBagConstraints();
        gbcField.gridx = 1;
        gbcField.gridy = row;
        gbcField.weightx = 1.0;
        gbcField.fill = GridBagConstraints.HORIZONTAL;
        gbcField.insets = new Insets(5, 0, 5, 0);
        panel.add(field, gbcField);
    }

    private JLabel createInfoBadge(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_DARK);
        lbl.setBackground(BG_PAGE);
        lbl.setOpaque(true);
        lbl.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return lbl;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_INPUT);
        tf.setForeground(TEXT_DARK);
        tf.setBackground(BG_CARD);
        tf.setPreferredSize(new Dimension(240, 32));
        tf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return tf;
    }

    private JPasswordField createPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(FONT_INPUT);
        pf.setForeground(TEXT_DARK);
        pf.setBackground(BG_CARD);
        pf.setPreferredSize(new Dimension(240, 32));
        pf.setBorder(new CompoundBorder(
                new LineBorder(BORDER_LIGHT, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return pf;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setForeground(Color.WHITE);
        btn.setBackground(BLUE_PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(BLUE_HOVER);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(BLUE_PRIMARY);
            }
        });
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setForeground(BLUE_PRIMARY);
        btn.setBackground(BLUE_SOFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_BLUE_SOFT, 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        return btn;
    }

    private void muatProfilDariSession() {
        User sessionUser = UserSession.getCurrentUser();
        if (sessionUser == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Session user belum ditemukan. Silakan login terlebih dahulu.",
                    "Peringatan Session",
                    JOptionPane.WARNING_MESSAGE
            );
            dispose();
            return;
        }

        try {
            UserProfile dbProfile = userProfileDao.findById(sessionUser.getIdUser());
            if (dbProfile != null) {
                aktifProfile = dbProfile;
            } else {
                aktifProfile = new UserProfile();
                aktifProfile.setIdUser(sessionUser.getIdUser());
                aktifProfile.setUsername(sessionUser.getUsername());
                aktifProfile.setRole(sessionUser.getRole());
                aktifProfile.setAktif(sessionUser.isAktif());
            }

            lblUsernameVal.setText(nvl(aktifProfile.getUsername()));
            lblRoleVal.setText(nvl(aktifProfile.getRole()));

            boolean aktif = aktifProfile.isAktif();
            lblStatusVal.setText(aktif ? "AKTIF" : "NONAKTIF");
            lblStatusVal.setForeground(aktif ? new Color(21, 128, 61) : new Color(185, 28, 28));

            txtNamaLengkap.setText(nvl(aktifProfile.getNamaLengkap()));
            txtEmail.setText(nvl(aktifProfile.getEmail()));
            txtNoHp.setText(nvl(aktifProfile.getNoHp()));

            pathFotoTerpilih = nvl(aktifProfile.getFotoProfil());
            tampilkanFoto(pathFotoTerpilih);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data profil: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tampilkanFoto(String path) {
        if (path != null && !path.trim().isEmpty()) {
            File file = new File(path.trim());
            if (file.exists() && file.isFile()) {
                ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                Image scaled = icon.getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
                lblFotoPreview.setIcon(new ImageIcon(scaled));
                lblFotoPreview.setText("");
                lblPathFoto.setText(file.getName());
                lblPathFoto.setToolTipText(file.getAbsolutePath());
                return;
            }
        }
        lblFotoPreview.setIcon(null);
        lblFotoPreview.setText("Tanpa Foto");
        lblPathFoto.setText("Belum ada foto dipilih");
        lblPathFoto.setToolTipText(null);
    }

    private void handlePilihFoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, PNG, JPEG)", "jpg", "jpeg", "png"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            pathFotoTerpilih = selected.getAbsolutePath();
            tampilkanFoto(pathFotoTerpilih);
        }
    }

    private void handleSimpanProfil() {
        if (aktifProfile == null) {
            return;
        }

        String namaLengkap = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (namaLengkap.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nama lengkap wajib diisi!",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            txtNamaLengkap.requestFocusInWindow();
            return;
        }

        aktifProfile.setNamaLengkap(namaLengkap);
        aktifProfile.setEmail(email);
        aktifProfile.setNoHp(noHp);
        aktifProfile.setFotoProfil(pathFotoTerpilih);

        try {
            if (userProfileDao.updateProfil(aktifProfile)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Profil berhasil diperbarui!",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Profil gagal diperbarui!",
                        "Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan profil: " + e.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleGantiPassword() {
        if (aktifProfile == null) {
            return;
        }

        char[] passwordLama = txtPasswordLama.getPassword();
        char[] passwordBaru = txtPasswordBaru.getPassword();
        char[] konfirmasiPassword = txtKonfirmasiPassword.getPassword();

        try {
            if (passwordLama.length == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password lama wajib diisi!",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );
                txtPasswordLama.requestFocusInWindow();
                return;
            }

            if (passwordBaru.length == 0 || new String(passwordBaru).trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Password baru tidak boleh kosong!",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );
                txtPasswordBaru.requestFocusInWindow();
                return;
            }

            if (!Arrays.equals(passwordBaru, konfirmasiPassword)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Konfirmasi password baru tidak sama!",
                        "Peringatan",
                        JOptionPane.WARNING_MESSAGE
                );
                txtKonfirmasiPassword.requestFocusInWindow();
                return;
            }

            boolean berhasil = userProfileDao.gantiPassword(
                    aktifProfile.getIdUser(),
                    passwordLama,
                    passwordBaru
            );

            if (berhasil) {
                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasiPassword.setText("");
                JOptionPane.showMessageDialog(
                        this,
                        "Password berhasil diubah!",
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Password gagal diubah!",
                        "Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validasi Gagal",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengubah password: " + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            Arrays.fill(passwordLama, '\0');
            Arrays.fill(passwordBaru, '\0');
            Arrays.fill(konfirmasiPassword, '\0');
        }
    }

    private String nvl(String val) {
        return val != null ? val : "";
    }
}