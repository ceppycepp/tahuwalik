package com.mycompany.tahuwalik.view;

import com.mycompany.tahuwalik.dao.TransaksiDAO;
import com.mycompany.tahuwalik.model.Transaksi;
import com.mycompany.tahuwalik.model.TransaksiDetail;
import com.mycompany.tahuwalik.util.DatabaseConnection;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class LaporanView extends JFrame {

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();
    private final DecimalFormat rupiah = new DecimalFormat("#,###");
    private final DateTimeFormatter formatTanggal = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private final List<Transaksi> dataLaporan = new ArrayList<>();

    private JSpinner spinDari, spinSampai;
    private JButton btnTampil, btnCetak;
    private JTable tabelLaporan;
    private DefaultTableModel modelTabel;
    private JLabel lblJumlahTransaksi, lblTotalItem, lblTotalOmzet;

    public LaporanView() {
        initComponents();
        tampilkanLaporan();
    }

    private void initComponents() {
        setTitle("Laporan Penjualan - Tahu Walik");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(33, 37, 41));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblJudul = new JLabel("LAPORAN PENJUALAN");
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panelHeader.add(lblJudul, BorderLayout.WEST);

        // Filter tanggal & Tombol Cetak
        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelFilter.setBorder(BorderFactory.createTitledBorder("Filter Tanggal"));

        LocalDate hariIni = LocalDate.now();
        Date awalBulan = toDate(hariIni.withDayOfMonth(1));
        Date akhir = toDate(hariIni);

        panelFilter.add(new JLabel("Dari:"));
        spinDari = new JSpinner(new SpinnerDateModel(awalBulan, null, null, Calendar.DAY_OF_MONTH));
        spinDari.setEditor(new JSpinner.DateEditor(spinDari, "dd-MM-yyyy"));
        spinDari.setPreferredSize(new Dimension(110, 26));
        panelFilter.add(spinDari);

        panelFilter.add(new JLabel("Sampai:"));
        spinSampai = new JSpinner(new SpinnerDateModel(akhir, null, null, Calendar.DAY_OF_MONTH));
        spinSampai.setEditor(new JSpinner.DateEditor(spinSampai, "dd-MM-yyyy"));
        spinSampai.setPreferredSize(new Dimension(110, 26));
        panelFilter.add(spinSampai);

        btnTampil = new JButton("Tampilkan");
        btnTampil.setBackground(new Color(0, 123, 255));
        btnTampil.setForeground(Color.WHITE);
        panelFilter.add(btnTampil);

        btnCetak = new JButton("Cetak Laporan");
        btnCetak.setBackground(new Color(40, 167, 69));
        btnCetak.setForeground(Color.WHITE);
        panelFilter.add(btnCetak);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelHeader, BorderLayout.NORTH);
        panelAtas.add(panelFilter, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        // Tabel laporan
        String[] kolom = {"No", "Tanggal", "Kasir", "Jumlah Item", "Total"};
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelLaporan = new JTable(modelTabel);
        tabelLaporan.setRowHeight(24);
        tabelLaporan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    tampilkanDetail();
                }
            }
        });
        add(new JScrollPane(tabelLaporan), BorderLayout.CENTER);

        // Ringkasan bawah
        JPanel panelRingkasan = new JPanel(new GridLayout(1, 3, 10, 0));
        panelRingkasan.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));
        panelRingkasan.setBackground(new Color(235, 240, 245));

        lblJumlahTransaksi = new JLabel("Jumlah Transaksi: 0");
        lblJumlahTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelRingkasan.add(lblJumlahTransaksi);

        lblTotalItem = new JLabel("Total Item: 0 porsi");
        lblTotalItem.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelRingkasan.add(lblTotalItem);

        lblTotalOmzet = new JLabel("Total Omzet: Rp 0");
        lblTotalOmzet.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalOmzet.setForeground(new Color(0, 102, 204));
        panelRingkasan.add(lblTotalOmzet);

        add(panelRingkasan, BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> tampilkanLaporan());
        btnCetak.addActionListener(e -> cetakLaporan());
    }

    private void cetakLaporan() {
        try {
            String reportPath = "src/main/java/reports/laporanpenjualan.jrxml";
            JasperReport jr = JasperCompileManager.compileReport(reportPath);

            try (Connection conn = DatabaseConnection.getConnection()) {
                Map<String, Object> param = new HashMap<>();
                JasperPrint jp = JasperFillManager.fillReport(jr, param, conn);
                JasperViewer.viewReport(jp, false);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal mencetak laporan: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void tampilkanLaporan() {
        LocalDate dari = toLocalDate((Date) spinDari.getValue());
        LocalDate sampai = toLocalDate((Date) spinSampai.getValue());

        if (dari.isAfter(sampai)) {
            JOptionPane.showMessageDialog(this,
                    "Tanggal awal tidak boleh melebihi tanggal akhir.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            dataLaporan.clear();
            dataLaporan.addAll(transaksiDAO.laporan(dari, sampai));

            modelTabel.setRowCount(0);
            int totalItem = 0;
            int totalOmzet = 0;

            int no = 1;
            for (Transaksi trx : dataLaporan) {
                modelTabel.addRow(new Object[]{
                    no++,
                    trx.getTanggal() == null ? "-" : trx.getTanggal().format(formatTanggal),
                    trx.getKasir() == null ? "-" : trx.getKasir(),
                    trx.getTotalItem(),
                    "Rp " + rupiah.format(trx.getTotal())
                });
                totalItem += trx.getTotalItem();
                totalOmzet += trx.getTotal();
            }

            lblJumlahTransaksi.setText("Jumlah Transaksi: " + dataLaporan.size());
            lblTotalItem.setText("Total Item: " + totalItem + " porsi");
            lblTotalOmzet.setText("Total Omzet: Rp " + rupiah.format(totalOmzet));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat laporan:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tampilkanDetail() {
        int row = tabelLaporan.getSelectedRow();
        if (row < 0 || row >= dataLaporan.size()) {
            return;
        }

        Transaksi trx = dataLaporan.get(row);
        try {
            List<TransaksiDetail> details = transaksiDAO.findDetail(trx.getId());

            String[] kolom = {"Menu", "Harga", "Qty", "Subtotal"};
            DefaultTableModel model = new DefaultTableModel(kolom, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };

            for (TransaksiDetail d : details) {
                model.addRow(new Object[]{
                    d.getNamaMenu(),
                    "Rp " + rupiah.format(d.getHarga()),
                    d.getQty(),
                    "Rp " + rupiah.format(d.getSubtotal())
                });
            }

            JTable tabel = new JTable(model);
            tabel.setRowHeight(22);
            JScrollPane scroll = new JScrollPane(tabel);
            scroll.setPreferredSize(new Dimension(420, Math.min(300, 60 + details.size() * 24)));

            String judul = "Detail Transaksi #" + trx.getId()
                    + (trx.getTanggal() == null ? "" : " - " + trx.getTanggal().format(formatTanggal));
            JOptionPane.showMessageDialog(this, scroll, judul, JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat detail transaksi:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private Date toDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}