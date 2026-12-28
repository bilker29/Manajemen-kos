package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import manajemenkos.dao.KamarDAO;
import manajemenkos.dao.TagihanDAO;
import manajemenkos.dao.impl.KamarDAOImpl;
import manajemenkos.dao.impl.TagihanDAOImpl;
import manajemenkos.model.Kamar;
import manajemenkos.model.Tagihan;
import manajemenkos.util.UITheme;

public class PencarianPanel extends JPanel {

  private final KamarDAO kamarDAO = new KamarDAOImpl();
  private final TagihanDAO tagihanDAO = new TagihanDAOImpl();

  private final JComboBox<String> cmbJenis = new JComboBox<>(
    new String[] { "Kamar Tersedia", "Status Tagihan" }
  );
  private final JComboBox<String> cmbFilter = new JComboBox<>();
  private final JButton btnCari = UITheme.createPrimaryButton("Cari");
  private final JLabel lblInfo = new JLabel("Pilih filter lalu klik Cari.");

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

  public PencarianPanel() {
    setLayout(new BorderLayout(10, 10));
    setBackground(UITheme.BG_LIGHT);
    setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    initUI();
    updateFilterOptions();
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

    JLabel lblJenis = new JLabel("Jenis Data:");
    lblJenis.setFont(UITheme.FONT_BOLD);
    JLabel lblFilter = new JLabel("Filter Status:");
    lblFilter.setFont(UITheme.FONT_BOLD);

    UITheme.styleComboBox(cmbJenis);
    UITheme.styleComboBox(cmbFilter);

    cmbJenis.addActionListener(e -> updateFilterOptions());
    btnCari.addActionListener(e -> jalankanPencarian());

    topPanel.add(lblJenis);
    topPanel.add(cmbJenis);
    topPanel.add(lblFilter);
    topPanel.add(cmbFilter);
    topPanel.add(btnCari);

    UITheme.styleTable(table);
    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setBorder(
      BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1)
    );

    lblInfo.setFont(UITheme.FONT_SUBTITLE);
    lblInfo.setForeground(UITheme.TEXT_MUTED);

    add(topPanel, BorderLayout.NORTH);
    add(scrollPane, BorderLayout.CENTER);
    add(lblInfo, BorderLayout.SOUTH);
  }

  private void updateFilterOptions() {
    cmbFilter.removeAllItems();
    String jenis = (String) cmbJenis.getSelectedItem();
    if ("Kamar Tersedia".equals(jenis)) {
      cmbFilter.addItem("KOSONG");
      cmbFilter.addItem("TERISI");
      cmbFilter.addItem("PERBAIKAN");
      cmbFilter.addItem("SEMUA");
    } else {
      cmbFilter.addItem("BELUM_LUNAS");
      cmbFilter.addItem("CICIL");
      cmbFilter.addItem("LUNAS");
      cmbFilter.addItem("SEMUA");
    }
  }

  private void jalankanPencarian() {
    String jenis = (String) cmbJenis.getSelectedItem();
    String status = (String) cmbFilter.getSelectedItem();
    btnCari.setEnabled(false);
    lblInfo.setText("Memuat data dari database...");

    if ("Kamar Tersedia".equals(jenis)) {
      cariKamar(status);
    } else {
      cariTagihan(status);
    }
  }

  private void cariKamar(String status) {
    new SwingWorker<List<Kamar>, Void>() {
      @Override
      protected List<Kamar> doInBackground() throws Exception {
        if ("SEMUA".equals(status)) {
          return kamarDAO.findAll();
        }
        return kamarDAO.findByStatus(status);
      }

      @Override
      protected void done() {
        btnCari.setEnabled(true);
        try {
          List<Kamar> hasil = get();
          tableModel.setDataVector(
            new Object[0][0],
            new String[] { "ID", "Nomor Kamar", "Lantai", "Status" }
          );
          for (Kamar k : hasil) {
            tableModel.addRow(
              new Object[] {
                k.getIdKamar(),
                k.getNomorKamar(),
                k.getLantai(),
                k.getStatus(),
              }
            );
          }
          lblInfo.setText(
            hasil.isEmpty()
              ? "Tidak ada data kamar dengan status " + status + "."
              : "Ditemukan " + hasil.size() + " kamar (" + status + ")."
          );
        } catch (Exception ex) {
          lblInfo.setText("Gagal memuat data kamar.");
          JOptionPane.showMessageDialog(
            PencarianPanel.this,
            "Error saat mencari kamar: " + ex.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
          );
        }
      }
    }
      .execute();
  }

  private void cariTagihan(String status) {
    new SwingWorker<List<Tagihan>, Void>() {
      @Override
      protected List<Tagihan> doInBackground() throws Exception {
        if ("SEMUA".equals(status)) {
          return tagihanDAO.findAll();
        }
        return tagihanDAO.findByStatus(status);
      }

      @Override
      protected void done() {
        btnCari.setEnabled(true);
        try {
          List<Tagihan> hasil = get();
          tableModel.setDataVector(
            new Object[0][0],
            new String[] {
              "ID",
              "Kamar",
              "Penghuni",
              "Periode",
              "Jatuh Tempo",
              "Total",
              "Status",
            }
          );
          for (Tagihan t : hasil) {
            tableModel.addRow(
              new Object[] {
                t.getIdTagihan(),
                t.getNomorKamar(),
                t.getNamaPenghuni(),
                String.format("%02d/%d", t.getBulan(), t.getTahun()),
                t.getTanggalJatuhTempo(),
                rupiah.format(t.getTotalTagihan()),
                t.getStatus(),
              }
            );
          }
          lblInfo.setText(
            hasil.isEmpty()
              ? "Tidak ada data tagihan dengan status " + status + "."
              : "Ditemukan " + hasil.size() + " tagihan (" + status + ")."
          );
        } catch (Exception ex) {
          lblInfo.setText("Gagal memuat data tagihan.");
          JOptionPane.showMessageDialog(
            PencarianPanel.this,
            "Error saat mencari tagihan: " + ex.getMessage(),
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
          );
        }
      }
    }
      .execute();
  }
}

// Update: Panel pencarian kamar dan tagihan (F5)
