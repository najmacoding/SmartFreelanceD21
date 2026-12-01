/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Milestone {
    private int id;
    private int projectId;
    private String judul;
    private double bobot;
    private String status;

    public Milestone(int id, int projectId, String judul, double bobot, String status) {
        this.id = id;
        this.projectId = projectId;
        this.judul = judul;
        this.bobot = bobot;
        this.status = status;
    }

    public int getId() { return id; }
    public int getProjectId() { return projectId; }
    public String getJudul() { return judul; }
    public double getBobot() { return bobot; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
