/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.MatchingService;
import service.ProjectService;

public class AdminDashboardFrame extends JFrame {
    private ProjectService projectService = new ProjectService();
    private MatchingService matchingService = new MatchingService();

    public AdminDashboardFrame(Admin admin) {
        setTitle("Smart Freelance D21 - Dashboard Admin");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 0));
        root.setBackground(SwingTheme.BG);
        root.setBorder(new EmptyBorder(10, 10, 0, 10));

        // Sidebar
        JPanel side = new JPanel(new BorderLayout());
        side.setPreferredSize(new Dimension(210, 650));
        side.setBackground(SwingTheme.BG);
        side.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Menu"), new EmptyBorder(8, 8, 8, 8)));

        JButton btnMon = SwingTheme.createButton("Monitoring Sistem", true);
        btnMon.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel topSide = new JPanel(new BorderLayout());
        topSide.setBackground(SwingTheme.BG);
        topSide.add(btnMon, BorderLayout.NORTH);
        side.add(topSide, BorderLayout.CENTER);

        JPanel botSide = new JPanel();
        botSide.setLayout(new BoxLayout(botSide, BoxLayout.Y_AXIS));
        botSide.setBackground(SwingTheme.BG);
        JLabel lblNama = new JLabel(admin.getNama());
        lblNama.setFont(SwingTheme.FONT_BOLD);
        JLabel lblRole = new JLabel("Peran: Administrator");
        lblRole.setForeground(SwingTheme.MUTED);
        lblRole.setBorder(new EmptyBorder(2, 0, 8, 0));
        JButton btnKeluar = SwingTheme.createButton("Keluar", false);
        btnKeluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnKeluar.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        botSide.add(lblNama); botSide.add(lblRole); botSide.add(btnKeluar);
        side.add(botSide, BorderLayout.SOUTH);

        root.add(side, BorderLayout.WEST);

        // Konten Monitoring
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(SwingTheme.BG);
        main.setBorder(new EmptyBorder(6, 10, 10, 6));

        JLabel lblTitle = new JLabel("Dashboard Administrator — Monitoring Proyek & Freelancer");
        lblTitle.setFont(SwingTheme.FONT_TITLE);
        main.add(lblTitle, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 1, 0, 12));
        grid.setBackground(SwingTheme.BG);

        JPanel pProj = new JPanel(new BorderLayout());
        pProj.setBackground(SwingTheme.BG);
        pProj.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Seluruh Proyek Sistem"), new EmptyBorder(8, 8, 8, 8)));
        DefaultTableModel modelProj = new DefaultTableModel(new String[]{"ID", "Client ID", "Freelancer ID", "Judul Proyek", "Budget", "Deadline", "Status"}, 0);
        JTable tblProj = new JTable(modelProj);
        SwingTheme.styleTable(tblProj);
        pProj.add(new JScrollPane(tblProj), BorderLayout.CENTER);

        JPanel pFree = new JPanel(new BorderLayout());
        pFree.setBackground(SwingTheme.BG);
        pFree.setBorder(new CompoundBorder(SwingTheme.createGroupBorder("Daftar Freelancer & Reputasi"), new EmptyBorder(8, 8, 8, 8)));
        DefaultTableModel modelFree = new DefaultTableModel(new String[]{"ID", "Nama Freelancer", "Email", "Skills", "Tarif", "Rating", "Total Ulasan", "Status"}, 0);
        JTable tblFree = new JTable(modelFree);
        SwingTheme.styleTable(tblFree);
        pFree.add(new JScrollPane(tblFree), BorderLayout.CENTER);

        grid.add(pProj);
        grid.add(pFree);
        main.add(grid, BorderLayout.CENTER);

        root.add(main, BorderLayout.CENTER);
        root.add(SwingTheme.createStatusBar("Login sebagai: " + admin.getEmail() + " (ADMIN)"), BorderLayout.SOUTH);
        add(root);

        try {
            for (Project p : projectService.getAllProjects()) {
                modelProj.addRow(new Object[]{
                    "P-" + String.format("%03d", p.getId()), p.getClientId(),
                    p.getFreelancerId() != null ? p.getFreelancerId() : "-",
                    p.getJudul(), String.format("Rp %,.0f", p.getBudget()), p.getDeadline(), p.getStatus()
                });
            }
            for (Freelancer f : matchingService.getAllFreelancers()) {
                modelFree.addRow(new Object[]{
                    f.getId(), f.getNama(), f.getEmail(), String.join(", ", f.getSkills()),
                    String.format("Rp %,.0f", f.getTarif()), f.getRating(), f.getTotalUlasan(), f.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
