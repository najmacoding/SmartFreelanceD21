/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.InvalidBudgetException;
import java.time.LocalDate;
import java.util.List;

public class FixedProject extends Project {
    public FixedProject(int id, int clientId, Integer freelancerId, String judul, String deskripsi,
                        double budget, LocalDate deadline, String status, List<String> requiredSkills) throws InvalidBudgetException {
        super(id, clientId, freelancerId, judul, deskripsi, budget, deadline, status, requiredSkills);
    }

    @Override
    public double hitungBiaya(Freelancer f) {
        return f.getTarif();
    }
}
