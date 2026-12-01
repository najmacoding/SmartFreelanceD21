/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Review {
    private int id;
    private int projectId;
    private int rating;
    private String komentar;

    public Review(int id, int projectId, int rating, String komentar) {
        this.id = id;
        this.projectId = projectId;
        this.rating = rating;
        this.komentar = komentar;
    }

    public int getId() { return id; }
    public int getProjectId() { return projectId; }
    public int getRating() { return rating; }
    public String getKomentar() { return komentar; }
}
