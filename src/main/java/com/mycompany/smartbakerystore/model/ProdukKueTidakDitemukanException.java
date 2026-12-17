package com.mycompany.smartbakerystore.model;

/**
 * Exception bisnis ketika produk kue yang dicari tidak ditemukan pada katalog.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class ProdukKueTidakDitemukanException extends Exception {
    /**
     * Membuat exception baru dengan pesan kesalahan.
     *
     * @param message deskripsi kesalahan
     */
    public ProdukKueTidakDitemukanException(String message) {
        super(message);
    }
}
