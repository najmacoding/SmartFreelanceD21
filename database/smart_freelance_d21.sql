CREATE DATABASE IF NOT EXISTS smart_freelance_d21;
USE smart_freelance_d21;

-- ==================== STRUKTUR 6 TABEL ====================

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('CLIENT', 'FREELANCER', 'ADMIN') NOT NULL,
    nama_perusahaan VARCHAR(100) NULL
);

CREATE TABLE freelancer_detail (
    user_id INT PRIMARY KEY,
    skills VARCHAR(255) NOT NULL,
    tarif DOUBLE NOT NULL,
    rating DOUBLE DEFAULT 0.0,
    total_ulasan INT DEFAULT 0,
    status ENUM('AVAILABLE', 'BUSY') DEFAULT 'AVAILABLE',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE projects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    freelancer_id INT NULL,
    judul VARCHAR(150) NOT NULL,
    deskripsi TEXT,
    tipe ENUM('FIXED', 'HOURLY') NOT NULL,
    estimasi_jam INT DEFAULT 0,
    budget DOUBLE NOT NULL,
    deadline DATE NOT NULL,
    status ENUM('OPEN', 'IN_PROGRESS', 'COMPLETED') DEFAULT 'OPEN',
    FOREIGN KEY (client_id) REFERENCES users(id),
    FOREIGN KEY (freelancer_id) REFERENCES users(id)
);

CREATE TABLE project_skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    skill_nama VARCHAR(50) NOT NULL,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

CREATE TABLE milestones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT NOT NULL,
    judul VARCHAR(150) NOT NULL,
    bobot DOUBLE NOT NULL,
    status ENUM('PENDING', 'IN_PROGRESS', 'SUBMITTED', 'APPROVED', 'REVISION') DEFAULT 'PENDING',
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    project_id INT UNIQUE NOT NULL,
    rating INT CHECK (rating BETWEEN 1 AND 5),
    komentar TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);

-- ==================== DATA AWAL (SEED) ====================

INSERT INTO users (id, nama, email, password, role, nama_perusahaan) VALUES
(1, 'Admin Sistem', 'admin@unsil.ac.id', 'admin123', 'ADMIN', NULL),
(2, 'Budi Santoso', 'budi@client.com', '123', 'CLIENT', 'PT Nusantara Digital'),
(3, 'Rina Kartika', 'rina@client.com', '123', 'CLIENT', 'CV Kreatif Mandiri'),
(4, 'Andi Pratama', 'andi@dev.com', '123', 'FREELANCER', NULL),
(5, 'Siti Aminah', 'siti@design.com', '123', 'FREELANCER', NULL),
(6, 'Rizky Fauzi', 'rizky@dev.com', '123', 'FREELANCER', NULL);

INSERT INTO freelancer_detail (user_id, skills, tarif, rating, total_ulasan, status) VALUES
(4, 'Java, MySQL, Spring Boot, REST API', 2500000, 4.8, 5, 'AVAILABLE'),
(5, 'Figma, UI/UX Design, Wireframing, Prototyping', 1500000, 4.9, 8, 'AVAILABLE'),
(6, 'Java, React, MySQL, Web Development', 3500000, 4.3, 3, 'BUSY');

INSERT INTO projects (id, client_id, freelancer_id, judul, deskripsi, tipe, estimasi_jam, budget, deadline, status) VALUES
(1, 2, NULL, 'Sistem Manajemen Kost & Pembayaran', 'Aplikasi desktop pencatatan kamar kost dan tagihan bulanan', 'FIXED', 0, 3000000, '2026-12-20', 'OPEN');

INSERT INTO project_skills (project_id, skill_nama) VALUES
(1, 'Java'),
(1, 'MySQL');

INSERT INTO milestones (project_id, judul, bobot, status) VALUES
(1, 'Perancangan Database & ERD', 30, 'PENDING'),
(1, 'Implementasi Fitur CRUD & Transaksi', 50, 'PENDING'),
(1, 'Pengujian & Deployment', 20, 'PENDING');