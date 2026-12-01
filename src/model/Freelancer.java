/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.List;

public class Freelancer extends User {
    private List<String> skills;
    private double tarif;
    private double rating;
    private int totalUlasan;
    private String status;

    public Freelancer(int id, String nama, String email, String password, 
                      List<String> skills, double tarif, double rating, int totalUlasan, String status) {
        super(id, nama, email, password, "FREELANCER");
        this.skills = skills;
        this.tarif = tarif;
        this.rating = rating;
        this.totalUlasan = totalUlasan;
        this.status = status;
    }

    @Override
    public String getDashboardInfo() {
        return "Freelancer: " + getNama() + " | Rating: " + rating + "/5.0 | Status: " + status;
    }

    public List<String> getSkills() { return skills; }
    public double getTarif() { return tarif; }
    public double getRating() { return rating; }
    public int getTotalUlasan() { return totalUlasan; }
    public String getStatus() { return status; }
}
