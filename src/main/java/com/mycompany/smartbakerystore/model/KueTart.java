package com.mycompany.smartbakerystore.model;

/**
 * Produk kue tart dengan aturan harga dan kemasan khusus.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class KueTart extends Kue {
    private static final long serialVersionUID = 1L;
    private static final double FAKTOR_HARGA = 1.25;

    public KueTart(String nama, double hargaDasar, int stok) {
        super(nama, hargaDasar, stok);
    }

    @Override
    public double hitungHarga() {
        return hargaDasar * FAKTOR_HARGA;
    }

    @Override
    public String getJenisKemasan() {
        return "Box Hampers Premium";
    }
}
