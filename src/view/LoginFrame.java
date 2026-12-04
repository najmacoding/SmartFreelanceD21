package view;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.*;
import model.*;
import service.AuthService;

public class LoginFrame extends JFrame {
    private AuthService authService = new AuthService();

    private JButton btnTabLogin, btnTabRegister;
    private JPanel cardFormPanel;
    private CardLayout formCardLayout;

    // Login
    private JTextField txtLoginEmail;
    private JPasswordField txtLoginPass;
    private JComboBox<String> cmbLoginRole;

    // Register
    private JTextField txtRegNama, txtRegEmail, txtRegExtra1, txtRegExtra2;
    private JPasswordField txtRegPass;
    private JComboBox<String> cmbRegRole;
    private JLabel lblExtra1, lblExtra2;

    public LoginFrame() {
        setTitle("Smart Freelance D21 - Login");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2, 20, 0));
        root.setBackground(SwingTheme.BG);
        root.setBorder(new EmptyBorder(15, 15, 15, 15));

        root.add(createLeftInfoPanel());
        root.add(createRightAuthPanel());

        add(root);
    }

    private JPanel createLeftInfoPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(SwingTheme.BG);
        outer.setBorder(SwingTheme.createGroupBorder("Tentang Aplikasi"));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(SwingTheme.WHITE);
        inner.setBorder(new CompoundBorder(
            new LineBorder(SwingTheme.BORDER, 1),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel lblTitle = new JLabel("Smart Freelance and Project Matching System");
        lblTitle.setFont(SwingTheme.FONT_SUBTITLE);
        lblTitle.setForeground(SwingTheme.TEXT);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><body style='width:350px; margin-top:8px;'>Aplikasi desktop untuk mencocokkan proyek dengan freelancer berdasarkan skor kecocokan (Smart Matching).</body></html>");
        lblDesc.setFont(SwingTheme.FONT_REGULAR);
        lblDesc.setForeground(SwingTheme.TEXT);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFiturTitle = new JLabel("<html><div style='margin-top:14px;'><b>Fitur utama:</b></div></html>");
        lblFiturTitle.setFont(SwingTheme.FONT_BOLD);
        lblFiturTitle.setForeground(SwingTheme.TEXT);
        lblFiturTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFiturList = new JLabel(
            "<html><div style='line-height:1.7; margin-top:4px;'>" +
            "- Registrasi dan login multi-peran (Client, Freelancer, Admin)<br>" +
            "- Pembuatan proyek dan pelacakan milestone<br>" +
            "- Smart Matching dengan rincian skor kecocokan<br>" +
            "- Penilaian kinerja (rating dan ulasan) pasca-proyek" +
            "</div></html>"
        );
        lblFiturList.setFont(SwingTheme.FONT_REGULAR);
        lblFiturList.setForeground(SwingTheme.TEXT);
        lblFiturList.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKelompokTitle = new JLabel("<html><div style='margin-top:16px;'><b>Dikembangkan oleh:</b></div></html>");
        lblKelompokTitle.setFont(SwingTheme.FONT_BOLD);
        lblKelompokTitle.setForeground(SwingTheme.TEXT);
        lblKelompokTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKelompokList = new JLabel(
            "<html><div style='line-height:1.7; margin-top:4px; color:#6E6E6E;'>" +
            "1. Diwanti Najma Tsaqib (257006111107)<br>" +
            "2. Nazwa Khoerunnisa Hendriansyah  (257006111110)<br>" +
            "3. Alia Zirlyanti Aripin (257006111111)<br>" +
            "Informatika — UAS Pemrograman Berorientasi Objek" +
            "</div></html>"
        );
        lblKelompokList.setFont(SwingTheme.FONT_REGULAR);
        lblKelompokList.setAlignmentX(Component.LEFT_ALIGNMENT);

        inner.add(lblTitle);
        inner.add(lblDesc);
        inner.add(lblFiturTitle);
        inner.add(lblFiturList);
        inner.add(lblKelompokTitle);
        inner.add(lblKelompokList);
        inner.add(Box.createVerticalGlue());

        JPanel padWrap = new JPanel(new BorderLayout());
        padWrap.setBackground(SwingTheme.BG);
        padWrap.setBorder(new EmptyBorder(12, 12, 12, 12));
        padWrap.add(inner, BorderLayout.CENTER);

        outer.add(padWrap, BorderLayout.CENTER);
        return outer;
    }

    private JPanel createRightAuthPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(SwingTheme.BG);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(SwingTheme.BG);
        content.setPreferredSize(new Dimension(440, 390));

        JLabel lblBrand = new JLabel("SMART FREELANCE");
        lblBrand.setFont(SwingTheme.FONT_TITLE);
        lblBrand.setForeground(SwingTheme.TEXT);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Silakan login atau daftar untuk melanjutkan");
        lblSub.setFont(SwingTheme.FONT_REGULAR);
        lblSub.setForeground(SwingTheme.MUTED);
        lblSub.setBorder(new EmptyBorder(4, 0, 12, 0));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Switch Button Login / Register
        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabBar.setBackground(SwingTheme.BG);
        tabBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnTabLogin = SwingTheme.createButton("Login", true);
        btnTabRegister = SwingTheme.createButton("Register", false);
        tabBar.add(btnTabLogin);
        tabBar.add(btnTabRegister);

        formCardLayout = new CardLayout();
        cardFormPanel = new JPanel(formCardLayout);
        cardFormPanel.setBackground(SwingTheme.BG);
        cardFormPanel.setBorder(new CompoundBorder(
            new EmptyBorder(8, 0, 0, 0),
            new CompoundBorder(new LineBorder(SwingTheme.BORDER, 1), new EmptyBorder(18, 20, 18, 20))
        ));
        cardFormPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardFormPanel.add(buildLoginForm(), "LOGIN");
        cardFormPanel.add(buildRegisterForm(), "REGISTER");

        btnTabLogin.addActionListener(e -> switchTab(true));
        btnTabRegister.addActionListener(e -> switchTab(false));

        content.add(lblBrand);
        content.add(lblSub);
        content.add(tabBar);
        content.add(cardFormPanel);

        wrapper.add(content);
        return wrapper;
    }

    private void switchTab(boolean isLogin) {
        btnTabLogin.setBackground(isLogin ? SwingTheme.SELECTION : SwingTheme.BTN);
        btnTabLogin.setFont(isLogin ? SwingTheme.FONT_BOLD : SwingTheme.FONT_REGULAR);
        btnTabRegister.setBackground(!isLogin ? SwingTheme.SELECTION : SwingTheme.BTN);
        btnTabRegister.setFont(!isLogin ? SwingTheme.FONT_BOLD : SwingTheme.FONT_REGULAR);
        formCardLayout.show(cardFormPanel, isLogin ? "LOGIN" : "REGISTER");
    }

    private JPanel buildLoginForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(SwingTheme.BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        p.add(new JLabel("Email"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        txtLoginEmail = new JTextField();
        txtLoginEmail.setPreferredSize(new Dimension(220, 26));
        p.add(txtLoginEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        p.add(new JLabel("Password"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        txtLoginPass = new JPasswordField();
        txtLoginPass.setPreferredSize(new Dimension(220, 26));
        p.add(txtLoginPass, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        p.add(new JLabel("Masuk sebagai"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        cmbLoginRole = new JComboBox<>(new String[]{"Client", "Freelancer", "Admin"});
        cmbLoginRole.setBackground(SwingTheme.WHITE);
        p.add(cmbLoginRole, gbc);

        gbc.gridx = 1; gbc.gridy = 3;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        btnRow.setBackground(SwingTheme.BG);
        JButton btnReset = SwingTheme.createButton("Reset", false);
        btnReset.addActionListener(e -> { txtLoginEmail.setText(""); txtLoginPass.setText(""); });
        JButton btnMasuk = SwingTheme.createButton("Masuk", true);
        btnMasuk.addActionListener(e -> prosesLogin());
        btnRow.add(btnReset);
        btnRow.add(btnMasuk);
        p.add(btnRow, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
        linkRow.setBackground(SwingTheme.BG);
        JLabel lblBelum = new JLabel("Belum punya akun?");
        lblBelum.setForeground(SwingTheme.MUTED);
        JLabel lblDaftar = new JLabel("<html><u>Daftar di sini</u></html>");
        lblDaftar.setForeground(SwingTheme.LINK);
        lblDaftar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblDaftar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { switchTab(false); }
        });
        linkRow.add(lblBelum);
        linkRow.add(lblDaftar);
        p.add(linkRow, gbc);

        return p;
    }

    private JPanel buildRegisterForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(SwingTheme.BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        p.add(new JLabel("Daftar sebagai"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        cmbRegRole = new JComboBox<>(new String[]{"CLIENT", "FREELANCER"});
        cmbRegRole.setBackground(SwingTheme.WHITE);
        cmbRegRole.addActionListener(e -> updateRegExtra());
        p.add(cmbRegRole, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        p.add(new JLabel("Nama Lengkap"), gbc);
        gbc.gridx = 1;
        txtRegNama = new JTextField();
        p.add(txtRegNama, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        p.add(new JLabel("Email"), gbc);
        gbc.gridx = 1;
        txtRegEmail = new JTextField();
        p.add(txtRegEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        p.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        txtRegPass = new JPasswordField();
        p.add(txtRegPass, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        lblExtra1 = new JLabel("Nama Perusahaan");
        p.add(lblExtra1, gbc);
        gbc.gridx = 1;
        txtRegExtra1 = new JTextField();
        p.add(txtRegExtra1, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        lblExtra2 = new JLabel("Tarif (Rp)");
        lblExtra2.setVisible(false);
        p.add(lblExtra2, gbc);
        gbc.gridx = 1;
        txtRegExtra2 = new JTextField();
        txtRegExtra2.setVisible(false);
        p.add(txtRegExtra2, gbc);

        gbc.gridx = 1; gbc.gridy = 6;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        btnRow.setBackground(SwingTheme.BG);
        JButton btnDaftar = SwingTheme.createButton("Daftar Akun", true);
        btnDaftar.addActionListener(e -> prosesRegister());
        btnRow.add(btnDaftar);
        p.add(btnRow, gbc);

        return p;
    }

    private void updateRegExtra() {
        boolean isF = "FREELANCER".equals(cmbRegRole.getSelectedItem());
        lblExtra1.setText(isF ? "Skills (pisah koma)" : "Nama Perusahaan");
        lblExtra2.setVisible(isF);
        txtRegExtra2.setVisible(isF);
    }

    private void prosesLogin() {
        try {
            String email = txtLoginEmail.getText();
            String pass = new String(txtLoginPass.getPassword());
            String selectedRole = cmbLoginRole.getSelectedItem().toString().toUpperCase();

            User user = authService.login(email, pass);
            if (!user.getRole().equalsIgnoreCase(selectedRole)) {
                JOptionPane.showMessageDialog(this, "Akun ini terdaftar sebagai " + user.getRole() + ", bukan " + selectedRole + "!", "Peran Tidak Sesuai", JOptionPane.WARNING_MESSAGE);
                return;
            }

            this.dispose();
            if (user instanceof Client) {
                new ClientDashboardFrame((Client) user).setVisible(true);
            } else if (user instanceof Freelancer) {
                new FreelancerDashboardFrame((Freelancer) user).setVisible(true);
            } else if (user instanceof Admin) {
                new AdminDashboardFrame((Admin) user).setVisible(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesRegister() {
        try {
            String role = (String) cmbRegRole.getSelectedItem();
            String nama = txtRegNama.getText().trim();
            String email = txtRegEmail.getText().trim();
            String pass = new String(txtRegPass.getPassword()).trim();

            if ("CLIENT".equals(role)) {
                authService.registerClient(nama, email, pass, txtRegExtra1.getText().trim());
            } else {
                double tarif = Double.parseDouble(txtRegExtra2.getText().trim());
                authService.registerFreelancer(nama, email, pass, txtRegExtra1.getText().trim(), tarif);
            }
            JOptionPane.showMessageDialog(this, "Registrasi berhasil! Silakan login.");
            switchTab(true);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Tarif harus berupa angka!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registrasi Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}