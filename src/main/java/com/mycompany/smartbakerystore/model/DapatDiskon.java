package com.mycompany.smartbakerystore.model;

/**
 * Kontrak untuk produk kue yang dapat memperoleh potongan harga.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public interface DapatDiskon {
    /**
     * Menghitung potongan harga per unit berdasarkan jumlah beli dan harga satuan.
     *
     * @param jumlah      jumlah unit dibeli
     * @param hargaSatuan harga per unit
     * @return nominal diskon per unit
     */
    double hitungDiskon(int jumlah, double hargaSatuan);
}
