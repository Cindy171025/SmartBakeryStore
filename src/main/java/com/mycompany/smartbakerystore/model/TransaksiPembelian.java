package com.mycompany.smartbakerystore.model;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Layanan pencatatan transaksi pembelian multi-item beserta diskon dan kemasan ke berkas log.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class TransaksiPembelian {
    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";
    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Merepresentasikan satu baris item kue dalam satu transaksi pembelian.
     */
    public static class ItemTransaksi {
        private final String namaKue;
        private final int qty;
        private final double hargaSatuan;
        private final double diskonPerUnit;

        public ItemTransaksi(String namaKue, int qty, double hargaSatuan, double diskonPerUnit) {
            if (namaKue == null || namaKue.isBlank()) {
                throw new IllegalArgumentException("Nama kue tidak boleh kosong.");
            }
            if (qty <= 0) {
                throw new IllegalArgumentException("Jumlah beli harus lebih dari 0.");
            }
            this.namaKue = namaKue.trim();
            this.qty = qty;
            this.hargaSatuan = hargaSatuan;
            this.diskonPerUnit = Math.max(0.0, diskonPerUnit);
        }

        public String getNamaKue() { return namaKue; }
        public int getQty() { return qty; }
        public double getHargaSatuan() { return hargaSatuan; }
        public double getDiskonPerUnit() { return diskonPerUnit; }
        public double getTotalDiskon() { return diskonPerUnit * qty; }
        public double getTotalBayar() { return Math.max(0.0, (hargaSatuan * qty) - getTotalDiskon()); }
    }

    /**
     * Mencatat satu atau beberapa item kue sekaligus ke berkas log dan mengembalikan struk.
     *
     * @param pelanggan pelanggan yang melakukan transaksi
     * @param items     daftar item kue yang dibeli
     * @param tanggal   tanggal transaksi
     * @param kemasan   jenis kemasan
     * @param pathLog   jalur berkas log tujuan
     * @return ringkasan struk pembelian
     * @throws IOException jika terjadi kegagalan saat menulis ke berkas log
     */
    public static String catatTransaksiMultiItem(Pelanggan pelanggan,
                                                  List<ItemTransaksi> items,
                                                  LocalDate tanggal,
                                                  String kemasan,
                                                  String pathLog) throws IOException {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan wajib dipilih.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Keranjang pembelian tidak boleh kosong.");
        }
        LocalDate tgl = (tanggal != null) ? tanggal : LocalDate.now();
        String namaKemasan = (kemasan == null || kemasan.isBlank()) ? "Box Mika Kecil" : kemasan.trim();
        String waktuCatat = LocalDateTime.now().format(FORMAT_WAKTU);

        double totalDiskonSemua = 0.0;
        double totalBayarSemua = 0.0;
        StringBuilder struk = new StringBuilder();
        struk.append("Pelanggan : ").append(pelanggan.getNama()).append("\n")
             .append("Tanggal   : ").append(tgl).append("\n")
             .append("Kemasan   : ").append(namaKemasan).append("\n")
             .append("Detail Item:\n");

        try (PrintWriter out = new PrintWriter(new FileWriter(pathLog, true))) {
            for (ItemTransaksi item : items) {
                double dsk = item.getTotalDiskon();
                double byr = item.getTotalBayar();
                totalDiskonSemua += dsk;
                totalBayarSemua += byr;

                String barisLog = "[" + waktuCatat + "] Tgl: " + tgl
                        + " | Pelanggan: " + pelanggan.getNama()
                        + " | Kue: " + item.getNamaKue()
                        + " | Qty: " + item.getQty()
                        + " | Diskon: Rp " + Math.round(dsk)
                        + " | Total: Rp " + Math.round(byr)
                        + " | Kemasan: " + namaKemasan;
                out.println(barisLog);

                struk.append("  - ").append(item.getNamaKue())
                     .append(" (").append(item.getQty()).append("x)")
                     .append(" | Diskon: Rp ").append(Math.round(dsk))
                     .append(" | Total: Rp ").append(Math.round(byr)).append("\n");
            }
        }

        struk.append("Total Diskon: Rp ").append(Math.round(totalDiskonSemua)).append("\n")
             .append("Total Bayar : Rp ").append(Math.round(totalBayarSemua));
        return struk.toString();
    }
}
