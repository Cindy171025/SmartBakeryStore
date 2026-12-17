package com.mycompany.smartbakerystore.model;

/**
 * Kontrak untuk produk kue yang memiliki jenis kemasan standar.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public interface DapatDibungkus {
    /**
     * Mengembalikan informasi jenis kemasan produk.
     *
     * @return nama jenis kemasan
     */
    String getJenisKemasan();
}
