/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import database.DBConnection;
import java.sql.*;
import java.util.*;
import model.*;

public class MatchingService {

    public List<Freelancer> getAllFreelancers() throws SQLException {
        List<Freelancer> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        String sql = "SELECT u.id, u.nama, u.email, u.password, f.skills, f.tarif, f.rating, f.total_ulasan, f.status " +
                     "FROM users u INNER JOIN freelancer_detail f ON u.id = f.user_id WHERE u.role = 'FREELANCER'";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            String skillStr = rs.getString("skills");
            List<String> skills = Arrays.asList(skillStr.split("\\s*,\\s*"));
            list.add(new Freelancer(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("email"),
                rs.getString("password"),
                skills,
                rs.getDouble("tarif"),
                rs.getDouble("rating"),
                rs.getInt("total_ulasan"),
                rs.getString("status")
            ));
        }
        return list;
    }

    public List<MatchResult> hitungSmartMatching(Project project) throws SQLException {
        List<Freelancer> semuaFreelancer = getAllFreelancers();
        List<MatchResult> hasil = new ArrayList<>();

        for (Freelancer f : semuaFreelancer) {
            // 1. Skor Skill (Bobot 50%)
            double skorSkill = 0;
            List<String> reqSkills = project.getRequiredSkills();
            if (!reqSkills.isEmpty()) {
                int cocok = 0;
                for (String req : reqSkills) {
                    for (String fSkill : f.getSkills()) {
                        if (fSkill.equalsIgnoreCase(req.trim())) {
                            cocok++;
                            break;
                        }
                    }
                }
                skorSkill = ((double) cocok / reqSkills.size()) * 100.0;
            }

            // 2. Skor Budget (Bobot 30%) - Memanfaatkan Polymorphism hitungBiaya()
            double estimasiBiaya = project.hitungBiaya(f);
            double skorBudget;
            if (estimasiBiaya <= project.getBudget()) {
                skorBudget = 100.0;
            } else {
                double selisih = estimasiBiaya - project.getBudget();
                skorBudget = Math.max(0, 100.0 - ((selisih / project.getBudget()) * 100.0));
            }

            // 3. Skor Rating (Bobot 20%)
            double skorRating = (f.getRating() / 5.0) * 100.0;

            // Rumus Total Skor
            double skorTotal = (0.50 * skorSkill) + (0.30 * skorBudget) + (0.20 * skorRating);

            // Penalti jika freelancer berstatus BUSY (skor dikurangi 30%)
            if ("BUSY".equalsIgnoreCase(f.getStatus())) {
                skorTotal *= 0.70;
            }

            skorTotal = Math.round(skorTotal * 100.0) / 100.0;
            skorSkill = Math.round(skorSkill * 100.0) / 100.0;
            skorBudget = Math.round(skorBudget * 100.0) / 100.0;
            skorRating = Math.round(skorRating * 100.0) / 100.0;

            hasil.add(new MatchResult(f, skorTotal, skorSkill, skorBudget, skorRating));
        }

        // Urutkan dari skor total tertinggi ke terendah
        hasil.sort((a, b) -> Double.compare(b.getSkorTotal(), a.getSkorTotal()));
        return hasil;
    }
}
