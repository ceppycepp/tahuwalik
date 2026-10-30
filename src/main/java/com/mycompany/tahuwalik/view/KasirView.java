package com.mycompany.tahuwalik.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.DecimalFormat;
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

    private final String[] namaMenu = {
        "Tahu Walik",
        "Siomay",
        "Tahu Bakso",
        "Tahu Walik Mercon",
        "Combro",
        "Ayam Kipas Crispy",
        "Kaki Naga"
    };

    private final int[] hargaMenu = {
        13000,
        15000,
        13000,
        13000,
        12000,
        15000,
        12000
    };

    private JComboBox<String> cbMenu;
    private JTextField txtHarga;
    private JSpinner spinJumlah;
    private JButton btnTambah, btnHapus, btnReset;
    private JTable tabelPesanan;
    private DefaultTableModel modelTabel;
    private JLabel lblGrandTotal, lblTotalItem;
    private final DecimalFormat rupiah = new DecimalFormat("#,###");

    public KasirView() {
        setTitle("Sistem Kasir Tahu Walik");
        setSize(780, 520);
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

        add(panelHeader, BorderLayout.NORTH);

        // Panel Input (Kiri)
        JPanel panelInput = new JPanel(new GridLayout(6, 2, 8, 12));
        panelInput.setBorder(BorderFactory.createTitledBorder("Input Pesanan"));
        panelInput.setPreferredSize(new Dimension(320, 0));

        panelInput.add(new JLabel("Pilih Menu:"));
        cbMenu = new JComboBox<>(namaMenu);
        panelInput.add(cbMenu);

        panelInput.add(new JLabel("Harga Satuan:"));
        txtHarga = new JTextField("Rp " + rupiah.format(hargaMenu[0]));
        txtHarga.setEditable(false);
        panelInput.add(txtHarga);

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

        cbMenu.addActionListener(e -> {
            int idx = cbMenu.getSelectedIndex();
            txtHarga.setText("Rp " + rupiah.format(hargaMenu[idx]));
        });

        btnTambah.addActionListener(e -> tambahPesanan());

        btnHapus.addActionListener(e -> {
            int selectedRow = tabelPesanan.getSelectedRow();
            if (selectedRow >= 0) {
                modelTabel.removeRow(selectedRow);
                hitungTotal();
            } else {
                JOptionPane.showMessageDialog(this, "Pilih baris pada tabel yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnReset.addActionListener(e -> {
            modelTabel.setRowCount(0);
            hitungTotal();
        });
    }

    private void tambahPesanan() {
        int idx = cbMenu.getSelectedIndex();
        String menu = namaMenu[idx];
        int harga = hargaMenu[idx];
        int qty = (int) spinJumlah.getValue();
        int subtotal = harga * qty;

        boolean sudahAda = false;
        for (int i = 0; i < modelTabel.getRowCount(); i++) {
            if (modelTabel.getValueAt(i, 0).equals(menu)) {
                int qtyLama = (int) modelTabel.getValueAt(i, 2);
                int qtyBaru = qtyLama + qty;
                int subtotalBaru = qtyBaru * harga;

                modelTabel.setValueAt(qtyBaru, i, 2);
                modelTabel.setValueAt("Rp " + rupiah.format(subtotalBaru), i, 3);
                sudahAda = true;
                break;
            }
        }

        if (!sudahAda) {
            modelTabel.addRow(new Object[]{
                menu,
                "Rp " + rupiah.format(harga),
                qty,
                "Rp " + rupiah.format(subtotal)
            });
        }

        hitungTotal();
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