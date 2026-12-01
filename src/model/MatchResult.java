/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class MatchResult {
    private Freelancer freelancer;
    private double skorTotal;
    private double skorSkill;
    private double skorBudget;
    private double skorRating;

    public MatchResult(Freelancer freelancer, double skorTotal, double skorSkill, double skorBudget, double skorRating) {
        this.freelancer = freelancer;
        this.skorTotal = skorTotal;
        this.skorSkill = skorSkill;
        this.skorBudget = skorBudget;
        this.skorRating = skorRating;
    }

    public Freelancer getFreelancer() { return freelancer; }
    public double getSkorTotal() { return skorTotal; }
    public double getSkorSkill() { return skorSkill; }
    public double getSkorBudget() { return skorBudget; }
    public double getSkorRating() { return skorRating; }
}
