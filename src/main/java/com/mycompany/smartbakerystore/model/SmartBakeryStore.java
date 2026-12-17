package com.mycompany.smartbakerystore.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Mengelola katalog kue, data pelanggan, aturan bisnis, serta penyimpanan persisten File I/O.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class SmartBakeryStore {
    public static final String DEFAULT_FILE_DATABASE = "data_bakery.dat";
    public static final String DEFAULT_FILE_LOG = TransaksiPembelian.DEFAULT_FILE_LOG;
    private static final String NAMA_TOKO_DEFAULT = "Smart Bakery Store";
    private static final int MIN_NAMA_TOKO = 3;

    private String namaToko;
    private final String fileDatabase;
    private final String fileLog;
    private ArrayList<Kue> daftarKue;
    private Map<String, Pelanggan> dataPelanggan;

    /**
     * Membuat instance toko dengan nama tertentu dan berkas default.
     *
     * @param namaToko nama toko bakery
     */
    public SmartBakeryStore(String namaToko) {
        this(namaToko, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    /**
     * Membuat instance toko dengan konfigurasi berkas database dan log khusus.
     *
     * @param namaToko     nama toko bakery
     * @param fileDatabase nama/path berkas serialisasi (.dat)
     * @param fileLog      nama/path berkas log transaksi (.txt)
     */
    public SmartBakeryStore(String namaToko, String fileDatabase, String fileLog) {
        this.namaToko = (namaToko == null || namaToko.isBlank()) ? NAMA_TOKO_DEFAULT : namaToko.trim();
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.daftarKue = new ArrayList<>();
        this.dataPelanggan = new LinkedHashMap<>();
    }

    /**
     * Mengambil nama toko saat ini.
     *
     * @return nama toko
     */
    public String getNamaToko() {
        return namaToko;
    }

    /**
     * Memperbarui nama toko setelah memvalidasi panjang minimal karakter.
     *
     * @param namaToko nama toko baru
     * @throws IllegalArgumentException jika nama toko kosong atau kurang dari panjang minimal
     */
    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().length() < MIN_NAMA_TOKO) {
            throw new IllegalArgumentException("Nama toko minimal " + MIN_NAMA_TOKO + " karakter.");
        }
        this.namaToko = namaToko.trim();
    }

    /**
     * Mengembalikan daftar kue yang bersifat read-only untuk menjaga enkapsulasi.
     *
     * @return daftar kue yang tidak dapat dimodifikasi langsung dari luar
     */
    public List<Kue> getDaftarKue() {
        return Collections.unmodifiableList(daftarKue);
    }

    /**
     * Mengambil jumlah total kue di etalase.
     *
     * @return jumlah item kue
     */
    public int getJumlahKue() {
        return daftarKue.size();
    }

    /**
     * Mengembalikan daftar seluruh pelanggan yang bersifat read-only.
     *
     * @return daftar pelanggan read-only
     */
    public List<Pelanggan> getSemuaPelangganList() {
        return Collections.unmodifiableList(new ArrayList<>(dataPelanggan.values()));
    }

    /**
     * Mengambil jumlah pelanggan terdaftar.
     *
     * @return jumlah pelanggan
     */
    public int getJumlahPelanggan() {
        return dataPelanggan.size();
    }

    /**
     * Menambahkan objek kue baru ke dalam daftar katalog toko.
     *
     * @param kueBaru objek kue yang akan ditambahkan
     * @throws IllegalArgumentException jika {@code kueBaru} bernilai {@code null}
     */
    public void tambahKue(Kue kueBaru) {
        if (kueBaru == null) {
            throw new IllegalArgumentException("Objek kue tidak boleh null.");
        }
        daftarKue.add(kueBaru);
    }

    /**
     * Menghapus item kue berdasarkan indeks pada daftar katalog.
     *
     * @param index indeks kue yang akan dihapus
     * @throws IndexOutOfBoundsException jika indeks di luar rentang daftar kue
     */
    public void hapusKue(int index) {
        if (index < 0 || index >= daftarKue.size()) {
            throw new IndexOutOfBoundsException("Indeks kue tidak valid.");
        }
        daftarKue.remove(index);
    }

    /**
     * Mencari kue secara eksak (mengabaikan huruf kapital) berdasarkan nama.
     *
     * @param nama nama kue yang dicari
     * @return objek {@link Kue} yang cocok
     * @throws ProdukKueTidakDitemukanException jika nama kosong atau kue tidak ditemukan
     */
    public Kue cariKueEksak(String nama) throws ProdukKueTidakDitemukanException {
        if (nama == null || nama.isBlank()) {
            throw new ProdukKueTidakDitemukanException("Nama kue yang dicari tidak boleh kosong.");
        }
        for (Kue k : daftarKue) {
            if (k.getNama().equalsIgnoreCase(nama.trim())) {
                return k;
            }
        }
        throw new ProdukKueTidakDitemukanException("Kue \"" + nama + "\" tidak ditemukan.");
    }

    /**
     * Mendaftarkan pelanggan baru dan menolak duplikasi ID pelanggan.
     *
     * @param pelanggan objek pelanggan baru
     * @throws IllegalArgumentException jika data {@code null} atau ID sudah terdaftar
     */
    public void tambahPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Data pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelanggan.getIdPelanggan())) {
            throw new IllegalArgumentException(
                    "ID Pelanggan \"" + pelanggan.getIdPelanggan() + "\" sudah terdaftar."
            );
        }
        dataPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
    }

    /**
     * Mencari pelanggan berdasarkan ID atau nama (case-insensitive).
     *
     * @param kunci ID pelanggan atau nama pelanggan
     * @return objek {@link Pelanggan} jika ditemukan, atau {@code null} jika tidak ada
     */
    public Pelanggan cariPelangganByIdAtauNama(String kunci) {
        if (kunci == null || kunci.isBlank()) {
            return null;
        }
        String cari = kunci.trim();
        if (dataPelanggan.containsKey(cari)) {
            return dataPelanggan.get(cari);
        }
        for (Pelanggan p : dataPelanggan.values()) {
            if (p.getNama().equalsIgnoreCase(cari)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Memproses pembelian satu atau beberapa jenis kue sekaligus, memperbarui stok,
     * dan mencatat transaksi ke berkas log.
     *
     * @param pelanggan pelanggan pembeli
     * @param items     daftar item kue dalam satu transaksi
     * @param tanggal   tanggal pembelian
     * @param kemasan   jenis kemasan
     * @return teks struk transaksi
     * @throws IllegalArgumentException jika daftar item kosong
     * @throws IllegalStateException    jika stok kue tidak mencukupi
     * @throws IOException              jika gagal menulis ke berkas log
     */
    public String prosesPembelianMultiKue(Pelanggan pelanggan,
                                          List<TransaksiPembelian.ItemTransaksi> items,
                                          LocalDate tanggal,
                                          String kemasan) throws IOException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Pilih minimal 1 kue untuk diproses.");
        }
        for (TransaksiPembelian.ItemTransaksi item : items) {
            for (Kue k : daftarKue) {
                if (k.getNama().equalsIgnoreCase(item.getNamaKue())) {
                    k.kurangiStok(item.getQty());
                    break;
                }
            }
        }
        return TransaksiPembelian.catatTransaksiMultiItem(pelanggan, items, tanggal, kemasan, fileLog);
    }

    /**
     * Menyimpan koleksi kue dan data pelanggan ke berkas serialisasi (.dat).
     *
     * @throws IOException jika terjadi kesalahan saat menulis berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(daftarKue);
            oos.writeObject(new LinkedHashMap<>(dataPelanggan));
        }
    }

    /**
     * Memuat koleksi kue dan data pelanggan dari berkas serialisasi (.dat) bila tersedia.
     *
     * @throws IOException            jika terjadi kesalahan membaca berkas
     * @throws ClassNotFoundException jika struktur kelas serialisasi tidak sesuai
     */
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File file = new File(fileDatabase);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            daftarKue = (ArrayList<Kue>) ois.readObject();
            dataPelanggan = (Map<String, Pelanggan>) ois.readObject();
        }
    }

    /**
     * Membaca seluruh isi berkas log transaksi sebagai teks.
     *
     * @return isi log transaksi atau pesan status jika belum ada log
     */
    public String getRiwayatTransaksiTeks() {
        File logFile = new File(fileLog);
        if (!logFile.exists()) {
            return "Belum ada riwayat transaksi.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(logFile)) {
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca riwayat transaksi: " + e.getMessage();
        }
        return sb.toString();
    }
}
