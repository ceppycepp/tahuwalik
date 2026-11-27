package com.mycompany.tahuwalik.view;

import com.mycompany.tahuwalik.dao.MenuDAO;
import com.mycompany.tahuwalik.dao.TransaksiDAO;
import com.mycompany.tahuwalik.model.Menu;
import com.mycompany.tahuwalik.model.TransaksiDetail;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class KasirView extends JFrame {

    private static final int BATAS_QTY_RESELLER = 19; // Pembelian > 20 (mulai 21) masuk harga reseller
    private static final int POTONGAN_RESELLER = 2000;

    private final String kasir;
    private final List<Menu> daftarMenu = new ArrayList<>();
    private final MenuDAO menuDAO = new MenuDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private JComboBox<Menu> cbMenu;
    private JTextField txtHarga;
    private JLabel lblStok;
    private JSpinner spinJumlah;
    private JButton btnTambah, btnHapus, btnReset, btnBayar, btnStok, btnLaporan;
    private JTable tabelPesanan;
    private DefaultTableModel modelTabel;
    private JLabel lblGrandTotal, lblTotalItem;
    private final DecimalFormat rupiah = new DecimalFormat("#,###");

    public KasirView(String kasir) {
        this.kasir = kasir;
        initComponents();
        muatMenu();
    }

    private void initComponents() {
        setTitle("Sistem Kasir Tahu Walik");
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header Atas
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(33, 37, 41));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblJudul = new JLabel("SISTEM KASIR TAHU WALIK");
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelHeader.add(lblJudul, BorderLayout.WEST);

        JPanel panelNavigasi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelNavigasi.setOpaque(false);

        btnStok = new JButton("Kelola Stok");
        btnLaporan = new JButton("Laporan Penjualan");
        panelNavigasi.add(btnStok);
        panelNavigasi.add(btnLaporan);
        panelHeader.add(panelNavigasi, BorderLayout.EAST);

        add(panelHeader, BorderLayout.NORTH);

        // Panel Input (Kiri)
        JPanel panelInput = new JPanel(new GridLayout(0, 2, 8, 12));
        panelInput.setBorder(BorderFactory.createTitledBorder("Input Pesanan"));
        panelInput.setPreferredSize(new Dimension(340, 0));

        panelInput.add(new JLabel("Pilih Menu:"));
        cbMenu = new JComboBox<>();
        panelInput.add(cbMenu);

        panelInput.add(new JLabel("Harga Satuan:"));
        txtHarga = new JTextField("-");
        txtHarga.setEditable(false);
        panelInput.add(txtHarga);

        panelInput.add(new JLabel("Stok Tersedia:"));
        lblStok = new JLabel("-");
        lblStok.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelInput.add(lblStok);

        panelInput.add(new JLabel("Jumlah Pesan:"));
        spinJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        panelInput.add(spinJumlah);

        btnTambah = new JButton("Tambah Pesanan");
        btnTambah.setBackground(new Color(40, 167, 69));
        btnTambah.setForeground(Color.WHITE);
        panelInput.add(btnTambah);

        btnHapus = new JButton("Hapus Item");
        btnHapus.setBackground(new Color(220, 53, 69));
        btnHapus.setForeground(Color.WHITE);
        panelInput.add(btnHapus);

        btnReset = new JButton("Reset Transaksi");
        panelInput.add(btnReset);

        btnBayar = new JButton("Proses Bayar");
        btnBayar.setBackground(new Color(0, 123, 255));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelInput.add(btnBayar);

        add(panelInput, BorderLayout.WEST);

        // Panel Tabel (Tengah)
        String[] kolom = {"Menu", "Harga Satuan", "Jumlah", "Subtotal"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPesanan = new JTable(modelTabel);
        tabelPesanan.setRowHeight(24);
        add(new JScrollPane(tabelPesanan), BorderLayout.CENTER);

        // Panel Total Bawah
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panelBawah.setBackground(new Color(235, 240, 245));

        lblTotalItem = new JLabel("Total Item: 0 porsi");
        lblTotalItem.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panelBawah.add(lblTotalItem, BorderLayout.WEST);

        lblGrandTotal = new JLabel("TOTAL HARGA: Rp 0");
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblGrandTotal.setForeground(new Color(0, 102, 204));
        panelBawah.add(lblGrandTotal, BorderLayout.EAST);

        add(panelBawah, BorderLayout.SOUTH);

        // Event
        cbMenu.addActionListener(e -> tampilkanDetailMenu());
        spinJumlah.addChangeListener(e -> updatePreviewHargaMenu());
        btnTambah.addActionListener(e -> tambahPesanan());
        btnHapus.addActionListener(e -> hapusItem());
        btnReset.addActionListener(e -> resetTransaksi());
        btnBayar.addActionListener(e -> prosesBayar());
        btnStok.addActionListener(e -> new StokView(this::muatMenu).setVisible(true));
        btnLaporan.addActionListener(e -> new LaporanView().setVisible(true));
    }

    private boolean isResellerAktif(int qty) {
        return qty > BATAS_QTY_RESELLER;
    }

    private int getHargaSatuanAktif(Menu menu, int qty) {
        int hargaNormal = menu.getHarga();
        if (isResellerAktif(qty)) {
            return Math.max(0, hargaNormal - POTONGAN_RESELLER);
        }
        return hargaNormal;
    }

    private String formatHargaSatuan(Menu menu, int qty) {
        int hargaAktif = getHargaSatuanAktif(menu, qty);
        String formatted = "Rp " + rupiah.format(hargaAktif);
        return isResellerAktif(qty) ? formatted + " (Reseller)" : formatted;
    }

    private void muatMenu() {
        try {
            Menu terpilih = (Menu) cbMenu.getSelectedItem();
            int idTerpilih = terpilih == null ? -1 : terpilih.getId();

            daftarMenu.clear();
            daftarMenu.addAll(menuDAO.findAll());

            cbMenu.removeAllItems();
            for (Menu menu : daftarMenu) {
                cbMenu.addItem(menu);
            }

            if (!daftarMenu.isEmpty()) {
                if (idTerpilih != -1) {
                    for (int i = 0; i < daftarMenu.size(); i++) {
                        if (daftarMenu.get(i).getId() == idTerpilih) {
                            cbMenu.setSelectedIndex(i);
                            break;
                        }
                    }
                } else {
                    cbMenu.setSelectedIndex(0);
                }
            }
            tampilkanDetailMenu();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data menu dari database:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanDetailMenu() {
        Menu menu = (Menu) cbMenu.getSelectedItem();
        if (menu == null) {
            txtHarga.setText("-");
            lblStok.setText("-");
            return;
        }

        lblStok.setText(menu.getStok() + " porsi");
        lblStok.setForeground(menu.getStok() > 0 ? new Color(40, 167, 69) : new Color(220, 53, 69));

        int maksimal = Math.max(1, menu.getStok());
        spinJumlah.setModel(new SpinnerNumberModel(1, 1, maksimal, 1));
        spinJumlah.addChangeListener(e -> updatePreviewHargaMenu());
        updatePreviewHargaMenu();
    }

    private void updatePreviewHargaMenu() {
        Menu menu = (Menu) cbMenu.getSelectedItem();
        if (menu == null) {
            txtHarga.setText("-");
            return;
        }
        int qtyInput = (int) spinJumlah.getValue();
        int qtyTotalPerkiraan = qtyDiKeranjang(menu.getNama()) + qtyInput;
        int qtyAcuan = Math.max(qtyInput, qtyTotalPerkiraan);
        txtHarga.setText(formatHargaSatuan(menu, qtyAcuan));
    }

    private void tambahPesanan() {
        Menu menu = (Menu) cbMenu.getSelectedItem();
        if (menu == null) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada menu pada database. Tambahkan menu melalui Kelola Stok.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qty = (int) spinJumlah.getValue();
        int qtyDiKeranjang = qtyDiKeranjang(menu.getNama());
        int sisaStok = menu.getStok() - qtyDiKeranjang;

        if (sisaStok <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Stok \"" + menu.getNama() + "\" sudah habis.",
                    "Stok Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (qty > sisaStok) {
            JOptionPane.showMessageDialog(this,
                    "Stok tersedia hanya " + sisaStok + " porsi untuk \"" + menu.getNama() + "\".",
                    "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean sudahAda = false;
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            if (modelTabel.getValueAt(i, 0).equals(menu.getNama())) {
                int qtyLama = (int) modelTabel.getValueAt(i, 2);
                int qtyBaru = qtyLama + qty;
                int hargaAktif = getHargaSatuanAktif(menu, qtyBaru);
                int subtotalBaru = qtyBaru * hargaAktif;

                modelTabel.setValueAt(formatHargaSatuan(menu, qtyBaru), i, 1);
                modelTabel.setValueAt(qtyBaru, i, 2);
                modelTabel.setValueAt("Rp " + rupiah.format(subtotalBaru), i, 3);
                sudahAda = true;
                break;
            }
        }

        if (!sudahAda) {
            int hargaAktif = getHargaSatuanAktif(menu, qty);
            int subtotal = hargaAktif * qty;
            modelTabel.addRow(new Object[]{
                menu.getNama(),
                formatHargaSatuan(menu, qty),
                qty,
                "Rp " + rupiah.format(subtotal)
            });
        }

        hitungTotal();
        updatePreviewHargaMenu();
    }

    private int qtyDiKeranjang(String namaMenu) {
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            if (modelTabel.getValueAt(i, 0).equals(namaMenu)) {
                return (int) modelTabel.getValueAt(i, 2);
            }
        }
        return 0;
    }

    private void hapusItem() {
        int selectedRow = tabelPesanan.getSelectedRow();
        if (selectedRow >= 0) {
            modelTabel.removeRow(selectedRow);
            hitungTotal();
            updatePreviewHargaMenu();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Pilih baris pada tabel yang ingin dihapus!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void resetTransaksi() {
        if (modelTabel.getRowCount() == 0) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Kosongkan semua pesanan pada keranjang?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            modelTabel.setRowCount(0);
            hitungTotal();
            updatePreviewHargaMenu();
        }
    }

    private void prosesBayar() {
        if (modelTabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada pesanan yang bisa diproses.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<TransaksiDetail> items = new ArrayList<>();
        int total = 0;

        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            String nama = modelTabel.getValueAt(i, 0).toString();
            int qty = (int) modelTabel.getValueAt(i, 2);

            Menu menu = cariMenu(nama);
            if (menu == null) {
                JOptionPane.showMessageDialog(this,
                        "Menu \"" + nama + "\" tidak ditemukan di database.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int hargaAktif = getHargaSatuanAktif(menu, qty);
            TransaksiDetail item = new TransaksiDetail(menu.getId(), menu.getNama(), hargaAktif, qty);
            items.add(item);
            total += item.getSubtotal();
        }

        int jawab = JOptionPane.showConfirmDialog(this,
                "Proses pembayaran sebesar Rp " + rupiah.format(total) + "?",
                "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = transaksiDAO.simpanTransaksi(kasir, items);
            JOptionPane.showMessageDialog(this,
                    "Pembayaran berhasil!\nNo. Transaksi: " + id
                    + "\nTotal: Rp " + rupiah.format(total),
                    "Transaksi Berhasil", JOptionPane.INFORMATION_MESSAGE);

            modelTabel.setRowCount(0);
            hitungTotal();
            muatMenu();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Transaksi gagal disimpan:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            muatMenu();
        }
    }

    private Menu cariMenu(String nama) {
        for (Menu menu : daftarMenu) {
            if (menu.getNama().equals(nama)) {
                return menu;
            }
        }
        return null;
    }

    private void hitungTotal() {
        int grandTotal = 0;
        int totalItem = 0;
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            totalItem += (int) modelTabel.getValueAt(i, 2);
            String subtotalStr = modelTabel.getValueAt(i, 3).toString().replace("Rp ", "").replace(",", "");
            grandTotal += Integer.parseInt(subtotalStr);
        }
        lblTotalItem.setText("Total Item: " + totalItem + " porsi");
        lblGrandTotal.setText("TOTAL HARGA: Rp " + rupiah.format(grandTotal));
    }
}