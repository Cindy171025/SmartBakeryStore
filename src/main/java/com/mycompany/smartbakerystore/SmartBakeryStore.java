package com.mycompany.smartbakerystore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class SmartBakeryStore {
    private String namaToko;
    private DapurProduksi dapurUtama;
    private ArrayList<Kue> daftarKue;
    private HashMap<String, Pelanggan> dataPelanggan;

    public SmartBakeryStore(String namaToko) {
        this.namaToko = namaToko;
        this.dapurUtama = new DapurProduksi("Dapur Utama Pusat", 10);
        this.daftarKue = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaToko() {
        System.out.println("\n*** Menginisialisasi " + this.namaToko + " ***");
        dapurUtama.mulaiPanggang();
    }

    public String getInfoDapur() {
        return dapurUtama != null ? dapurUtama.toString() : "Dapur Utama Pusat";
    }

    public void setNamaToko(String namaToko) {
        if (namaToko != null && !namaToko.isBlank()) {
            this.namaToko = namaToko.trim();
        }
    }

    public void tambahKue(Kue k) {
        daftarKue.add(k);
        System.out.println("-> Sukses! Kue ditambahkan ke etalase. (Total: " + daftarKue.size() + ")");
    }

    public void hapusKue(int index) {
        if (index < 0 || index >= daftarKue.size()) {
            throw new IndexOutOfBoundsException("Indeks kue tidak valid.");
        }
        daftarKue.remove(index);
        Kue.totalKueBerhasilDibuat = daftarKue.size();
    }

    public boolean isIdPelangganTerdaftar(String id) {
        if (id == null) return false;
        return dataPelanggan.containsKey(id.trim().toUpperCase());
    }

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan(), p);
        System.out.println("-> Berhasil mendaftarkan pelanggan!");
    }

    public void lihatEtalase() {
        if (daftarKue.isEmpty()) {
            System.out.println("Etalase masih kosong.");
            return;
        }
        for (int i = 0; i < daftarKue.size(); i++) {
            System.out.println((i + 1) + ". " + daftarKue.get(i).toString());
            System.out.println("Harga Akhir : Rp " + daftarKue.get(i).hitungHarga());

            if (daftarKue.get(i) instanceof DapatDiskon) {
                System.out.println("Diskon      : Rp " + ((DapatDiskon) daftarKue.get(i)).hitungDiskon());
            }
            System.out.println("-----------------------------------------");
        }
    }

    public Kue cariKueObjek(String keyword) throws ProdukKueTidakDitemukanException {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new ProdukKueTidakDitemukanException("Nama kue tidak boleh kosong.");
        }
        String target = keyword.trim();
        for (Kue k : daftarKue) {
            if (k.getNama().equalsIgnoreCase(target)) {
                return k;
            }
        }
        throw new ProdukKueTidakDitemukanException("Produk kue dengan nama '" + target + "' tidak terdaftar di etalase toko.");
    }

    public void cariKue(String keyword) throws ProdukKueTidakDitemukanException {
        System.out.println("\nMencari Kue dengan Nama: " + keyword);
        boolean ketemu = false;
        for (Kue k : daftarKue) {
            if (k.getNama().equalsIgnoreCase(keyword)) {
                System.out.println(k.toString());
                System.out.println("Harga Akhir : Rp " + k.hitungHarga());
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new ProdukKueTidakDitemukanException("Gagal: Produk kue dengan nama '" + keyword + "' tidak terdaftar di etalase toko.");
        }
    }

    public String cariKueEksakTeks(String keyword) throws ProdukKueTidakDitemukanException {
        Kue k = cariKueObjek(keyword);
        StringBuilder sb = new StringBuilder();
        sb.append("Ditemukan: ").append(k.getInfoTeks());
        if (k instanceof DapatDiskon) {
            sb.append(" [Dapat Diskon]");
        }
        if (k instanceof DapatDibungkus) {
            sb.append(" [Dapat Dibungkus]");
        }
        return sb.toString();
    }

    public String cariPelangganTeks(String id) {
        if (id == null || id.trim().isEmpty()) {
            return "Masukkan ID pelanggan terlebih dahulu.";
        }
        Pelanggan p = dataPelanggan.get(id.trim());
        if (p != null) {
            return "Ditemukan: ID " + p.getIdPelanggan() + " | Nama: " + p.getNama();
        }
        return "Pelanggan dengan ID \"" + id.trim() + "\" tidak terdaftar.";
    }

    public void cariPelanggan(String id) {
        if (dataPelanggan.containsKey(id)) {
            System.out.println("Ditemukan! Nama Pelanggan: " + dataPelanggan.get(id).getNama());
        } else {
            System.out.println("Pelanggan dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total Pelanggan Terdaftar: " + dataPelanggan.size());
        for (Pelanggan p : dataPelanggan.values()) {
            System.out.println("- ID: " + p.getIdPelanggan() + " | Nama: " + p.getNama());
        }
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_bakery.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarKue);
            mesinPembeku.writeObject(this.dataPelanggan);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data kue & pelanggan berhasil disimpan ke data_bakery.dat!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_bakery.dat");
            if (!cekFile.exists()) {
                return;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarKue = (ArrayList<Kue>) mesinPembangkit.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();

            Kue.totalKueBerhasilDibuat = this.daftarKue.size();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data toko berhasil dimuat ulang dari penyimpanan.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n--- RIWAYAT LOG TRANSAKSI ---");
        try {
            File fileLog = new File("log_transaksi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log transaksi toko.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }

    public String getNamaToko() {
        return this.namaToko;
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
    }

    public String getEtalaseTeks() {
        if (daftarKue.isEmpty()) {
            return "Etalase masih kosong. Silakan tambahkan kue baru.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarKue.size(); i++) {
            Kue k = daftarKue.get(i);
            sb.append(i + 1).append(". ").append(k.getInfoTeks());
            if (k instanceof DapatDiskon) {
                sb.append(" [Dapat Diskon]");
            }
            if (k instanceof DapatDibungkus) {
                sb.append(" [Dapat Dibungkus]");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public String cariKueLiveTeks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getEtalaseTeks();
        }
        String cari = keyword.trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Kue k : daftarKue) {
            if (k.getNama().toLowerCase().contains(cari)) {
                sb.append(nomor++).append(". ").append(k.getInfoTeks()).append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada kue yang cocok dengan kata kunci: \"" + keyword + "\"";
        }
        return sb.toString();
    }

    public String getDaftarPelangganTeks() {
        if (dataPelanggan.isEmpty()) {
            return "Belum ada pelanggan terdaftar.";
        }
        StringBuilder sb = new StringBuilder();
        int no = 1;
        for (Pelanggan p : dataPelanggan.values()) {
            sb.append(no++).append(". ID: ").append(p.getIdPelanggan())
              .append(" | Nama: ").append(p.getNama()).append("\n");
        }
        return sb.toString();
    }

    public String getRiwayatTransaksiTeks() {
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            return "Belum ada riwayat transaksi di log_transaksi.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log_transaksi.txt.";
        }
        return sb.length() == 0 ? "Belum ada riwayat transaksi." : sb.toString();
    }

    public ArrayList<Kue> getDaftarKue() { return daftarKue; }
    public ArrayList<Pelanggan> getSemuaPelangganList() { return new ArrayList<>(dataPelanggan.values()); }
    public Pelanggan getPelanggan(String id) { return dataPelanggan.get(id); }
    public Kue getKueInt(int index) { return daftarKue.get(index); }
    public int getJumlahKue() { return daftarKue.size(); }
}