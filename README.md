# SmartBakeryStore

Aplikasi manajemen toko kue berbasis **Java** dan **JavaFX** dengan struktur paket **MVC** yang dikelola menggunakan **Apache Maven**.

## Struktur Paket Utama
- `com.mycompany.smartbakerystore` — `Launcher` dan `MainBakery` (titik masuk dan siklus hidup aplikasi).
- `com.mycompany.smartbakerystore.model` — Kelas model domain toko kue, jenis kue, pelanggan, dan transaksi.
- `com.mycompany.smartbakerystore.view` — Komponen tampilan / antarmuka (`DashboardView.fxml` pada `src/main/resources/fxml/DashboardView.fxml`).
- `com.mycompany.smartbakerystore.controller` — `DashboardController` dan `DialogHelper` untuk menghubungkan tampilan dengan logika aplikasi.
- `com.mycompany.smartbakerystore.test` — `ModelTest` pada `Test Packages` untuk pengujian model.

## Cara Menjalankan
1. Pastikan seluruh berkas sumber (`.java` dan `.fxml`) serta `pom.xml` sudah tersimpan.
2. Jalankan proyek dari IDE atau terminal Maven menggunakan goal `exec:java` yang mengarah ke `com.mycompany.smartbakerystore.Launcher`.

## Catatan Penyimpanan Data
Jika terdapat berkas penyimpanan lama (`.dat`) dari struktur paket sebelumnya, hapus atau cadangkan berkas lama tersebut lalu simpan ulang data dari aplikasi agar format objek sesuai dengan paket saat ini.
