/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import database.DBConnection;
import exception.ValidationException;
import java.sql.*;
import java.util.Arrays;
import java.util.List;
import model.*;

public class AuthService {

    public User login(String email, String password) throws ValidationException, SQLException {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new ValidationException("Email dan password wajib diisi!");
        }

        Connection conn = DBConnection.getConnection();
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, email.trim());
        pst.setString(2, password.trim());
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            int id = rs.getInt("id");
            String nama = rs.getString("nama");
            String role = rs.getString("role");
            String perusahaan = rs.getString("nama_perusahaan");

            switch (role) {
                case "CLIENT":
                    return new Client(id, nama, email, password, perusahaan);
                case "ADMIN":
                    return new Admin(id, nama, email, password);
                case "FREELANCER":
                    return getFreelancerById(id, nama, email, password);
            }
        }
        throw new ValidationException("Email atau password salah!");
    }

    private Freelancer getFreelancerById(int id, String nama, String email, String password) throws SQLException {
        Connection conn = DBConnection.getConnection();
        String sql = "SELECT * FROM freelancer_detail WHERE user_id = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setInt(1, id);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            String skillStr = rs.getString("skills");
            List<String> skills = Arrays.asList(skillStr.split("\\s*,\\s*"));
            return new Freelancer(
                id, nama, email, password, skills,
                rs.getDouble("tarif"),
                rs.getDouble("rating"),
                rs.getInt("total_ulasan"),
                rs.getString("status")
            );
        }
        return new Freelancer(id, nama, email, password, Arrays.asList(), 0, 0, 0, "AVAILABLE");
    }

    public void registerClient(String nama, String email, String password, String namaPerusahaan) throws ValidationException, SQLException {
        if (nama.isEmpty() || email.isEmpty() || password.isEmpty()) {
            throw new ValidationException("Nama, email, dan password wajib diisi!");
        }
        Connection conn = DBConnection.getConnection();
        String sql = "INSERT INTO users (nama, email, password, role, nama_perusahaan) VALUES (?, ?, ?, 'CLIENT', ?)";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, nama);
        pst.setString(2, email);
        pst.setString(3, password);
        pst.setString(4, namaPerusahaan);
        pst.executeUpdate();
    }

    public void registerFreelancer(String nama, String email, String password, String skills, double tarif) throws ValidationException, SQLException {
        if (nama.isEmpty() || email.isEmpty() || password.isEmpty() || skills.isEmpty() || tarif <= 0) {
            throw new ValidationException("Semua data freelancer wajib diisi dan tarif harus > 0!");
        }
        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try {
            String sqlUser = "INSERT INTO users (nama, email, password, role) VALUES (?, ?, ?, 'FREELANCER')";
            PreparedStatement pstUser = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS);
            pstUser.setString(1, nama);
            pstUser.setString(2, email);
            pstUser.setString(3, password);
            pstUser.executeUpdate();

            ResultSet rsKey = pstUser.getGeneratedKeys();
            if (rsKey.next()) {
                int newId = rsKey.getInt(1);
                String sqlDetail = "INSERT INTO freelancer_detail (user_id, skills, tarif, rating, total_ulasan, status) VALUES (?, ?, ?, 0.0, 0, 'AVAILABLE')";
                PreparedStatement pstDetail = conn.prepareStatement(sqlDetail);
                pstDetail.setInt(1, newId);
                pstDetail.setString(2, skills);
                pstDetail.setDouble(3, tarif);
                pstDetail.executeUpdate();
            }
            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
