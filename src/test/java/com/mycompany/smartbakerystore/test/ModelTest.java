package com.mycompany.smartbakerystore.test;

import com.mycompany.smartbakerystore.model.KueBasah;
import com.mycompany.smartbakerystore.model.KueKering;
import com.mycompany.smartbakerystore.model.KueTart;
import com.mycompany.smartbakerystore.model.KueTradisional;
import com.mycompany.smartbakerystore.model.Pelanggan;

public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN PENGUJIAN MODEL SMART BAKERY STORE ===");

        // TC-01 (Positive): Pembuatan objek kue & pelanggan valid
        try {
            KueBasah risoles = new KueBasah("Risoles Mayo", 5000.0, 30);
            KueKering nastar = new KueKering("Nastar Keju", 65000.0, 15);
            KueTart redVelvet = new KueTart("Red Velvet Tart", 180000.0, 5);
            KueTradisional klepon = new KueTradisional("Klepon Pandan", 3000.0, 40);
            Pelanggan pelanggan = new Pelanggan("PLG-01", "Cindy Oktia");

            assert "Risoles Mayo".equals(risoles.getNama()) : "Nama KueBasah tidak sesuai";
            assert risoles.hitungHarga() > 0 : "Harga KueBasah harus lebih dari 0";
            assert "Cindy Oktia".equals(pelanggan.getNama()) : "Nama Pelanggan tidak sesuai";

            System.out.println("[PASS] TC-01: Pembuatan objek model & perhitungan harga valid.");
            System.out.println("  - Kue Basah      : " + risoles.getNama()
                    + " | Kemasan: " + risoles.getJenisKemasan()
                    + " | Harga: " + risoles.hitungHarga());
            System.out.println("  - Kue Kering     : " + nastar.getNama()
                    + " | Kemasan: " + nastar.getJenisKemasan()
                    + " | Harga: " + nastar.hitungHarga());
            System.out.println("  - Kue Tart       : " + redVelvet.getNama()
                    + " | Kemasan: " + redVelvet.getJenisKemasan()
                    + " | Harga: " + redVelvet.hitungHarga());
            System.out.println("  - Kue Tradisional: " + klepon.getNama()
                    + " | Kemasan: " + klepon.getJenisKemasan()
                    + " | Harga: " + klepon.hitungHarga());
            System.out.println("  - Pelanggan      : " + pelanggan.getNama());
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Validasi menolak harga dasar negatif / tidak valid
        try {
            new KueBasah("Kue Error", -1000.0, 10);
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException untuk harga negatif.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Harga tidak valid ditolak -> " + e.getMessage());
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-02: " + e.getMessage());
        }
    }
}
