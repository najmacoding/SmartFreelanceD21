/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.ProjectService;

public class FreelancerDashboardFrame extends JFrame {
    private Freelancer currentFreelancer;
    private ProjectService projectService = new ProjectService();

    private JTable tblProyek, tblMilestone;
    private DefaultTableModel modelProyek, modelMilestone;
    private List<Project> proyekSaya = new ArrayList<>();

    public FreelancerDashboardFrame(Freelancer freelancer) {
        this.currentFreelancer = freelancer;
        setTitle("Smart Freelance D21 - Dashboard Freelancer");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 0));
        root.setBackground(SwingTheme.BG);
        root.setBorder(new EmptyBorder(10, 10, 0, 10));

        // Sidebar Kiri
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(210, 650));
        side.setBackground(SwingTheme.BG);
        side.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Menu"), new EmptyBorder(8, 8, 8, 8)));

        JButton btnNav = SwingTheme.createButton("Proyek & Milestone", true);
        btnNav.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel topSide = new JPanel(new BorderLayout());
        topSide.setBackground(SwingTheme.BG);
        topSide.add(btnNav, BorderLayout.NORTH);
        side.add(topSide, BorderLayout.CENTER);

        JPanel botSide = new JPanel();
        botSide.setLayout(new BoxLayout(botSide, BoxLayout.Y_AXIS));
        botSide.setBackground(SwingTheme.BG);
        JLabel lblNama = new JLabel(freelancer.getNama());
        lblNama.setFont(SwingTheme.FONT_BOLD);
        JLabel lblRating = new JLabel("Rating: " + freelancer.getRating() + " (" + freelancer.getTotalUlasan() + " ulasan)");
        lblRating.setForeground(SwingTheme.MUTED);
        lblRating.setBorder(new EmptyBorder(2, 0, 8, 0));
        JButton btnKeluar = SwingTheme.createButton("Keluar", false);
        btnKeluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnKeluar.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        botSide.add(lblNama); botSide.add(lblRating); botSide.add(btnKeluar);
        side.add(botSide, BorderLayout.SOUTH);

        root.add(side, BorderLayout.WEST);

        // Konten Utama
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(SwingTheme.BG);
        main.setBorder(new EmptyBorder(6, 10, 10, 6));

        JLabel lblTitle = new JLabel("Dashboard Freelancer — " + String.join(", ", freelancer.getSkills()));
        lblTitle.setFont(SwingTheme.FONT_TITLE);
        main.add(lblTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 1, 0, 12));
        grid.setBackground(SwingTheme.BG);

        JPanel pProj = new JPanel(new BorderLayout());
        pProj.setBackground(SwingTheme.BG);
        pProj.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Proyek yang Ditugaskan"), new EmptyBorder(8, 8, 8, 8)));
        modelProyek = new DefaultTableModel(new String[]{"ID", "Judul Proyek", "Deskripsi", "Budget", "Deadline", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProyek = new JTable(modelProyek);
        SwingTheme.styleTable(tblProyek);
        tblProyek.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadMilestones(); });
        pProj.add(new JScrollPane(tblProyek), BorderLayout.CENTER);

        JPanel pMile = new JPanel(new BorderLayout(6, 6));
        pMile.setBackground(SwingTheme.BG);
        pMile.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Pelacakan Milestone & Pengumpulan Hasil"), new EmptyBorder(8, 8, 8, 8)));
        modelMilestone = new DefaultTableModel(new String[]{"ID", "Judul Tahapan", "Bobot (%)", "Status Saat Ini"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMilestone = new JTable(modelMilestone);
        SwingTheme.styleTable(tblMilestone);
        pMile.add(new JScrollPane(tblMilestone), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnBar.setBackground(SwingTheme.BG);
        JButton btnProses = SwingTheme.createButton("Kerjakan (IN_PROGRESS)", false);
        btnProses.addActionListener(e -> ubahStatus("IN_PROGRESS"));
        JButton btnSubmit = SwingTheme.createButton("Submit Hasil Pekerjaan (SUBMITTED)", true);
        btnSubmit.addActionListener(e -> ubahStatus("SUBMITTED"));
        btnBar.add(btnProses); btnBar.add(btnSubmit);
        pMile.add(btnBar, BorderLayout.SOUTH);

        grid.add(pProj);
        grid.add(pMile);
        main.add(grid, BorderLayout.CENTER);

        root.add(main, BorderLayout.CENTER);
        root.add(SwingTheme.createStatusBar("Login sebagai: " + freelancer.getEmail() + " (FREELANCER)"), BorderLayout.SOUTH);
        add(root);

        loadProyek();
    }

    private void loadProyek() {
        try {
            modelProyek.setRowCount(0);
            proyekSaya.clear();
            for (Project p : projectService.getAllProjects()) {
                if (p.getFreelancerId() != null && p.getFreelancerId() == currentFreelancer.getId()) {
                    proyekSaya.add(p);
                    modelProyek.addRow(new Object[]{
                        "P-" + String.format("%03d", p.getId()), p.getJudul(), p.getDeskripsi(),
                        String.format("Rp %,.0f", p.getBudget()), p.getDeadline(), p.getStatus()
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadMilestones() {
        int r = tblProyek.getSelectedRow();
        if (r < 0) return;
        Project p = proyekSaya.get(r);
        try {
            modelMilestone.setRowCount(0);
            for (Milestone m : projectService.getMilestonesByProject(p.getId())) {
                modelMilestone.addRow(new Object[]{m.getId(), m.getJudul(), m.getBobot() + "%", m.getStatus()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void ubahStatus(String status) {
        int rProj = tblProyek.getSelectedRow();
        int rMile = tblMilestone.getSelectedRow();
        if (rProj < 0 || rMile < 0) {
            JOptionPane.showMessageDialog(this, "Pilih proyek dan tahapan milestone terlebih dahulu!");
            return;
        }
        String lama = modelMilestone.getValueAt(rMile, 3).toString();
        if ("APPROVED".equals(lama)) {
            JOptionPane.showMessageDialog(this, "Milestone sudah disetujui Client (APPROVED).");
            return;
        }
        Project p = proyekSaya.get(rProj);
        int mileId = Integer.parseInt(modelMilestone.getValueAt(rMile, 0).toString());
        try {
            projectService.updateStatusMilestone(mileId, p.getId(), status);
            JOptionPane.showMessageDialog(this, "Status milestone diperbarui menjadi " + status);
            loadMilestones();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
