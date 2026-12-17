package com.mycompany.smartbakerystore.model;

/**
 * Komponen logika produksi internal untuk memproses pembuatan dan penambahan stok kue.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class DapurProduksi {
    private final String namaDapur;

    public DapurProduksi(String namaDapur) {
        this.namaDapur = (namaDapur == null || namaDapur.isBlank()) ? "Dapur Produksi Utama" : namaDapur.trim();
    }

    public String getNamaDapur() {
        return namaDapur;
    }

    /**
     * Memproduksi sejumlah kue baru ke dalam toko.
     *
     * @param toko   instance model toko
     * @param kue    objek kue yang diproduksi
     * @throws IllegalArgumentException jika toko atau kue bernilai null
     */
    public void produksiKue(SmartBakeryStore toko, Kue kue) {
        if (toko == null || kue == null) {
            throw new IllegalArgumentException("Toko dan objek kue wajib diisi.");
        }
        toko.tambahKue(kue);
    }
}
