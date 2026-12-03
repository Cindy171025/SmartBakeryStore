package com.mycompany.smartbakerystore;

public class KueKering extends Kue implements DapatDibungkus, DapatDiskon {
    private int jumlahPcs;
    private double hargaPerPcs;

    public KueKering(String nama, int jumlahPcs, double hargaPerPcs) throws Exception {
        super(nama, hargaPerPcs);
        this.jumlahPcs = jumlahPcs;
        this.hargaPerPcs = hargaPerPcs;
    }

    @Override
    public double hitungHarga() {
        return jumlahPcs * hargaPerPcs;
    }

    @Override
    public void bungkus() {
        System.out.println("[Kue Kering] Mengemas " + getNama() + " ke dalam toples / box.");
    }

    @Override
    public double hitungDiskon() {
        return hitungHarga() * 0.10; // Diskon 10%
    }

    @Override
    public void jenisPenyajian() {
        System.out.println("-> Penyajian Kue Kering: Disajikan di piring saji atau toples.");
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Kue Kering] %s | %d pcs x Rp %.0f | Total: Rp %.0f | Diskon: Rp %.0f | Toples/Box",
                this.nama, this.jumlahPcs, this.hargaPerPcs, this.hitungHarga(), this.hitungDiskon());
    }

    @Override
    public String toString() {
        return super.toString() + "\nTipe         : Kue Kering\nJumlah Pcs   : " + jumlahPcs;
    }
}