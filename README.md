# 📚 Sistem Manajemen Inventaris Perpustakaan

Aplikasi desktop modern untuk mengelola inventaris buku perpustakaan, dibangun dengan JavaFX dan Kotlin.

![JavaFX](https://img.shields.io/badge/JavaFX-25.0.1-blue)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-purple)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue)

## 🎯 Deskripsi

Sistem Manajemen Inventaris Perpustakaan adalah aplikasi desktop yang dirancang untuk membantu petugas perpustakaan dalam mengelola koleksi buku secara efisien. Aplikasi ini menyediakan antarmuka berbahasa Indonesia yang user-friendly dengan fitur CRUD lengkap, pencarian cepat, dan statistik real-time.

## ✨ Fitur Utama

- **Autentikasi Pengguna**: Login dengan show/hide password dan auto-login dengan Enter
- **Manajemen Buku**: Tambah, ubah, dan hapus data buku dengan form yang lengkap
- **Pencarian**: Cari buku berdasarkan judul, penulis, atau ISBN
- **Filter**: Filter berdasarkan kategori dan status ketersediaan
- **Statistik**: Total item, total jumlah, dan total nilai koleksi
- **Nomor Urut Dinamis**: Tabel dengan nomor yang selalu berurutan (1, 2, 3...)
- **Logout**: Kembali ke halaman login tanpa restart aplikasi

## 🛠️ Teknologi

- **Frontend**: JavaFX 25.0.1, FXML, CSS
- **Backend**: Kotlin 2.2.20
- **Database**: PostgreSQL
- **Koneksi DB**: JDBC
- **IDE**: IntelliJ IDEA

## 📋 Persyaratan Sistem

- JDK 25 atau lebih tinggi
- JavaFX SDK 25.0.1
- PostgreSQL 12 atau lebih tinggi
- IntelliJ IDEA (recommended)

## 🚀 Instalasi

### 1. Clone Repository
```bash
git clone https://github.com/username/LibraryInventoryApp.git
cd LibraryInventoryApp
```

### 2. Setup Database
```sql
CREATE DATABASE library_inventory;

-- Buat tabel categories
CREATE TABLE categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

-- Buat tabel items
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
    price DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert data sample categories
INSERT INTO categories (name, description) VALUES
('Fiksi', 'Buku fiksi dan novel'),
('Non-Fiksi', 'Buku non-fiksi'),
('Teknik', 'Buku teknik dan teknologi');
```

### 3. Konfigurasi Database
Edit file `DatabaseConnection.kt`:
```kotlin
private const val URL = "jdbc:postgresql://localhost:5432/library_inventory"
private const val USER = "postgres"
private const val PASSWORD = "your_password"
```

### 4. Download JavaFX SDK
- Download dari [openjfx.io](https://openjfx.io/)
- Extract ke direktori pilihan Anda
- Catat path direktori `lib`

### 5. Konfigurasi IntelliJ
1. Buka project di IntelliJ IDEA
2. File → Project Structure → Libraries → Add JavaFX SDK
3. Run → Edit Configurations → Add VM Options:
```
--module-path "path/to/javafx-sdk/lib" --add-modules javafx.controls,javafx.fxml
```

### 6. Jalankan Aplikasi
- Jalankan `HelloApplication.kt`
- Login dengan:
  - Username: `admin`
  - Password: `admin`

## 📁 Struktur Proyek

```
LibraryInventoryApp/
├── src/main/kotlin/com/app/library/
│   ├── HelloApplication.kt          # Entry point
│   ├── LoginController.kt           # Controller login
│   ├── MainController.kt            # Controller halaman utama
│   ├── DialogItemController.kt      # Controller dialog form
│   ├── ItemRepository.kt            # Data access layer
│   ├── DatabaseConnection.kt        # Koneksi database
│   ├── Item.kt                      # Data model Item
│   ├── Category.kt                  # Data model Category
│   ├── login-view.fxml              # UI Login
│   ├── main-view.fxml               # UI Main
│   ├── dialog-item.fxml             # UI Dialog
│   └── styles.css                   # Styling
├── lib/                             # External libraries
└── README.md
```

## 💡 Cara Penggunaan

### Login
1. Masukkan username dan password
2. Klik tombol mata untuk show/hide password
3. Tekan Enter atau klik Login

### Menambah Buku
1. Klik tombol "➕ Tambah Item"
2. Isi semua field pada form
3. Klik "Simpan"

### Mencari Buku
1. Ketik keyword di search bar
2. Hasil akan muncul secara real-time

### Mengubah/Menghapus Buku
1. Pilih buku di tabel
2. Klik "Ubah" atau "Hapus" di panel detail

## ⚠️ Catatan

### JavaFX Warning
Saat menjalankan aplikasi, mungkin muncul warning:
```
WARNING: Unsupported JavaFX configuration: classes were loaded from 'unnamed module'
```
Ini adalah **warning, bukan error**. Aplikasi tetap berjalan normal. Warning ini muncul karena JavaFX dimuat dari classpath biasa, bukan sebagai module. Untuk menghilangkannya, tambahkan VM Options seperti yang dijelaskan di bagian instalasi.

## 🤝 Kontribusi

Kontribusi selalu diterima! Silakan buat pull request atau laporkan issue.

## 📄 Lisensi

Project ini dibuat untuk keperluan pembelajaran.

## 👥 Pengembang

- Safik Fahreza
- Vaizal Adi Saputra

---

**Dibuat dengan ❤️ menggunakan JavaFX dan Kotlin**
