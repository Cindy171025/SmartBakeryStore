package com.mycompany.smartbakerystore.model;

import java.io.Serializable;

/**
 * Entitas data pelanggan pada SmartBakeryStore.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MIN_PANJANG_NAMA = 2;

    private final String idPelanggan;
    private final String nama;
    private final String email;

    public Pelanggan(String idPelanggan, String nama) {
        this(idPelanggan, nama, "-");
    }

    public Pelanggan(String idPelanggan, String nama, String email) {
        if (idPelanggan == null || idPelanggan.isBlank()) {
            throw new IllegalArgumentException("ID pelanggan wajib diisi.");
        }
        if (nama == null || nama.trim().length() < MIN_PANJANG_NAMA) {
            throw new IllegalArgumentException("Nama pelanggan minimal " + MIN_PANJANG_NAMA + " karakter.");
        }
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
        this.email = (email == null || email.isBlank()) ? "-" : email.trim();
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return idPelanggan + " - " + nama;
    }
}
