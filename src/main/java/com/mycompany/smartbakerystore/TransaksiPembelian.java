package com.mycompany.smartbakerystore;

import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;

public class TransaksiPembelian {

    public static void prosesBeli(Pelanggan pelanggan, Kue kue) {
        prosesBeli(pelanggan, kue, 1.0);
    }

    public static String prosesBeli(Pelanggan pelanggan, Kue kue, double jumlahBeli) {
        if (pelanggan == null || kue == null) {
            return "Gagal: Pelanggan atau kue tidak valid.";
        }
        if (jumlahBeli <= 0) {
            return "Gagal: Jumlah/berat/tier pembelian harus lebih dari 0.";
        }

        double hargaSatuan = getHargaSatuan(kue);
        Double stokTersedia = getStokTersedia(kue);

        if (stokTersedia != null && jumlahBeli > stokTersedia + 1e-9) {
            return "Gagal: Stok/jumlah \"" + kue.getNama() + "\" tidak mencukupi (tersedia: "
                    + formatAngka(stokTersedia) + ", diminta: " + formatAngka(jumlahBeli) + ").";
        }

        double subtotal = hargaSatuan * jumlahBeli;
        double diskon = 0;
        if (kue instanceof DapatDiskon) {
            double diskonDasar = ((DapatDiskon) kue).hitungDiskon();
            double totalDasar = kue.hitungHarga();
            if (totalDasar > 0) {
                diskon = (diskonDasar / totalDasar) * subtotal;
            } else {
                diskon = diskonDasar;
            }
        }
        double totalBayar = Math.max(0, subtotal - diskon);

        if (stokTersedia != null) {
            kurangiStok(kue, stokTersedia - jumlahBeli);
        }

        System.out.println("\n-----------------------------------------");
        System.out.println("             STRUK PEMBELIAN             ");
        System.out.println("-----------------------------------------");
        System.out.println("Pelanggan : " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan() + ")");
        System.out.println("Produk    : " + kue.getNama());
        System.out.println("Jumlah Beli: " + formatAngka(jumlahBeli));
        System.out.println("Subtotal  : Rp " + formatAngka(subtotal));
        System.out.println("Diskon    : Rp " + formatAngka(diskon));
        System.out.println("Total Bayar: Rp " + formatAngka(totalBayar));
        System.out.println("Status    : Transaksi berhasil dicatat.");
        kue.jenisPenyajian();

        String infoBungkus = "";
        if (kue instanceof DapatDibungkus) {
            ((DapatDibungkus) kue).bungkus();
            infoBungkus = " | Kemasan: Dibungkus";
        }
        System.out.println("-----------------------------------------");

        String catatan = "Pelanggan: " + pelanggan.getNama()
                + " (" + pelanggan.getIdPelanggan() + ")"
                + " | Produk: " + kue.getNama()
                + " | Beli: " + formatAngka(jumlahBeli)
                + " | Diskon: Rp " + formatAngka(diskon)
                + " | Total: Rp " + formatAngka(totalBayar)
                + infoBungkus;

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            pipaTulis.write(catatan + "\n");
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }

        return catatan;
    }

    private static double getHargaSatuan(Kue kue) {
        if (kue == null) {
            return 0;
        }
        if (kue.harga > 0) {
            return kue.harga;
        }
        return kue.hitungHarga();
    }

    private static Double getStokTersedia(Kue kue) {
        if (kue instanceof KueBasah) {
            return getDoubleField(kue, "berat");
        }
        if (kue instanceof KueTart) {
            return getDoubleField(kue, "ukuranTier");
        }
        if (kue instanceof KueKering) {
            Integer pcs = getIntField(kue, "jumlahPcs");
            return pcs != null ? pcs.doubleValue() : null;
        }
        if (kue instanceof KueTradisional) {
            Integer biji = getIntField(kue, "jumlahBiji");
            return biji != null ? biji.doubleValue() : null;
        }
        return null;
    }

    private static void kurangiStok(Kue kue, double sisa) {
        double nilaiAman = Math.max(0.0, sisa);
        if (kue instanceof KueBasah) {
            setDoubleField(kue, "berat", nilaiAman);
        } else if (kue instanceof KueTart) {
            setDoubleField(kue, "ukuranTier", nilaiAman);
        } else if (kue instanceof KueKering) {
            setIntField(kue, "jumlahPcs", (int) Math.round(nilaiAman));
        } else if (kue instanceof KueTradisional) {
            setIntField(kue, "jumlahBiji", (int) Math.round(nilaiAman));
        }
    }

    private static Double getDoubleField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getDouble(target);
        } catch (Exception e) {
            return null;
        }
    }

    private static Integer getIntField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.getInt(target);
        } catch (Exception e) {
            return null;
        }
    }

    private static void setDoubleField(Object target, String fieldName, double value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setDouble(target, value);
        } catch (Exception ignored) {
        }
    }

    private static void setIntField(Object target, String fieldName, int value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setInt(target, value);
        } catch (Exception ignored) {
        }
    }

    private static String formatAngka(double nilai) {
        if (Math.abs(nilai - Math.round(nilai)) < 1e-6) {
            return String.valueOf(Math.round(nilai));
        }
        return String.format("%.1f", nilai);
    }
}