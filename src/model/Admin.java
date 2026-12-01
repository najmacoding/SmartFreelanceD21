/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Admin extends User {
    public Admin(int id, String nama, String email, String password) {
        super(id, nama, email, password, "ADMIN");
    }

    @Override
    public String getDashboardInfo() {
        return "Administrator Sistem: " + getNama();
    }
}
