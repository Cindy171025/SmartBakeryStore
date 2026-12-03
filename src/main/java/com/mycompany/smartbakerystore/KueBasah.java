package com.mycompany.smartbakerystore;

public class KueBasah extends Kue implements DapatDibungkus, DapatDiskon {
    private double berat;
    private double hargaPerKilo;

    public KueBasah(String nama, double berat, double hargaPerKilo) throws Exception {
        super(nama, hargaPerKilo);
        this.berat = berat;
        this.hargaPerKilo = hargaPerKilo;
    }

    @Override
    public double hitungHarga() {
        return berat * hargaPerKilo;
    }

    @Override
    public void bungkus() {
        System.out.println("[Kue Basah] Mengemas " + getNama() + " ke dalam kotak kue.");
    }

    @Override
    public double hitungDiskon() {
        return hitungHarga() * 0.05; // Diskon 5%
    }

    @Override
    public void jenisPenyajian() {
        System.out.println("-> Penyajian Kue Basah: Disajikan segar dengan alas daun pisang.");
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Kue Basah] %s | %.1f Kg x Rp %.0f | Total: Rp %.0f | Diskon: Rp %.0f | Kotak",
                this.nama, this.berat, this.hargaPerKilo, this.hitungHarga(), this.hitungDiskon());
    }

    @Override
    public String toString() {
        return super.toString() + "\nTipe         : Kue Basah\nBerat        : " + berat + " Kg";
    }
}