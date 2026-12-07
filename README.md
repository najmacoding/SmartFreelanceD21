# Smart Freelance & Project Matching System
### Tema D21 — Proyek Akhir Pemrograman Berorientasi Objek (PBO)

Aplikasi desktop berbasis **Java Swing dan MySQL** yang dirancang untuk membantu client menemukan freelancer yang sesuai dengan kebutuhan proyek melalui sistem pencocokan otomatis (*smart matching*), sekaligus menyediakan pengelolaan proyek dan pelacakan progres berbasis milestone.

Sistem ini dikembangkan sebagai implementasi konsep Pemrograman Berorientasi Objek (PBO) dalam proyek akhir mata kuliah PBO, Program Studi Informatika, Universitas Siliwangi.

---

## ✨ Fitur Utama

### 1. Multi-Role Authentication
Sistem autentikasi dengan tiga jenis pengguna dan hak akses berbeda:
- **Client** — Membuat proyek, menjalankan Smart Matching, menugaskan freelancer, menyetujui milestone, dan memberi rating.
- **Freelancer** — Melihat proyek yang ditugaskan dan memperbarui status milestone.
- **Admin** — Memantau seluruh proyek dan daftar freelancer beserta reputasinya.

### 2. Smart Project-Freelancer Matching
Sistem rekomendasi otomatis untuk menentukan freelancer yang paling sesuai dengan kebutuhan proyek berdasarkan pembobotan multikriteria.

| Kriteria | Bobot |
|---|---:|
| Kesesuaian Keahlian (Skill) | 50% |
| Kesesuaian Anggaran (Budget) | 30% |
| Reputasi (Rating) | 20% |

- Kandidat dengan status `BUSY` mendapatkan penalti skor sebesar 30% melalui faktor pengali `0.70`.
- Perhitungan biaya menggunakan konsep polimorfisme melalui method `hitungBiaya()`.

### 3. Project & Milestone Tracking
Pengelolaan proyek dengan tahapan kerja yang terstruktur dan tervalidasi.

- Total bobot seluruh milestone wajib tepat 100%.
- Mendukung alur status:
  `PENDING` → `IN_PROGRESS` → `SUBMITTED` → `APPROVED` / `REVISION`
- Status proyek otomatis berubah menjadi `COMPLETED` setelah seluruh milestone disetujui.

### 4. Rating & Freelancer Reputation
Evaluasi kinerja freelancer setelah proyek selesai.

- Client dapat memberikan rating 1–5 dan ulasan.
- Setiap proyek hanya dapat menerima satu evaluasi.
- Rating yang diberikan otomatis memperbarui rata-rata reputasi freelancer.

---

## 🏗️ Arsitektur Sistem

Aplikasi menggunakan pendekatan **Layered Architecture** untuk memisahkan antarmuka, logika bisnis, dan pengelolaan data.

```text
View (Java Swing)
       |
       v
Service Layer (logika bisnis + JDBC)
       |
       v
DBConnection
       |
       v
MySQL Database
```

Pemisahan layer ini bertujuan agar kode lebih terstruktur, mudah dipelihara, dan memiliki tanggung jawab yang jelas pada setiap bagian sistem.

---

## 🧠 Implementasi Konsep PBO

Proyek ini menerapkan berbagai konsep utama Pemrograman Berorientasi Objek.

| Konsep | Implementasi |
|---|---|
| Abstraction | `abstract class User` dan `abstract class Project` |
| Inheritance | `Client`, `Freelancer`, `Admin`, `FixedProject`, `HourlyProject` |
| Polymorphism | Method overriding `hitungBiaya(Freelancer)` dan `getDashboardInfo()` |
| Encapsulation | Atribut entitas menggunakan modifier `private` dengan getter/setter |
| Composition | `Project` memiliki kumpulan `List<Milestone>` |
| Aggregation | `MatchResult` mereferensikan objek `Freelancer` |
| Custom Exception | `InvalidBudgetException` dan `ValidationException` |
| JDBC Transaction | Pengelolaan transaksi database menggunakan `commit()` dan `rollback()` |

---

## 🛠️ Teknologi yang Digunakan

| Teknologi | Keterangan |
|---|---|
| Java | JDK 26 |
| Java Swing | Desktop GUI |
| FlatLaf | Library tema Swing (disertakan di folder `lib`) |
| MySQL | Relational Database |
| MySQL Connector/J | JDBC Database Connectivity (disertakan di folder `lib`) |
| Apache NetBeans | IDE |
| Ant | Build System |

---

## 🚀 Instalasi dan Cara Menjalankan

### Prasyarat

Pastikan perangkat telah memiliki:
- Java Development Kit (JDK) 26
- Apache NetBeans
- MySQL Server atau XAMPP / Laragon

Library MySQL Connector/J dan FlatLaf sudah disertakan di folder `lib`, sehingga tidak perlu diunduh terpisah.

### 1. Clone Repository

```bash
git clone https://github.com/najmacoding/SmartFreelanceD21.git
```

Masuk ke folder proyek:

```bash
cd SmartFreelanceD21
```

### 2. Konfigurasi Database

1. Jalankan MySQL melalui XAMPP, Laragon, atau MySQL Server.
2. Buat database dengan nama `smart_freelance_d21`.
3. Import file SQL yang ada di folder `database` ke database tersebut: [ISI NAMA FILE SQL, urutkan jika lebih dari satu].
4. Buka file `src/database/DBConnection.java`.
5. Sesuaikan konfigurasi koneksi database:

```java
URL = "jdbc:mysql://localhost:3306/smart_freelance_d21";
USER = "root";
PASSWORD = "";
```

### 3. Buka Project di NetBeans

1. Buka Apache NetBeans.
2. Pilih **File → Open Project**.
3. Pilih folder repository yang telah di-clone.
4. Library (MySQL Connector/J dan FlatLaf) sudah disertakan di folder `lib`. Jika muncul tanda merah, klik kanan project → **Resolve Reference Problems**.
5. Pastikan konfigurasi database sudah sesuai.

### 4. Jalankan Aplikasi

Jalankan file utama:

```text
src/main/Main.java
```

Atau klik kanan project → **Run**.

---

## 🔑 Akun Demo

| Peran | Email | Password |
|---|---|---|
| Admin | admin@unsil.ac.id | admin123 |
| Client | budi@client.com | 123 |
| Freelancer | andi@dev.com | 123 |

---

## 📚 Mata Kuliah

**Pemrograman Berorientasi Objek (PBO)**

- Program Studi Informatika
- Fakultas Teknik
- Universitas Siliwangi
- Tahun Akademik 2026

---

## 👥 Anggota Kelompok

| Nama | NPM |
|---|---|
| Diwanti Najma Tsaqib | 257006111107 |
| Nazwa Khoerunnisa Hendriansyah | 257006111110 |
| Alia Zirlyanti Aripin | 257006111111 |

**Dosen Pengampu:** Rohmat Gunawan, M.T.

---

<p align="center">
  <b>Smart Freelance & Project Matching System</b><br>
  <i>Smart Matching. Structured Workflow. Better Collaboration.</i>
</p>