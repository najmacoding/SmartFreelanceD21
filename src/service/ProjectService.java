/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import database.DBConnection;
import exception.InvalidBudgetException;
import exception.ValidationException;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import model.*;

public class ProjectService {

    public void buatProyekBaru(Project project) throws ValidationException, SQLException {
        if (project.getJudul() == null || project.getJudul().trim().isEmpty()) {
            throw new ValidationException("Judul proyek wajib diisi!");
        }
        if (project.getRequiredSkills().isEmpty()) {
            throw new ValidationException("Proyek wajib memiliki minimal 1 keahlian (skill)!");
        }
        if (project.getMilestones().isEmpty()) {
            throw new ValidationException("Proyek wajib memiliki minimal 1 milestone!");
        }

        // Validasi Aturan Bisnis: Total bobot milestone harus 100%
        double totalBobot = 0;
        for (Milestone m : project.getMilestones()) {
            totalBobot += m.getBobot();
        }
        if (Math.abs(totalBobot - 100.0) > 0.01) {
            throw new ValidationException("Total bobot seluruh milestone harus tepat 100%! (Saat ini: " + totalBobot + "%)");
        }

        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try {
            String tipe = (project instanceof HourlyProject) ? "HOURLY" : "FIXED";
            int estimasiJam = (project instanceof HourlyProject) ? ((HourlyProject) project).getEstimasiJam() : 0;

            String sqlProj = "INSERT INTO projects (client_id, judul, deskripsi, tipe, estimasi_jam, budget, deadline, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'OPEN')";
            PreparedStatement pstProj = conn.prepareStatement(sqlProj, Statement.RETURN_GENERATED_KEYS);
            pstProj.setInt(1, project.getClientId());
            pstProj.setString(2, project.getJudul());
            pstProj.setString(3, project.getDeskripsi());
            pstProj.setString(4, tipe);
            pstProj.setInt(5, estimasiJam);
            pstProj.setDouble(6, project.getBudget());
            pstProj.setDate(7, java.sql.Date.valueOf(project.getDeadline()));
            pstProj.executeUpdate();

            ResultSet rsKey = pstProj.getGeneratedKeys();
            if (rsKey.next()) {
                int projId = rsKey.getInt(1);

                PreparedStatement pstSkill = conn.prepareStatement("INSERT INTO project_skills (project_id, skill_nama) VALUES (?, ?)");
                for (String skill : project.getRequiredSkills()) {
                    pstSkill.setInt(1, projId);
                    pstSkill.setString(2, skill.trim());
                    pstSkill.addBatch();
                }
                pstSkill.executeBatch();

                PreparedStatement pstMile = conn.prepareStatement("INSERT INTO milestones (project_id, judul, bobot, status) VALUES (?, ?, ?, 'PENDING')");
                for (Milestone m : project.getMilestones()) {
                    pstMile.setInt(1, projId);
                    pstMile.setString(2, m.getJudul());
                    pstMile.setDouble(3, m.getBobot());
                    pstMile.addBatch();
                }
                pstMile.executeBatch();
            }
            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public List<Project> getAllProjects() throws SQLException, InvalidBudgetException {
        List<Project> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM projects ORDER BY id DESC");

        while (rs.next()) {
            int id = rs.getInt("id");
            int clientId = rs.getInt("client_id");
            int fId = rs.getInt("freelancer_id");
            Integer freelancerId = rs.wasNull() ? null : fId;
            String judul = rs.getString("judul");
            String deskripsi = rs.getString("deskripsi");
            String tipe = rs.getString("tipe");
            int estimasiJam = rs.getInt("estimasi_jam");
            double budget = rs.getDouble("budget");
            LocalDate deadline = rs.getDate("deadline").toLocalDate();
            String status = rs.getString("status");

            List<String> skills = getSkillsByProject(id);
            Project p = "HOURLY".equals(tipe)
                ? new HourlyProject(id, clientId, freelancerId, judul, deskripsi, estimasiJam, budget, deadline, status, skills)
                : new FixedProject(id, clientId, freelancerId, judul, deskripsi, budget, deadline, status, skills);

            for (Milestone m : getMilestonesByProject(id)) {
                p.tambahMilestone(m);
            }
            list.add(p);
        }
        return list;
    }

    public List<String> getSkillsByProject(int projectId) throws SQLException {
        List<String> skills = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        PreparedStatement pst = conn.prepareStatement("SELECT skill_nama FROM project_skills WHERE project_id = ?");
        pst.setInt(1, projectId);
        ResultSet rs = pst.executeQuery();
        while (rs.next()) {
            skills.add(rs.getString("skill_nama"));
        }
        return skills;
    }

    public List<Milestone> getMilestonesByProject(int projectId) throws SQLException {
        List<Milestone> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        PreparedStatement pst = conn.prepareStatement("SELECT * FROM milestones WHERE project_id = ?");
        pst.setInt(1, projectId);
        ResultSet rs = pst.executeQuery();
        while (rs.next()) {
            list.add(new Milestone(
                rs.getInt("id"),
                rs.getInt("project_id"),
                rs.getString("judul"),
                rs.getDouble("bobot"),
                rs.getString("status")
            ));
        }
        return list;
    }

    public void tugaskanFreelancer(int projectId, int freelancerId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        PreparedStatement pst = conn.prepareStatement("UPDATE projects SET freelancer_id = ?, status = 'IN_PROGRESS' WHERE id = ?");
        pst.setInt(1, freelancerId);
        pst.setInt(2, projectId);
        pst.executeUpdate();
        
        PreparedStatement pstStatus = conn.prepareStatement("UPDATE freelancer_detail SET status = 'BUSY' WHERE user_id = ?");
        pstStatus.setInt(1, freelancerId);
        pstStatus.executeUpdate();
    }

    public void updateStatusMilestone(int milestoneId, int projectId, String statusBaru) throws SQLException {
        Connection conn = DBConnection.getConnection();
        PreparedStatement pst = conn.prepareStatement("UPDATE milestones SET status = ? WHERE id = ?");
        pst.setString(1, statusBaru);
        pst.setInt(2, milestoneId);
        pst.executeUpdate();
        
        PreparedStatement pstFree = conn.prepareStatement(
                    "UPDATE freelancer_detail SET status = 'AVAILABLE' WHERE user_id = (SELECT freelancer_id FROM projects WHERE id = ?)"
                );
                pstFree.setInt(1, projectId);
                pstFree.executeUpdate();

        // Cek apakah SEMUA milestone proyek ini sudah APPROVED
        if ("APPROVED".equals(statusBaru)) {
            PreparedStatement pstCek = conn.prepareStatement("SELECT COUNT(*) FROM milestones WHERE project_id = ? AND status != 'APPROVED'");
            pstCek.setInt(1, projectId);
            ResultSet rs = pstCek.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement pstSelesai = conn.prepareStatement("UPDATE projects SET status = 'COMPLETED' WHERE id = ?");
                pstSelesai.setInt(1, projectId);
                pstSelesai.executeUpdate();
            }
        }
    }

    public void simpanReview(int projectId, int freelancerId, int rating, String komentar) throws ValidationException, SQLException {
        Connection conn = DBConnection.getConnection();

        // Cek apakah proyek sudah pernah dinilai (mencegah review ganda)
        PreparedStatement pstCek = conn.prepareStatement("SELECT COUNT(*) FROM reviews WHERE project_id = ?");
        pstCek.setInt(1, projectId);
        ResultSet rs = pstCek.executeQuery();
        if (rs.next() && rs.getInt(1) > 0) {
            throw new ValidationException("Proyek ini sudah pernah diberikan penilaian!");
        }

        conn.setAutoCommit(false);
        try {
            PreparedStatement pstIns = conn.prepareStatement("INSERT INTO reviews (project_id, rating, komentar) VALUES (?, ?, ?)");
            pstIns.setInt(1, projectId);
            pstIns.setInt(2, rating);
            pstIns.setString(3, komentar);
            pstIns.executeUpdate();

            // Hitung ulang rata-rata rating freelancer secara akurat
            PreparedStatement pstUpd = conn.prepareStatement(
                "UPDATE freelancer_detail SET " +
                "rating = ROUND(((rating * total_ulasan) + ?) / (total_ulasan + 1), 2), " +
                "total_ulasan = total_ulasan + 1 " +
                "WHERE user_id = ?"
            );
            pstUpd.setInt(1, rating);
            pstUpd.setInt(2, freelancerId);
            pstUpd.executeUpdate();

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
