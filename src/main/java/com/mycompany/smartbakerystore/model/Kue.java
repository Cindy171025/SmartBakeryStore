package com.mycompany.smartbakerystore.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Kelas abstrak entitas domain kue pada SmartBakeryStore.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public abstract class Kue implements Serializable, DapatDiskon, DapatDibungkus {
    private static final long serialVersionUID = 1L;
    public static final double HARGA_DASAR_MINIMAL = 100.0;
    public static final int STOK_MINIMAL = 0;
    public static final int BATAS_DISKON_TIER_1 = 5;
    public static final int BATAS_DISKON_TIER_2 = 10;
    public static final double PERSEN_DISKON_TIER_1 = 0.05;
    public static final double PERSEN_DISKON_TIER_2 = 0.10;

    protected String nama;
    protected double hargaDasar;
    protected int stok;
    protected String kategori = "Camilan Harian";
    protected LocalDate tanggalMasuk;
    protected String catatan = "-";
    protected boolean tersedia = true;

    /**
     * Membuat objek kue dengan validasi nama, harga dasar, dan stok awal.
     *
     * @param nama       nama kue
     * @param hargaDasar harga dasar per unit
     * @param stok       jumlah stok awal
     * @throws IllegalArgumentException jika nama kosong, harga di bawah minimal, atau stok negatif
     */
    public Kue(String nama, double hargaDasar, int stok) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama kue tidak boleh kosong.");
        }
        if (hargaDasar < HARGA_DASAR_MINIMAL) {
            throw new IllegalArgumentException("Harga dasar minimal Rp " + Math.round(HARGA_DASAR_MINIMAL) + ".");
        }
        if (stok < STOK_MINIMAL) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.nama = nama.trim();
        this.hargaDasar = hargaDasar;
        this.stok = stok;
    }

    public String getNama() { return nama; }
    public double getHargaDasar() { return hargaDasar; }
    public int getStok() { return stok; }
    public String getKategori() { return (kategori == null || kategori.isBlank()) ? "Camilan Harian" : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public void setTanggalMasuk(LocalDate tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }
    public String getCatatan() { return (catatan == null || catatan.isBlank()) ? "-" : catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    /**
     * Mengurangi stok kue setelah memvalidasi jumlah dan ketersediaan stok.
     *
     * @param jumlah jumlah stok yang dikurangi
     * @throws IllegalArgumentException jika jumlah kurang dari atau sama dengan 0
     * @throws IllegalStateException    jika stok tidak mencukupi
     */
    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (jumlah > this.stok) {
            throw new IllegalStateException("Stok \"" + nama + "\" tidak mencukupi (tersisa " + stok + ").");
        }
        this.stok -= jumlah;
    }

    @Override
    public double hitungDiskon(int jumlah, double hargaSatuan) {
        if (jumlah >= BATAS_DISKON_TIER_2) {
            return hargaSatuan * PERSEN_DISKON_TIER_2;
        }
        if (jumlah >= BATAS_DISKON_TIER_1) {
            return hargaSatuan * PERSEN_DISKON_TIER_1;
        }
        return 0.0;
    }

    @Override
    public String getJenisKemasan() {
        return "Box Mika Kecil";
    }

    /**
     * Menghitung harga jual satuan kue.
     *
     * @return harga jual per unit
     */
    public abstract double hitungHarga();

    /**
     * Menyusun ringkasan informasi kue dalam format teks.
     *
     * @return teks ringkasan kue
     */
    public String getInfoTeks() {
        return String.format("%s | Harga Dasar: Rp %.0f | Harga Jual: Rp %.0f | Stok: %d",
                nama, hargaDasar, hitungHarga(), stok);
    }

    @Override
    public String toString() {
        return getInfoTeks();
    }
}
