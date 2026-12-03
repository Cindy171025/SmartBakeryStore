package com.mycompany.smartbakerystore;

public class KueTradisional extends Kue implements DapatDibungkus, DapatDiskon {
    private int jumlahBiji;
    private double hargaPerBiji;

    public KueTradisional(String nama, int jumlahBiji, double hargaPerBiji) throws Exception {
        super(nama, hargaPerBiji);
        this.jumlahBiji = jumlahBiji;
        this.hargaPerBiji = hargaPerBiji;
    }

    @Override
    public double hitungHarga() {
        return jumlahBiji * hargaPerBiji;
    }

    @Override
    public void bungkus() {
        System.out.println("[Kue Tradisional] Membungkus " + getNama() + " dengan daun pisang.");
    }

    @Override
    public double hitungDiskon() {
        return hitungHarga() * 0.10; // Diskon 10%
    }

    @Override
    public void jenisPenyajian() {
        System.out.println("-> Penyajian Kue Tradisional: Disajikan di atas tampah anyaman bambu.");
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Kue Tradisional] %s | %d biji x Rp %.0f | Total: Rp %.0f | Diskon: Rp %.0f | Daun Pisang",
                this.nama, this.jumlahBiji, this.hargaPerBiji, this.hitungHarga(), this.hitungDiskon());
    }

    @Override
    public String toString() {
        return super.toString() + "\nTipe         : Kue Tradisional\nJumlah Biji  : " + jumlahBiji;
    }
}