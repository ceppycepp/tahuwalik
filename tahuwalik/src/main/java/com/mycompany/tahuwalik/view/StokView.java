package com.mycompany.tahuwalik.view;

import com.mycompany.tahuwalik.dao.MenuDAO;
import com.mycompany.tahuwalik.model.Menu;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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

/**
 * Halaman untuk melihat stok, menambah stok, mengubah harga, dan menambah menu.
 */
public class StokView extends JFrame {

    private final MenuDAO menuDAO = new MenuDAO();
    private final Runnable onChanged;
    private final DecimalFormat rupiah = new DecimalFormat("#,###");

    private JTable tabelStok;
    private DefaultTableModel modelTabel;
    private JSpinner spinTambahStok;
    private JTextField txtHargaBaru;
    private JButton btnTambahStok, btnUbahHarga;
    private JTextField txtNama, txtHarga;
    private JSpinner spinStokAwal;
    private JButton btnTambahMenu;

    public StokView(Runnable onChanged) {
        this.onChanged = onChanged;
        initComponents();
        muatData();
    }

    private void initComponents() {
        setTitle("Kelola Stok Menu - Tahu Walik");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(33, 37, 41));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblJudul = new JLabel("KELOLA STOK MENU");
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelHeader.add(lblJudul, BorderLayout.WEST);
        add(panelHeader, BorderLayout.NORTH);

        // Tabel stok
        String[] kolom = {"ID", "Nama Menu", "Harga", "Stok"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelStok = new JTable(modelTabel);
        tabelStok.setRowHeight(24);
        tabelStok.getSelectionModel().addListSelectionListener(e -> isiHargaTerpilih());
        add(new JScrollPane(tabelStok), BorderLayout.CENTER);

        // Panel bawah: tambah stok & tambah menu
        JPanel panelBawah = new JPanel(new GridLayout(1, 2, 12, 0));
        panelBawah.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        // Panel tambah stok / ubah harga
        JPanel panelStok = new JPanel(new GridLayout(0, 2, 8, 8));
        panelStok.setBorder(BorderFactory.createTitledBorder("Menu Terpilih"));

        panelStok.add(new JLabel("Jumlah Tambah Stok:"));
        spinTambahStok = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));
        panelStok.add(spinTambahStok);

        panelStok.add(new JLabel("Harga Baru (Rp):"));
        txtHargaBaru = new JTextField();
        panelStok.add(txtHargaBaru);

        btnTambahStok = new JButton("Tambah Stok");
        btnTambahStok.setBackground(new Color(40, 167, 69));
        btnTambahStok.setForeground(Color.WHITE);
        panelStok.add(btnTambahStok);

        btnUbahHarga = new JButton("Ubah Harga");
        panelStok.add(btnUbahHarga);

        panelBawah.add(panelStok);

        // Panel tambah menu baru
        JPanel panelMenu = new JPanel(new GridLayout(0, 2, 8, 8));
        panelMenu.setBorder(BorderFactory.createTitledBorder("Tambah Menu Baru"));

        panelMenu.add(new JLabel("Nama Menu:"));
        txtNama = new JTextField();
        panelMenu.add(txtNama);

        panelMenu.add(new JLabel("Harga (Rp):"));
        txtHarga = new JTextField();
        panelMenu.add(txtHarga);

        panelMenu.add(new JLabel("Stok Awal:"));
        spinStokAwal = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        panelMenu.add(spinStokAwal);

        panelMenu.add(new JLabel(""));
        btnTambahMenu = new JButton("Simpan Menu Baru");
        btnTambahMenu.setBackground(new Color(0, 123, 255));
        btnTambahMenu.setForeground(Color.WHITE);
        panelMenu.add(btnTambahMenu);

        panelBawah.add(panelMenu);
        panelBawah.setPreferredSize(new Dimension(0, 150));
        add(panelBawah, BorderLayout.SOUTH);

        btnTambahStok.addActionListener(e -> tambahStok());
        btnUbahHarga.addActionListener(e -> ubahHarga());
        btnTambahMenu.addActionListener(e -> tambahMenu());
    }

    private void muatData() {
        try {
            List<Menu> daftar = menuDAO.findAll();
            modelTabel.setRowCount(0);
            for (Menu menu : daftar) {
                modelTabel.addRow(new Object[]{
                    menu.getId(),
                    menu.getNama(),
                    "Rp " + rupiah.format(menu.getHarga()),
                    menu.getStok()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data stok:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void isiHargaTerpilih() {
        int row = tabelStok.getSelectedRow();
        if (row >= 0) {
            String harga = modelTabel.getValueAt(row, 2).toString().replace("Rp ", "").replace(",", "");
            txtHargaBaru.setText(harga);
        }
    }

    private int idTerpilih() {
        int row = tabelStok.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih menu pada tabel terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return (int) modelTabel.getValueAt(row, 0);
    }

    private void tambahStok() {
        int id = idTerpilih();
        if (id == -1) {
            return;
        }

        int jumlah = (int) spinTambahStok.getValue();
        try {
            menuDAO.tambahStok(id, jumlah);
            muatData();
            beritahuPerubahan();
            JOptionPane.showMessageDialog(this,
                    "Stok berhasil ditambahkan sebanyak " + jumlah + ".",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menambah stok:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubahHarga() {
        int id = idTerpilih();
        if (id == -1) {
            return;
        }

        int harga = parseAngka(txtHargaBaru.getText());
        if (harga <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Harga harus berupa angka lebih dari 0.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            menuDAO.updateHarga(id, harga);
            muatData();
            beritahuPerubahan();
            JOptionPane.showMessageDialog(this,
                    "Harga berhasil diubah menjadi Rp " + rupiah.format(harga) + ".",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mengubah harga:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahMenu() {
        String nama = txtNama.getText().trim();
        int harga = parseAngka(txtHarga.getText());
        int stok = (int) spinStokAwal.getValue();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama menu tidak boleh kosong.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (harga <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Harga harus berupa angka lebih dari 0.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            menuDAO.tambahMenu(nama, harga, stok);
            txtNama.setText("");
            txtHarga.setText("");
            spinStokAwal.setValue(0);
            muatData();
            beritahuPerubahan();
            JOptionPane.showMessageDialog(this,
                    "Menu \"" + nama + "\" berhasil ditambahkan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menambah menu:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void beritahuPerubahan() {
        if (onChanged != null) {
            onChanged.run();
        }
    }

    private int parseAngka(String teks) {
        if (teks == null) {
            return -1;
        }
        String hanyaAngka = teks.replaceAll("[^0-9]", "");
        if (hanyaAngka.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(hanyaAngka);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
