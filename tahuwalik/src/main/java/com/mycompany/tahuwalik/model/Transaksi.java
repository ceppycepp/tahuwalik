package com.mycompany.tahuwalik.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Header transaksi penjualan beserta daftar detail itemnya.
 */
public class Transaksi {

    private int id;
    private LocalDateTime tanggal;
    private int total;
    private String kasir;
    private int totalItem;
    private final List<TransaksiDetail> details = new ArrayList<>();

    public Transaksi() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getKasir() {
        return kasir;
    }

    public void setKasir(String kasir) {
        this.kasir = kasir;
    }

    public int getTotalItem() {
        return totalItem;
    }

    public void setTotalItem(int totalItem) {
        this.totalItem = totalItem;
    }

    public List<TransaksiDetail> getDetails() {
        return details;
    }
}
