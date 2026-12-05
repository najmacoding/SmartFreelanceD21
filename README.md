# Smart Freelance & Project Matching System (Tema D21)

Aplikasi desktop rekomendasi *freelancer* dan pelacakan progres proyek (*milestone*) berbasis **Java Swing** dan **MySQL**, dikembangkan untuk memenuhi Proyek Akhir Mata Kuliah Pemrograman Berorientasi Objek (PBO).

## 👥 Anggota Kelompok
* **Diwanti Najma Tsaqib** (257006111107)
* **Nazwa Khoerunnisa Hendriansyah** (257006111110)
* **Alia Zirlyanti Aripin** (257006111111)

**Dosen Pengampu:** Rohmat Gunawan, M.T.  
**Program Studi:** Informatika — Fakultas Teknik, Universitas Siliwangi (2026)

---

## ✨ Fitur Utama
1. **Autentikasi Multi-Peran (`LoginFrame`)**: Mendukung peran **Client**, **Freelancer**, dan **Admin** dengan pembatasan hak akses masing-masing.
2. **Smart Project-Freelancer Matching**: Pemeringkatan kandidat otomatis berbasis pembobotan multikriteria:
   * **50%** Kesesuaian Keahlian (*Skill*)
   * **30%** Kesesuaian Anggaran (*Budget* via polimorfisme `hitungBiaya()`)
   * **20%** Reputasi *Rating* (skala 5.0)
   * *Penalti **-30%** (faktor `0.70`) untuk kandidat berstatus `BUSY`.*
3. **Kontrol & Pelacakan Milestone**: Validasi ketat total bobot tahapan harus tepat **100%**, mendukung alur `PENDING` → `IN_PROGRESS` → `SUBMITTED` → `APPROVED` / `REVISION`, serta otomatis mengubah status proyek menjadi `COMPLETED`.
4. **Evaluasi Kinerja & Reputasi**: Pemberian *rating* (1–5) dan ulasan satu kali setelah proyek `COMPLETED` yang langsung memperbarui rata-rata *rating* *freelancer*.

---

## 🏗️ Arsitektur & Penerapan Konsep PBO
Aplikasi dibangun menggunakan pola **Layered Architecture** (*View → Service → Database/DAO → MySQL*) dan menerapkan pilar utama PBO:
* **Abstraction & Inheritance**: `abstract class User` (`Client`, `Freelancer`, `Admin`) dan `abstract class Project` (`FixedProject`, `HourlyProject`).
* **Polymorphism**: *Method overriding* pada `hitungBiaya(Freelancer)` dan `getDashboardInfo()`.
* **Encapsulation**: Seluruh atribut entitas menggunakan *modifier* `private` dengan akses kontrol *getter/setter*.
* **Composition & Aggregation**: Relasi komposisi `Project` dengan `List<Milestone>` serta agregasi `MatchResult` dengan `Freelancer`.
* **Custom Exception & JDBC Transaction**: Validasi aturan bisnis melalui `InvalidBudgetException` dan `ValidationException`, didukung transaksi atomik `commit()` dan `rollback()`.

---

## 🛠️ Teknologi yang Digunakan
* **Bahasa Pemrograman:** Java (JDK 26)
* **Antarmuka Pengguna:** Java Swing (`FlatLaf 3.5.4` & `SwingTheme`)
* **Basis Data:** MySQL (`mysql-connector-j-26.10.0.jar`)
* **IDE:** Apache NetBeans (Java with Ant)

---

## 🚀 Cara Menjalankan Aplikasi
1. **Clone atau Download Repository**
   ```bash
   git clone https://github.com
   ```
2. **Siapkan Database MySQL**
   * Jalankan MySQL (XAMPP / Laragon / MySQL Server).
   * Buat database baru bernama `smart_freelance_d21`.
   * Import file skema SQL (`.sql`) yang tersedia di folder database proyek.
   * Sesuaikan konfigurasi `URL`, `USER`, dan `PASSWORD` pada `src/database/DBConnection.java`.
3. **Buka & Jalankan di NetBeans**
   * Buka Apache NetBeans → **File > Open Project** → pilih folder proyek.
   * Pastikan library `mysql-connector-j` dan `flatlaf` sudah terpasang di bagian **Libraries**.
   * Jalankan file `src/main/Main.java` (**Shift + F6**).
