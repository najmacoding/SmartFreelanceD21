/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.InvalidBudgetException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Project {
    private int id;
    private int clientId;
    private Integer freelancerId;
    private String judul;
    private String deskripsi;
    private double budget;
    private LocalDate deadline;
    private String status;
    private List<String> requiredSkills;
    private List<Milestone> milestones;

    public Project(int id, int clientId, Integer freelancerId, String judul, String deskripsi,
                   double budget, LocalDate deadline, String status, List<String> requiredSkills) throws InvalidBudgetException {
        this.id = id;
        this.clientId = clientId;
        this.freelancerId = freelancerId;
        this.judul = judul;
        this.deskripsi = deskripsi;
        setBudget(budget);
        this.deadline = deadline;
        this.status = status;
        this.requiredSkills = requiredSkills != null ? requiredSkills : new ArrayList<>();
        this.milestones = new ArrayList<>();
    }

    public abstract double hitungBiaya(Freelancer f);

    public void setBudget(double budget) throws InvalidBudgetException {
        if (budget <= 0) {
            throw new InvalidBudgetException("Anggaran proyek harus lebih besar dari Rp 0!");
        }
        this.budget = budget;
    }

    public void tambahMilestone(Milestone m) {
        this.milestones.add(m);
    }

    public int getId() { return id; }
    public int getClientId() { return clientId; }
    public Integer getFreelancerId() { return freelancerId; }
    public String getJudul() { return judul; }
    public String getDeskripsi() { return deskripsi; }
    public double getBudget() { return budget; }
    public LocalDate getDeadline() { return deadline; }
    public String getStatus() { return status; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public List<Milestone> getMilestones() { return milestones; }
}
