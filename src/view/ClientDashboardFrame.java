/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.MatchingService;
import service.ProjectService;

public class ClientDashboardFrame extends JFrame {
    private Client currentClient;
    private ProjectService projectService = new ProjectService();
    private MatchingService matchingService = new MatchingService();

    private CardLayout contentLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(contentLayout);
    private JButton btnNavDash, btnNavBuat, btnNavMatch, btnNavRiwayat;

    // Dashboard components
    private JLabel lblStatAktif, lblStatOpen, lblStatSubmitted, lblStatCompleted;
    private DefaultTableModel modelProyekSaya;
    private JTable tblProyekSaya;
    private List<Project> semuaProyekClient = new ArrayList<>();

    // Buat Proyek components
    private JTextField txtJudul, txtAnggaran, txtDeadline, txtEstimasiJam, txtMileJudul, txtMileBobot;
    private JComboBox<String> cmbKategori;
    private JRadioButton rbFixed, rbHourly;
    private JCheckBox chkJava, chkMySQL, chkUIUX, chkPython, chkWebDev;
    private JTextArea txtDeskripsi;
    private DefaultTableModel modelFormMile;
    private JLabel lblTotalBobot;

    // Smart Matching & Detail Milestone components
    private JComboBox<String> cmbPilihProyek;
    private DefaultTableModel modelMatch, modelMileDetail;
    private JTable tblMatch, tblMileDetail;
    private List<MatchResult> currentMatches = new ArrayList<>();

    // Riwayat components
    private DefaultTableModel modelRiwayat;
    private JTable tblRiwayat;

    public ClientDashboardFrame(Client client) {
        this.currentClient = client;
        setTitle("Smart Freelance D21 - Dashboard Client");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 0));
        root.setBackground(SwingTheme.BG);
        root.setBorder(new EmptyBorder(10, 10, 0, 10));

        root.add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(SwingTheme.BG);
        contentPanel.add(createDashboardView(), "DASHBOARD");
        contentPanel.add(createBuatProyekView(), "BUAT");
        contentPanel.add(createMatchingView(), "MATCHING");
        contentPanel.add(createRiwayatView(), "RIWAYAT");
        root.add(contentPanel, BorderLayout.CENTER);

        root.add(SwingTheme.createStatusBar("Login sebagai: " + client.getEmail() + " (CLIENT)"), BorderLayout.SOUTH);

        add(root);
        refreshAllData();
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(210, 650));
        side.setBackground(SwingTheme.BG);
        side.setBorder(new CompoundBorder(
            SwingTheme.createGroupBorder("Menu"),
            new EmptyBorder(8, 8, 8, 8)
        ));

        JPanel navList = new JPanel(new GridLayout(4, 1, 0, 8));
        navList.setBackground(SwingTheme.BG);

        btnNavDash = SwingTheme.createButton("Dashboard", true);
        btnNavBuat = SwingTheme.createButton("Buat Proyek", false);
        btnNavMatch = SwingTheme.createButton("Smart Matching", false);
        btnNavRiwayat = SwingTheme.createButton("Riwayat Proyek", false);

        btnNavDash.setHorizontalAlignment(SwingConstants.LEFT);
        btnNavBuat.setHorizontalAlignment(SwingConstants.LEFT);
        btnNavMatch.setHorizontalAlignment(SwingConstants.LEFT);
        btnNavRiwayat.setHorizontalAlignment(SwingConstants.LEFT);

        btnNavDash.addActionListener(e -> navigate("DASHBOARD", btnNavDash));
        btnNavBuat.addActionListener(e -> navigate("BUAT", btnNavBuat));
        btnNavMatch.addActionListener(e -> navigate("MATCHING", btnNavMatch));
        btnNavRiwayat.addActionListener(e -> navigate("RIWAYAT", btnNavRiwayat));

        navList.add(btnNavDash);
        navList.add(btnNavBuat);
        navList.add(btnNavMatch);
        navList.add(btnNavRiwayat);

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setBackground(SwingTheme.BG);
        topWrap.add(navList, BorderLayout.NORTH);
        side.add(topWrap, BorderLayout.CENTER);

        // Info Akun & Keluar di bawah
        JPanel bottomWrap = new JPanel();
        bottomWrap.setLayout(new BoxLayout(bottomWrap, BoxLayout.Y_AXIS));
        bottomWrap.setBackground(SwingTheme.BG);

        String namaTampil = (currentClient.getNamaPerusahaan() != null && !currentClient.getNamaPerusahaan().isEmpty())
            ? currentClient.getNamaPerusahaan() : currentClient.getNama();
        JLabel lblNama = new JLabel(namaTampil);
        lblNama.setFont(SwingTheme.FONT_BOLD);
        lblNama.setForeground(SwingTheme.TEXT);

        JLabel lblRole = new JLabel("Peran: Client");
        lblRole.setFont(SwingTheme.FONT_REGULAR);
        lblRole.setForeground(SwingTheme.MUTED);
        lblRole.setBorder(new EmptyBorder(2, 0, 8, 0));

        JButton btnKeluar = SwingTheme.createButton("Keluar", false);
        btnKeluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnKeluar.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        bottomWrap.add(lblNama);
        bottomWrap.add(lblRole);
        bottomWrap.add(btnKeluar);
        side.add(bottomWrap, BorderLayout.SOUTH);

        return side;
    }

    private void navigate(String card, JButton activeBtn) {
        JButton[] all = {btnNavDash, btnNavBuat, btnNavMatch, btnNavRiwayat};
        for (JButton b : all) {
            b.setBackground(b == activeBtn ? SwingTheme.SELECTION : SwingTheme.BTN);
            b.setFont(b == activeBtn ? SwingTheme.FONT_BOLD : SwingTheme.FONT_REGULAR);
        }
        contentLayout.show(contentPanel, card);
        refreshAllData();
    }

    // ==================== 1. VIEW DASHBOARD ====================
    private JPanel createDashboardView() {
        JPanel p = new JPanel(new BorderLayout(10, 12));
        p.setBackground(SwingTheme.BG);
        p.setBorder(new EmptyBorder(6, 10, 10, 6));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 10));
        headerPanel.setBackground(SwingTheme.BG);

        JLabel lblTitle = new JLabel("Dashboard Client");
        lblTitle.setFont(SwingTheme.FONT_TITLE);
        lblTitle.setForeground(SwingTheme.TEXT);
        headerPanel.add(lblTitle, BorderLayout.NORTH);

        JPanel statGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        statGrid.setBackground(SwingTheme.BG);
        lblStatAktif = new JLabel("0");
        lblStatOpen = new JLabel("0");
        lblStatSubmitted = new JLabel("0");
        lblStatCompleted = new JLabel("0");

        statGrid.add(createStatCard("Proyek Aktif", lblStatAktif, SwingTheme.TEXT));
        statGrid.add(createStatCard("Menunggu Matching", lblStatOpen, SwingTheme.TEXT));
        statGrid.add(createStatCard("Milestone Submitted", lblStatSubmitted, SwingTheme.WARN));
        statGrid.add(createStatCard("Proyek Selesai", lblStatCompleted, SwingTheme.OK));
        headerPanel.add(statGrid, BorderLayout.CENTER);
        p.add(headerPanel, BorderLayout.NORTH);

        JPanel tableWrap = new JPanel(new BorderLayout(8, 8));
        tableWrap.setBackground(SwingTheme.BG);
        tableWrap.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Daftar Proyek Saya"), new EmptyBorder(8, 8, 8, 8)));

        modelProyekSaya = new DefaultTableModel(new String[]{"ID", "Judul Proyek", "Freelancer ID", "Deadline", "Progress", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProyekSaya = new JTable(modelProyekSaya);
        SwingTheme.styleTable(tblProyekSaya);
        tableWrap.add(new JScrollPane(tblProyekSaya), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setBackground(SwingTheme.BG);
        JButton btnRefresh = SwingTheme.createButton("Refresh", false);
        btnRefresh.addActionListener(e -> refreshAllData());
        JButton btnLihatDetail = SwingTheme.createButton("Lihat Detail & Matching", false);
        btnLihatDetail.addActionListener(e -> {
            int row = tblProyekSaya.getSelectedRow();
            if (row >= 0 && row < semuaProyekClient.size()) {
                cmbPilihProyek.setSelectedIndex(row);
            }
            navigate("MATCHING", btnNavMatch);
        });
        JButton btnBuatBaru = SwingTheme.createButton("Buat Proyek Baru", false);
        btnBuatBaru.addActionListener(e -> navigate("BUAT", btnNavBuat));

        btnBar.add(btnRefresh);
        btnBar.add(btnLihatDetail);
        btnBar.add(btnBuatBaru);
        tableWrap.add(btnBar, BorderLayout.SOUTH);

        p.add(tableWrap, BorderLayout.CENTER);
        return p;
    }

    private JPanel createStatCard(String title, JLabel valLabel, Color valColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(SwingTheme.BG);
        card.setBorder(new CompoundBorder(SwingTheme.createGroupBorder(title), new EmptyBorder(10, 12, 12, 12)));
        valLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valLabel.setForeground(valColor);
        card.add(valLabel, BorderLayout.CENTER);
        return card;
    }

    // ==================== 2. VIEW BUAT PROYEK & MILESTONE ====================
    private JPanel createBuatProyekView() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(SwingTheme.BG);
        p.setBorder(new EmptyBorder(6, 10, 10, 6));

        JLabel lblTitle = new JLabel("Buat Proyek Baru");
        lblTitle.setFont(SwingTheme.FONT_TITLE);
        lblTitle.setForeground(SwingTheme.TEXT);
        p.add(lblTitle, BorderLayout.NORTH);

        JPanel split = new JPanel(new GridLayout(1, 2, 14, 0));
        split.setBackground(SwingTheme.BG);

        // Kiri: Informasi Proyek
        JPanel leftForm = new JPanel(new GridBagLayout());
        leftForm.setBackground(SwingTheme.BG);
        leftForm.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Informasi Proyek"), new EmptyBorder(10, 12, 10, 12)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        leftForm.add(new JLabel("Judul proyek"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        txtJudul = new JTextField();
        leftForm.add(txtJudul, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        leftForm.add(new JLabel("Kategori"), gbc);
        gbc.gridx = 1;
        cmbKategori = new JComboBox<>(new String[]{"Pengembangan Aplikasi", "Desain UI/UX", "Data & AI", "Web Development"});
        cmbKategori.setBackground(SwingTheme.WHITE);
        leftForm.add(cmbKategori, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        leftForm.add(new JLabel("Tipe proyek"), gbc);
        gbc.gridx = 1;
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        radioPanel.setBackground(SwingTheme.BG);
        rbFixed = new JRadioButton("Fixed Price", true);
        rbHourly = new JRadioButton("Hourly");
        rbFixed.setBackground(SwingTheme.BG);
        rbHourly.setBackground(SwingTheme.BG);
        ButtonGroup bgTipe = new ButtonGroup();
        bgTipe.add(rbFixed); bgTipe.add(rbHourly);
        txtEstimasiJam = new JTextField("0", 5);
        txtEstimasiJam.setEnabled(false);
        rbFixed.addActionListener(e -> txtEstimasiJam.setEnabled(false));
        rbHourly.addActionListener(e -> txtEstimasiJam.setEnabled(true));
        radioPanel.add(rbFixed);
        radioPanel.add(rbHourly);
        radioPanel.add(new JLabel("Jam:"));
        radioPanel.add(txtEstimasiJam);
        leftForm.add(radioPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        leftForm.add(new JLabel("Anggaran (Rp)"), gbc);
        gbc.gridx = 1;
        txtAnggaran = new JTextField();
        leftForm.add(txtAnggaran, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        leftForm.add(new JLabel("Tenggat waktu"), gbc);
        gbc.gridx = 1;
        txtDeadline = new JTextField(LocalDate.now().plusDays(14).format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        leftForm.add(txtDeadline, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        leftForm.add(new JLabel("Skill dibutuhkan"), gbc);
        gbc.gridx = 1;
        JPanel skillPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        skillPanel.setBackground(SwingTheme.BG);
        chkJava = new JCheckBox("Java", true); chkJava.setBackground(SwingTheme.BG);
        chkMySQL = new JCheckBox("MySQL", true); chkMySQL.setBackground(SwingTheme.BG);
        chkUIUX = new JCheckBox("UI/UX"); chkUIUX.setBackground(SwingTheme.BG);
        chkPython = new JCheckBox("Python"); chkPython.setBackground(SwingTheme.BG);
        chkWebDev = new JCheckBox("Web Dev"); chkWebDev.setBackground(SwingTheme.BG);
        skillPanel.add(chkJava); skillPanel.add(chkMySQL); skillPanel.add(chkUIUX);
        skillPanel.add(chkPython); skillPanel.add(chkWebDev);
        leftForm.add(skillPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weighty = 1.0;
        leftForm.add(new JLabel("Deskripsi"), gbc);
        gbc.gridx = 1;
        txtDeskripsi = new JTextArea(4, 20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        txtDeskripsi.setBorder(new LineBorder(SwingTheme.BORDER, 1));
        leftForm.add(new JScrollPane(txtDeskripsi), gbc);

        // Kanan: Milestone Proyek
        JPanel rightMile = new JPanel(new BorderLayout(8, 8));
        rightMile.setBackground(SwingTheme.BG);
        rightMile.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Milestone Proyek"), new EmptyBorder(10, 12, 10, 12)));

        modelFormMile = new DefaultTableModel(new String[]{"No", "Judul Tahap", "Bobot (%)", "Target"}, 0);
        JTable tblFormMile = new JTable(modelFormMile);
        SwingTheme.styleTable(tblFormMile);
        rightMile.add(new JScrollPane(tblFormMile), BorderLayout.CENTER);

        JPanel mileBottom = new JPanel(new BorderLayout(6, 6));
        mileBottom.setBackground(SwingTheme.BG);

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        inputRow.setBackground(SwingTheme.BG);
        inputRow.add(new JLabel("Tahap:"));
        txtMileJudul = new JTextField(14);
        inputRow.add(txtMileJudul);
        inputRow.add(new JLabel("Bobot (%):"));
        txtMileBobot = new JTextField(4);
        inputRow.add(txtMileBobot);

        JButton btnTambahMile = SwingTheme.createButton("Tambah", false);
        btnTambahMile.addActionListener(e -> {
            try {
                String j = txtMileJudul.getText().trim();
                double b = Double.parseDouble(txtMileBobot.getText().trim());
                if (!j.isEmpty() && b > 0) {
                    int no = modelFormMile.getRowCount() + 1;
                    modelFormMile.addRow(new Object[]{no, j, b, txtDeadline.getText()});
                    txtMileJudul.setText(""); txtMileBobot.setText("");
                    hitungTotalBobotForm();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Masukkan nama tahap dan angka bobot yang valid!");
            }
        });

        JButton btnHapusMile = SwingTheme.createButton("Hapus", false);
        btnHapusMile.addActionListener(e -> {
            int r = tblFormMile.getSelectedRow();
            if (r >= 0) {
                modelFormMile.removeRow(r);
                for (int i = 0; i < modelFormMile.getRowCount(); i++) modelFormMile.setValueAt(i + 1, i, 0);
                hitungTotalBobotForm();
            }
        });

        lblTotalBobot = new JLabel("Total bobot: 0 %");
        lblTotalBobot.setFont(SwingTheme.FONT_BOLD);
        lblTotalBobot.setForeground(SwingTheme.WARN);

        inputRow.add(btnTambahMile);
        inputRow.add(btnHapusMile);

        JPanel infoBobotRow = new JPanel(new BorderLayout());
        infoBobotRow.setBackground(SwingTheme.BG);
        JLabel lblHint = new JLabel("Total bobot seluruh milestone harus tepat 100 %.");
        lblHint.setForeground(SwingTheme.MUTED);
        infoBobotRow.add(lblHint, BorderLayout.WEST);
        infoBobotRow.add(lblTotalBobot, BorderLayout.EAST);

        mileBottom.add(inputRow, BorderLayout.NORTH);
        mileBottom.add(infoBobotRow, BorderLayout.SOUTH);
        rightMile.add(mileBottom, BorderLayout.SOUTH);

        split.add(leftForm);
        split.add(rightMile);
        p.add(split, BorderLayout.CENTER);

        // Bottom Buttons
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottomBar.setBackground(SwingTheme.BG);
        JButton btnBatal = SwingTheme.createButton("Batal", false);
        btnBatal.addActionListener(e -> navigate("DASHBOARD", btnNavDash));
        JButton btnSimpan = SwingTheme.createButton("Simpan & Cari Freelancer", false);
        btnSimpan.addActionListener(e -> prosesSimpanProyek());
        bottomBar.add(btnBatal);
        bottomBar.add(btnSimpan);
        p.add(bottomBar, BorderLayout.SOUTH);

        return p;
    }

    private void hitungTotalBobotForm() {
        double total = 0;
        for (int i = 0; i < modelFormMile.getRowCount(); i++) {
            total += Double.parseDouble(modelFormMile.getValueAt(i, 2).toString());
        }
        lblTotalBobot.setText("Total bobot: " + (int) total + " %");
        lblTotalBobot.setForeground(Math.abs(total - 100.0) < 0.01 ? SwingTheme.OK : SwingTheme.WARN);
    }

    private void prosesSimpanProyek() {
        try {
            String judul = txtJudul.getText().trim();
            String desk = "[" + cmbKategori.getSelectedItem() + "] " + txtDeskripsi.getText().trim();
            double budget = Double.parseDouble(txtAnggaran.getText().trim());
            LocalDate deadline = LocalDate.parse(txtDeadline.getText().trim(), DateTimeFormatter.ofPattern("dd-MM-yyyy"));

            List<String> skills = new ArrayList<>();
            if (chkJava.isSelected()) skills.add("Java");
            if (chkMySQL.isSelected()) skills.add("MySQL");
            if (chkUIUX.isSelected()) skills.add("UI/UX");
            if (chkPython.isSelected()) skills.add("Python");
            if (chkWebDev.isSelected()) skills.add("Web Dev");

            Project proj;
            if (rbHourly.isSelected()) {
                int jam = Integer.parseInt(txtEstimasiJam.getText().trim());
                proj = new HourlyProject(0, currentClient.getId(), null, judul, desk, jam, budget, deadline, "OPEN", skills);
            } else {
                proj = new FixedProject(0, currentClient.getId(), null, judul, desk, budget, deadline, "OPEN", skills);
            }

            for (int i = 0; i < modelFormMile.getRowCount(); i++) {
                String mJudul = modelFormMile.getValueAt(i, 1).toString();
                double mBobot = Double.parseDouble(modelFormMile.getValueAt(i, 2).toString());
                proj.tambahMilestone(new Milestone(0, 0, mJudul, mBobot, "PENDING"));
            }

            projectService.buatProyekBaru(proj);
            JOptionPane.showMessageDialog(this, "Proyek berhasil disimpan! Sekarang pilih freelancer rekomendasi.");
            txtJudul.setText(""); txtAnggaran.setText(""); txtDeskripsi.setText("");
            modelFormMile.setRowCount(0); hitungTotalBobotForm();
            navigate("MATCHING", btnNavMatch);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Simpan Proyek", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== 3. VIEW SMART MATCHING & MILESTONE ====================
    private JPanel createMatchingView() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(SwingTheme.BG);
        p.setBorder(new EmptyBorder(6, 10, 10, 6));

        JPanel top = new JPanel(new BorderLayout(10, 6));
        top.setBackground(SwingTheme.BG);
        JLabel lblTitle = new JLabel("Smart Matching & Kontrol Milestone");
        lblTitle.setFont(SwingTheme.FONT_TITLE);
        top.add(lblTitle, BorderLayout.NORTH);

        JPanel selectBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        selectBar.setBackground(SwingTheme.BG);
        selectBar.add(new JLabel("Pilih Proyek:"));
        cmbPilihProyek = new JComboBox<>();
        cmbPilihProyek.setPreferredSize(new Dimension(380, 26));
        cmbPilihProyek.setBackground(SwingTheme.WHITE);
        cmbPilihProyek.addActionListener(e -> loadDetailMatchingDanMilestone());
        selectBar.add(cmbPilihProyek);
        top.add(selectBar, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        JPanel split = new JPanel(new GridLayout(1, 2, 12, 0));
        split.setBackground(SwingTheme.BG);

        // Kiri: Rekomendasi Freelancer
        JPanel leftMatch = new JPanel(new BorderLayout(6, 6));
        leftMatch.setBackground(SwingTheme.BG);
        leftMatch.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Rekomendasi Freelancer (Smart Matching)"), new EmptyBorder(8, 8, 8, 8)));

        modelMatch = new DefaultTableModel(new String[]{"Freelancer", "Skills", "Tarif", "Rating", "Status", "Skor Match"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMatch = new JTable(modelMatch);
        SwingTheme.styleTable(tblMatch);
        leftMatch.add(new JScrollPane(tblMatch), BorderLayout.CENTER);

        JButton btnAssign = SwingTheme.createButton("Tugaskan Freelancer Terpilih", true);
        btnAssign.addActionListener(e -> prosesTugaskan());
        leftMatch.add(btnAssign, BorderLayout.SOUTH);

        // Kanan: Milestone Proyek
        JPanel rightMile = new JPanel(new BorderLayout(6, 6));
        rightMile.setBackground(SwingTheme.BG);
        rightMile.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Approval Milestone Proyek"), new EmptyBorder(8, 8, 8, 8)));

        modelMileDetail = new DefaultTableModel(new String[]{"ID", "Tahapan", "Bobot", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMileDetail = new JTable(modelMileDetail);
        SwingTheme.styleTable(tblMileDetail);
        rightMile.add(new JScrollPane(tblMileDetail), BorderLayout.CENTER);

        JPanel mileBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        mileBtns.setBackground(SwingTheme.BG);
        JButton btnRevisi = SwingTheme.createButton("Minta Revisi", false);
        btnRevisi.addActionListener(e -> ubahMilestone("REVISION"));
        JButton btnApprove = SwingTheme.createButton("Approve Milestone", true);
        btnApprove.addActionListener(e -> ubahMilestone("APPROVED"));
        mileBtns.add(btnRevisi);
        mileBtns.add(btnApprove);
        rightMile.add(mileBtns, BorderLayout.SOUTH);

        split.add(leftMatch);
        split.add(rightMile);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private void loadDetailMatchingDanMilestone() {
        int idx = cmbPilihProyek.getSelectedIndex();
        if (idx < 0 || idx >= semuaProyekClient.size()) return;
        Project proj = semuaProyekClient.get(idx);

        try {
            modelMatch.setRowCount(0);
            currentMatches = matchingService.hitungSmartMatching(proj);
            for (MatchResult mr : currentMatches) {
                Freelancer f = mr.getFreelancer();
                modelMatch.addRow(new Object[]{
                    f.getNama(), String.join(", ", f.getSkills()),
                    String.format("Rp %,.0f", f.getTarif()), f.getRating(),
                    f.getStatus(), mr.getSkorTotal() + "%"
                });
            }

            modelMileDetail.setRowCount(0);
            for (Milestone m : projectService.getMilestonesByProject(proj.getId())) {
                modelMileDetail.addRow(new Object[]{m.getId(), m.getJudul(), m.getBobot() + "%", m.getStatus()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void prosesTugaskan() {
        int idxProj = cmbPilihProyek.getSelectedIndex();
        int idxMatch = tblMatch.getSelectedRow();
        if (idxProj < 0 || idxMatch < 0) {
            JOptionPane.showMessageDialog(this, "Pilih proyek dan freelancer terlebih dahulu!");
            return;
        }
        Project p = semuaProyekClient.get(idxProj);
        if (!"OPEN".equals(p.getStatus())) {
            JOptionPane.showMessageDialog(this, "Proyek ini sudah memiliki freelancer atau selesai.");
            return;
        }
        Freelancer f = currentMatches.get(idxMatch).getFreelancer();
        try {
            projectService.tugaskanFreelancer(p.getId(), f.getId());
            JOptionPane.showMessageDialog(this, "Freelancer " + f.getNama() + " berhasil ditugaskan!");
            refreshAllData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void ubahMilestone(String status) {
        int idxProj = cmbPilihProyek.getSelectedIndex();
        int rowMile = tblMileDetail.getSelectedRow();
        if (idxProj < 0 || rowMile < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris milestone terlebih dahulu!");
            return;
        }
        Project p = semuaProyekClient.get(idxProj);
        int mileId = Integer.parseInt(modelMileDetail.getValueAt(rowMile, 0).toString());
        try {
            projectService.updateStatusMilestone(mileId, p.getId(), status);
            JOptionPane.showMessageDialog(this, "Status milestone diperbarui menjadi " + status);
            refreshAllData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ==================== 4. VIEW RIWAYAT & REVIEW ====================
    private JPanel createRiwayatView() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(SwingTheme.BG);
        p.setBorder(new EmptyBorder(6, 10, 10, 6));

        JLabel lblTitle = new JLabel("Riwayat Proyek & Penilaian Kinerja");
        lblTitle.setFont(SwingTheme.FONT_TITLE);
        p.add(lblTitle, BorderLayout.NORTH);

        JPanel wrap = new JPanel(new BorderLayout(8, 8));
        wrap.setBackground(SwingTheme.BG);
        wrap.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Seluruh Proyek & Review Pasca-Proyek"), new EmptyBorder(8, 8, 8, 8)));

        modelRiwayat = new DefaultTableModel(new String[]{"ID", "Judul Proyek", "Freelancer ID", "Anggaran", "Deadline", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayat = new JTable(modelRiwayat);
        SwingTheme.styleTable(tblRiwayat);
        wrap.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnBar.setBackground(SwingTheme.BG);
        JButton btnReview = SwingTheme.createButton("Beri Rating & Ulasan (Status COMPLETED)", true);
        btnReview.addActionListener(e -> prosesBeriReview());
        btnBar.add(btnReview);
        wrap.add(btnBar, BorderLayout.SOUTH);

        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    private void prosesBeriReview() {
        int r = tblRiwayat.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Pilih proyek yang sudah COMPLETED terlebih dahulu!");
            return;
        }
        Project p = semuaProyekClient.get(r);
        if (!"COMPLETED".equals(p.getStatus()) || p.getFreelancerId() == null) {
            JOptionPane.showMessageDialog(this, "Penilaian hanya untuk proyek berstatus COMPLETED!");
            return;
        }
        String ratingStr = JOptionPane.showInputDialog(this, "Masukkan Rating (1 - 5):", "5");
        if (ratingStr == null) return;
        String komentar = JOptionPane.showInputDialog(this, "Komentar ulasan kinerja:");
        if (komentar == null) return;

        try {
            int rating = Integer.parseInt(ratingStr.trim());
            if (rating < 1 || rating > 5) throw new NumberFormatException();
            projectService.simpanReview(p.getId(), p.getFreelancerId(), rating, komentar);
            JOptionPane.showMessageDialog(this, "Ulasan tersimpan dan rating freelancer diperbarui!");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Rating harus angka bulat 1 sampai 5!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Review", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshAllData() {
        try {
            semuaProyekClient.clear();
            modelProyekSaya.setRowCount(0);
            modelRiwayat.setRowCount(0);
            int prevIdx = cmbPilihProyek.getSelectedIndex();
            cmbPilihProyek.removeAllItems();

            int aktif = 0, open = 0, submitted = 0, completed = 0;

            for (Project p : projectService.getAllProjects()) {
                if (p.getClientId() == currentClient.getId()) {
                    semuaProyekClient.add(p);
                    cmbPilihProyek.addItem("P-" + String.format("%03d", p.getId()) + " | " + p.getJudul() + " (" + p.getStatus() + ")");

                    double prog = 0;
                    for (Milestone m : p.getMilestones()) {
                        if ("APPROVED".equals(m.getStatus())) prog += m.getBobot();
                        if ("SUBMITTED".equals(m.getStatus())) submitted++;
                    }
                    if ("IN_PROGRESS".equals(p.getStatus())) aktif++;
                    if ("OPEN".equals(p.getStatus())) open++;
                    if ("COMPLETED".equals(p.getStatus())) completed++;

                    String fText = p.getFreelancerId() != null ? "Freelancer #" + p.getFreelancerId() : "(belum ditugaskan)";
                    modelProyekSaya.addRow(new Object[]{
                        "P-" + String.format("%03d", p.getId()), p.getJudul(), fText,
                        p.getDeadline(), (int) prog + "%", p.getStatus()
                    });
                    modelRiwayat.addRow(new Object[]{
                        "P-" + String.format("%03d", p.getId()), p.getJudul(), fText,
                        String.format("Rp %,.0f", p.getBudget()), p.getDeadline(), p.getStatus()
                    });
                }
            }

            lblStatAktif.setText(String.valueOf(aktif));
            lblStatOpen.setText(String.valueOf(open));
            lblStatSubmitted.setText(String.valueOf(submitted));
            lblStatCompleted.setText(String.valueOf(completed));

            if (cmbPilihProyek.getItemCount() > 0) {
                cmbPilihProyek.setSelectedIndex(prevIdx >= 0 && prevIdx < cmbPilihProyek.getItemCount() ? prevIdx : 0);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error memuat data: " + ex.getMessage());
        }
    }
}
