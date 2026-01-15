# 📚 Sistem Peminjaman Buku

Aplikasi desktop modern untuk mengelola peminjaman dan inventaris buku perpustakaan, dibangun dengan JavaFX dan Kotlin.

![JavaFX](https://img.shields.io/badge/JavaFX-25.0.1-blue)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-purple)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue)

## 🎯 Deskripsi

Sistem Peminjaman Buku adalah aplikasi desktop yang dirancang untuk membantu petugas perpustakaan. Aplikasi ini tidak hanya mencatat inventaris buku, tetapi juga menangani sirkulasi peminjaman dan pengembalian buku dengan perhitungan stok otomatis dan statistik real-time.

## ✨ Fitur Utama

### 📖 Manajemen Peminjaman
- **Pinjam Buku**: Form mudah untuk mencatat peminjaman baru (Pilih buku → Input Peminjam).
- **Pengembalian**: Fitur one-click return untuk mengembalikan buku.
- **Riwayat**: Lacak siapa saja yang sedang meminjam dan riwayat pengembalian.
- **Stok Otomatis**: Stok buku berkurang saat dipinjam dan bertambah saat dikembalikan.

### 📊 Dashboard & Statistik
- **Real-time Stats**: Total Item, Stok Tersedia, Sedang Dipinjam, dan Total Aset.
- **Pencarian Cepat**: Cari buku berdasarkan judul, penulis, atau ISBN.
- **Filter Pintar**: Sortir buku berdasarkan kategori dan status ketersediaan.

### 🛡️ Keamanan & User Experience
- **Login Modern**: Show/hide password dan auto-login dengan Enter.
- **Responsif**: Tampilan menyesuaikan ukuran layar.
- **Notifikasi**: Alert interaktif untuk setiap aksi (Berhasil/Gagal).

## 🛠️ Teknologi

- **Frontend**: JavaFX 25.0.1, FXML, CSS
- **Backend**: Kotlin 2.2.20
- **Database**: PostgreSQL
- **Arsitektur**: MVC (Model-View-Controller)
- **IDE**: IntelliJ IDEA

## 🚀 Instalasi & Setup

### 1. Clone Repository
```bash
git clone https://github.com/username/LibraryLendingSystem.git
cd LibraryLendingSystem
```

### 2. Setup Database
Buat database `library_inventory` di PostgreSQL. Tabel akan **dibuat otomatis** saat aplikasi pertama kali dijalankan.

Jika ingin membuat manual, berikut skemanya:
```sql
CREATE DATABASE library_inventory;

-- Tabel Kategori
CREATE TABLE categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

-- Tabel Buku
CREATE TABLE items (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255),
    category_id INTEGER REFERENCES categories(id),
    isbn VARCHAR(20),
    quantity INTEGER DEFAULT 0,
    location VARCHAR(100),
    status VARCHAR(50),
    purchase_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabel Peminjaman (Baru)
CREATE TABLE borrowings (
    id SERIAL PRIMARY KEY,
    item_id INTEGER REFERENCES items(id),
    borrower_name VARCHAR(255) NOT NULL,
    borrower_contact VARCHAR(100),
    borrow_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    status VARCHAR(50) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 3. Konfigurasi
Cek file `src/main/kotlin/com/app/library/DatabaseConnection.kt` dan sesuaikan kredensial database Anda:
```kotlin
private const val URL = "jdbc:postgresql://localhost:5432/library_inventory"
private const val USER = "postgres"
private const val PASSWORD = "your_password"
```

### 4. Jalankan Aplikasi
- Pastikan JavaFX SDK sudah terkonfigurasi di IntelliJ IDEA.
- Tambahkan VM Options:
```
--module-path "path/to/javafx-sdk/lib" --add-modules javafx.controls,javafx.fxml
```
- Run `HelloApplication.kt`

## 👥 Tim Pengembang

- **Safik Fahreza**
- **Vaizal Adi Saputra**

---
**Dibuat untuk tugas Besar Pemrograman Berorientasi Objek.**
