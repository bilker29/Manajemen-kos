package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import manajemenkos.dao.LaporanDAO;
import manajemenkos.dao.impl.LaporanDAOImpl;
import manajemenkos.model.LaporanPendapatanTipe;
import manajemenkos.model.LaporanTunggakan;
import manajemenkos.util.UITheme;

public class LaporanForm extends JPanel {

  private final LaporanDAO laporanDAO = new LaporanDAOImpl();

  private final JComboBox<String> cmbJenisLaporan = new JComboBox<>(
    new String[] { "Tunggakan per Bulan", "Pendapatan per Tipe Kamar" }
  );
  private final JComboBox<String> cmbBulan = new JComboBox<>(
    new String[] {
      "Januari",
      "Februari",
      "Maret",
      "April",
      "Mei",
      "Juni",
      "Juli",
      "Agustus",
      "September",
      "Oktober",
      "November",
      "Desember",
    }
  );
  private final JSpinner spnTahun = new JSpinner(
    new SpinnerNumberModel(2026, 2020, 2035, 1)
  );

  private final JButton btnTampilkan = UITheme.createPrimaryButton("Tampilkan");
  private final JButton btnPratinjau = UITheme.createSecondaryButton(
    "Pratinjau"
  );
  private final JButton btnCetak = UITheme.createSecondaryButton("Cetak");

  private final JLabel lblJudul = new JLabel("Laporan Manajemen Kos");
  private final JLabel lblTotal = new JLabel("Total: -");

  private final DefaultTableModel tableModel = new DefaultTableModel() {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };
  private final JTable table = new JTable(tableModel);
  private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(
    Locale.of("id", "ID")
  );

  public LaporanForm() {
    setLayout(new BorderLayout(10, 10));
    setBackground(UITheme.BG_LIGHT);
    setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    cmbBulan.setSelectedIndex(java.time.LocalDate.now().getMonthValue() - 1);
    initUI();
  }

  private void initUI() {
    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
    topPanel.setBackground(UITheme.CARD_BG);
    topPanel.setBorder(
      BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(8, 12, 8, 12)
      )
    );

    JLabel lblJenis = new JLabel("Laporan:");
    lblJenis.setFont(UITheme.FONT_BOLD);
    JLabel lblBulan = new JLabel("Bulan:");
    lblBulan.setFont(UITheme.FONT_BOLD);
    JLabel lblTahun = new JLabel("Tahun:");
    lblTahun.setFont(UITheme.FONT_BOLD);

    UITheme.styleComboBox(cmbJenisLaporan);
    UITheme.styleComboBox(cmbBulan);
    spnTahun.setFont(UITheme.FONT_REGULAR);
    spnTahun.setEditor(new JSpinner.NumberEditor(spnTahun, "#"));

    btnTampilkan.addActionListener(e -> muatLaporan());
    btnPratinjau.addActionListener(e -> tampilkanPratinjau());
    btnCetak.addActionListener(e -> cetakLaporan());

    topPanel.add(lblJenis);
    topPanel.add(cmbJenisLaporan);
    topPanel.add(lblBulan);
    topPanel.add(cmbBulan);
    topPanel.add(lblTahun);
    topPanel.add(spnTahun);
    topPanel.add(btnTampilkan);
    topPanel.add(btnPratinjau);
    topPanel.add(btnCetak);

    JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
    centerPanel.setOpaque(false);

    lblJudul.setFont(UITheme.FONT_TITLE);
    lblJudul.setForeground(UITheme.TEXT_DARK);

    UITheme.styleTable(table);
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setBorder(
      BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1)
    );

    centerPanel.add(lblJudul, BorderLayout.NORTH);
    centerPanel.add(scrollPane, BorderLayout.CENTER);

    JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
    bottomPanel.setBackground(UITheme.CARD_BG);
    bottomPanel.setBorder(
      BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
        BorderFactory.createEmptyBorder(6, 12, 6, 12)
      )
    );
    lblTotal.setFont(UITheme.FONT_BOLD);
    lblTotal.setForeground(UITheme.PRIMARY_HOVER);
    bottomPanel.add(lblTotal);

    add(topPanel, BorderLayout.NORTH);
    add(centerPanel, BorderLayout.CENTER);
    add(bottomPanel, BorderLayout.SOUTH);
  }

  private void muatLaporan() {
    String jenis = (String) cmbJenisLaporan.getSelectedItem();
    int bulan = cmbBulan.getSelectedIndex() + 1;
    int tahun = (Integer) spnTahun.getValue();
    String namaBulan = (String) cmbBulan.getSelectedItem();

    btnTampilkan.setEnabled(false);
    lblTotal.setText("Memuat data laporan...");

    if ("Tunggakan per Bulan".equals(jenis)) {
      lblJudul.setText("Laporan Tunggakan - " + namaBulan + " " + tahun);
      muatTunggakan(bulan, tahun);
    } else {
      lblJudul.setText(
        "Laporan Pendapatan per Tipe Kamar - " + namaBulan + " " + tahun
      );
      muatPendapatan(bulan, tahun);
    }
  }

  private void muatTunggakan(int bulan, int tahun) {
    new SwingWorker<List<LaporanTunggakan>, Void>() {
      @Override
      protected List<LaporanTunggakan> doInBackground() throws Exception {
        return laporanDAO.getTunggakanPerBulan(bulan, tahun);
      }

      @Override
      protected void done() {
        btnTampilkan.setEnabled(true);
        try {
          List<LaporanTunggakan> data = get();
          tableModel.setDataVector(
            new Object[0][0],
            new String[] {
              "Nomor Kamar",
              "Nama Penghuni",
              "Periode",
              "Jatuh Tempo",
              "Total Tagihan",
              "Status",
            }
          );
          long totalTunggakan = 0L;
          for (LaporanTunggakan row : data) {
            totalTunggakan += row.getTotalTagihan();
            tableModel.addRow(
              new Object[] {
                row.getNomorKamar(),
                row.getNamaPenghuni(),
                String.format("%02d/%d", row.getBulan(), row.getTahun()),
                row.getTanggalJatuhTempo(),
                rupiah.format(row.getTotalTagihan()),
                row.getStatus(),
              }
            );
          }
          lblTotal.setText(
            data.isEmpty()
              ? "Tidak ada tunggakan pada periode ini."
              : "Jumlah Menunggak: " +
                data.size() +
                " | Total Tunggakan: " +
                rupiah.format(totalTunggakan)
          );
        } catch (Exception ex) {
          lblTotal.setText("Gagal memuat laporan.");
          JOptionPane.showMessageDialog(
            LaporanForm.this,
            "Error saat memuat laporan tunggakan: " + ex.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
          );
        }
      }
    }
      .execute();
  }

  private void muatPendapatan(int bulan, int tahun) {
    new SwingWorker<List<LaporanPendapatanTipe>, Void>() {
      @Override
      protected List<LaporanPendapatanTipe> doInBackground() throws Exception {
        return laporanDAO.getPendapatanPerTipeKamar(bulan, tahun);
      }

      @Override
      protected void done() {
        btnTampilkan.setEnabled(true);
        try {
          List<LaporanPendapatanTipe> data = get();
          tableModel.setDataVector(
            new Object[0][0],
            new String[] {
              "Tipe Kamar",
              "Jumlah Tagihan Lunas",
              "Total Pendapatan",
            }
          );
          int totalTagihan = 0;
          long grandTotal = 0L;
          for (LaporanPendapatanTipe row : data) {
            totalTagihan += row.getJumlahTagihan();
            grandTotal += row.getTotalPendapatan();
            tableModel.addRow(
              new Object[] {
                row.getNamaTipe(),
                row.getJumlahTagihan(),
                rupiah.format(row.getTotalPendapatan()),
              }
            );
          }
          lblTotal.setText(
            "Total Tagihan Lunas: " +
              totalTagihan +
              " | Grand Total: " +
              rupiah.format(grandTotal)
          );
        } catch (Exception ex) {
          lblTotal.setText("Gagal memuat laporan.");
          JOptionPane.showMessageDialog(
            LaporanForm.this,
            "Error saat memuat laporan pendapatan: " + ex.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
          );
        }
      }
    }
      .execute();
  }

  private void tampilkanPratinjau() {
    if (tableModel.getRowCount() == 0) {
      JOptionPane.showMessageDialog(
        this,
        "Belum ada data laporan untuk dipratinjau. Klik Tampilkan terlebih dahulu.",
        "Pratinjau Kosong",
        JOptionPane.INFORMATION_MESSAGE
      );
      return;
    }

    StringBuilder sb = new StringBuilder();
    sb.append(lblJudul.getText()).append("\n");
    sb.append("============================================================\n");
    for (int col = 0; col < tableModel.getColumnCount(); col++) {
      sb.append(tableModel.getColumnName(col));
      if (col < tableModel.getColumnCount() - 1) {
        sb.append(" | ");
      }
    }
    sb.append(
      "\n------------------------------------------------------------\n"
    );
    for (int row = 0; row < tableModel.getRowCount(); row++) {
      for (int col = 0; col < tableModel.getColumnCount(); col++) {
        sb.append(tableModel.getValueAt(row, col));
        if (col < tableModel.getColumnCount() - 1) {
          sb.append(" | ");
        }
      }
      sb.append("\n");
    }
    sb.append("============================================================\n");
    sb.append(lblTotal.getText()).append("\n");

    JTextArea area = new JTextArea(sb.toString());
    area.setEditable(false);
    area.setFont(new Font("Consolas", Font.PLAIN, 12));
    area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JDialog dialog = new JDialog(
      SwingUtilities.getWindowAncestor(this),
      "Pratinjau Laporan",
      JDialog.ModalityType.APPLICATION_MODAL
    );
    dialog.setSize(680, 420);
    dialog.setLocationRelativeTo(this);
    dialog.add(new JScrollPane(area), BorderLayout.CENTER);

    JButton btnCetakDariPreview = UITheme.createPrimaryButton("Cetak Sekarang");
    btnCetakDariPreview.addActionListener(e -> {
      dialog.dispose();
      cetakLaporan();
    });
    JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    south.add(btnCetakDariPreview);
    dialog.add(south, BorderLayout.SOUTH);

    dialog.setVisible(true);
  }

  private void cetakLaporan() {
    if (tableModel.getRowCount() == 0) {
      JOptionPane.showMessageDialog(
        this,
        "Belum ada data laporan untuk dicetak. Klik Tampilkan terlebih dahulu.",
        "Data Kosong",
        JOptionPane.INFORMATION_MESSAGE
      );
      return;
    }
    try {
      MessageFormat header = new MessageFormat(lblJudul.getText());
      MessageFormat footer = new MessageFormat(
        lblTotal.getText() + " | Halaman {0}"
      );
      boolean selesai = table.print(JTable.PrintMode.FIT_WIDTH, header, footer);
      if (selesai) {
        JOptionPane.showMessageDialog(
          this,
          "Laporan berhasil dikirim ke printer.",
          "Cetak Selesai",
          JOptionPane.INFORMATION_MESSAGE
        );
      }
    } catch (PrinterException ex) {
      JOptionPane.showMessageDialog(
        this,
        "Gagal mencetak laporan: " + ex.getMessage(),
        "Kesalahan Cetak",
        JOptionPane.ERROR_MESSAGE
      );
    }
  }
}

// Update: Format pratinjau dan cetak laporan tunggakan/pendapatan (F6)
