package com.mycompany.smartbakerystore.model;

/**
 * Produk kue tradisional dengan aturan harga dan kemasan khusus.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class KueTradisional extends Kue {
    private static final long serialVersionUID = 1L;
    private static final double FAKTOR_HARGA = 1.0;

    public KueTradisional(String nama, double hargaDasar, int stok) {
        super(nama, hargaDasar, stok);
    }

    @Override
    public double hitungHarga() {
        return hargaDasar * FAKTOR_HARGA;
    }

    @Override
    public String getJenisKemasan() {
        return "Kertas Bungkus";
    }
}
