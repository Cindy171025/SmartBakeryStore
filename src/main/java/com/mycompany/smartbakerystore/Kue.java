package com.mycompany.smartbakerystore;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Kue implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String nama;
    protected double harga;

    protected String kategori = "Umum";
    protected LocalDate tanggalMasuk;
    protected String catatan = "-";
    protected boolean tersedia = true;

    public static int totalKueBerhasilDibuat = 0;

    public Kue(String nama, double harga) throws Exception {
        if (harga < 0) {
            throw new Exception("Harga dasar kue tidak boleh bernilai negatif!");
        }
        this.nama = nama;
        this.harga = harga;
        totalKueBerhasilDibuat++;
    }

    public String getNama() { return this.nama; }
    public double getHarga() { return this.harga; }

    public String getKategori() {
        return (kategori == null || kategori.isBlank()) ? "Umum" : kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? "-" : catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    public void jenisPenyajian() {
        System.out.println("-> Penyajian umum: Disajikan di dalam kotak kue standar.");
    }

    public abstract double hitungHarga();

    public String getInfoTeks() {
        return String.format("%s | Dasar: Rp %.0f | Akhir: Rp %.0f",
                this.nama, this.harga, this.hitungHarga());
    }

    public String getDetailLengkap() {
        String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
        String status = tersedia ? "Tersedia di etalase" : "Habis / Tidak aktif";
        return getInfoTeks()
                + "\nKategori      : " + getKategori()
                + "\nTanggal Masuk : " + tgl
                + "\nStatus        : " + status
                + "\nCatatan       : " + getCatatan();
    }

    @Override
    public String toString() {
        return "Nama Kue     : " + nama + "\nHarga Dasar  : Rp " + harga;
    }
}