/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Client extends User {
    private String namaPerusahaan;

    public Client(int id, String nama, String email, String password, String namaPerusahaan) {
        super(id, nama, email, password, "CLIENT");
        this.namaPerusahaan = namaPerusahaan;
    }

    @Override
    public String getDashboardInfo() {
        return "Client: " + getNama() + " (" + (namaPerusahaan != null ? namaPerusahaan : "Perorangan") + ")";
    }

    public String getNamaPerusahaan() { return namaPerusahaan; }
}
