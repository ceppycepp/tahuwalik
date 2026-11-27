package com.mycompany.tahuwalik.model;

/**
 * Satu baris item pada sebuah transaksi penjualan.
 */
public class TransaksiDetail {

    private int menuId;
    private String namaMenu;
    private int harga;
    private int qty;
    private int subtotal;

    public TransaksiDetail() {
    }

    public TransaksiDetail(int menuId, String namaMenu, int harga, int qty) {
        this(menuId, namaMenu, harga, qty, harga * qty);
    }

    public TransaksiDetail(int menuId, String namaMenu, int harga, int qty, int subtotal) {
        this.menuId = menuId;
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.qty = qty;
        this.subtotal = subtotal;
    }

    public int getMenuId() {
        return menuId;
    }

    public void setMenuId(int menuId) {
        this.menuId = menuId;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public int getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(int subtotal) {
        this.subtotal = subtotal;
    }
}
