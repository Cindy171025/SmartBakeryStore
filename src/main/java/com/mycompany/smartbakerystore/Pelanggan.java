package com.mycompany.smartbakerystore;

import java.io.Serializable;

public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idPelanggan;
    private String nama;
    private String email;

    public Pelanggan(String idPelanggan, String nama) {
        this(idPelanggan, nama, "-");
    }

    public Pelanggan(String idPelanggan, String nama, String email) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
        this.email = email;
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }

    public String getEmail() {
        return (email == null || email.isBlank()) ? "-" : email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}