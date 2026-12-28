package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import manajemenkos.dao.KeluhanDAO;
import manajemenkos.dao.impl.KeluhanDAOImpl;
import manajemenkos.model.Keluhan;
import manajemenkos.util.UITheme;

public class KeluhanForm extends JPanel {

  private final KeluhanDAO keluhanDAO = new KeluhanDAOImpl();

  private JTextField txtIdKamar;
  private JTextField txtIdPelapor;
  private JTextField txtTanggalLapor;
  private JComboBox<String> cbStatus;
  private JTextArea txtDeskripsi;

  private JComboBox<String> cbFilterStatus;
  private JTable table;
  private DefaultTableModel tableModel;

  private int selectedIdKeluhan = -1;

  public KeluhanForm() {
    setLayout(new BorderLayout(12, 12));
    setBackground(UITheme.BG_LIGHT);
    setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

    initUI();
    loadData();
  }

  private void initUI() {
    // Panel Form Input (Atas)
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBackground(UITheme.BG_LIGHT);
    formPanel.setBorder(
      BorderFactory.createTitledBorder("Form Pencatatan Keluhan & Perbaikan")
    );

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(6, 8, 6, 8);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.NORTHWEST;

    txtIdKamar = new JTextField(10);
    txtIdPelapor = new JTextField(10);
    txtTanggalLapor = new JTextField(LocalDate.now().toString(), 12);
    cbStatus = new JComboBox<>(new String[] { "Baru", "Diproses", "Selesai" });
    txtDeskripsi = new JTextArea(3, 28);
    txtDeskripsi.setLineWrap(true);
    txtDeskripsi.setWrapStyleWord(true);
    JScrollPane scrollDesc = new JScrollPane(txtDeskripsi);

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 0;
    formPanel.add(new JLabel("ID Kamar:"), gbc);
    gbc.gridx = 1;
    gbc.weightx = 0.3;
    formPanel.add(txtIdKamar, gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;
    formPanel.add(new JLabel("ID Pelapor:"), gbc);
    gbc.gridx = 3;
    gbc.weightx = 0.3;
    formPanel.add(txtIdPelapor, gbc);

    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Tanggal Lapor (YYYY-MM-DD):"), gbc);
    gbc.gridx = 1;
    gbc.weightx = 0.3;
    formPanel.add(txtTanggalLapor, gbc);

    gbc.gridx = 2;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Status:"), gbc);
    gbc.gridx = 3;
    gbc.weightx = 0.3;
    formPanel.add(cbStatus, gbc);

    gbc.gridx = 0;
    gbc.gridy = 2;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Deskripsi Keluhan:"), gbc);
    gbc.gridx = 1;
    gbc.gridwidth = 3;
    gbc.weightx = 1.0;
    formPanel.add(scrollDesc, gbc);
    gbc.gridwidth = 1;

    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    btnPanel.setOpaque(false);

    JButton btnSimpan = new JButton("Simpan");
    JButton btnUpdate = new JButton("Perbarui");
    JButton btnUbahStatus = new JButton("Ubah Status");
    JButton btnHapus = new JButton("Hapus");
    JButton btnReset = new JButton("Reset");

    btnSimpan.addActionListener(e -> simpanKeluhan());
    btnUpdate.addActionListener(e -> updateKeluhan());
    btnUbahStatus.addActionListener(e -> ubahStatusSaja());
    btnHapus.addActionListener(e -> hapusKeluhan());
    btnReset.addActionListener(e -> resetForm());

    btnPanel.add(btnSimpan);
    btnPanel.add(btnUpdate);
    btnPanel.add(btnUbahStatus);
    btnPanel.add(btnHapus);
    btnPanel.add(btnReset);

    gbc.gridx = 1;
    gbc.gridy = 3;
    gbc.gridwidth = 3;
    formPanel.add(btnPanel, gbc);

    JPanel tableContainer = new JPanel(new BorderLayout(8, 8));
    tableContainer.setBackground(UITheme.BG_LIGHT);

    JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    filterPanel.setOpaque(false);
    filterPanel.add(new JLabel("Filter Status:"));
    cbFilterStatus = new JComboBox<>(
      new String[] { "Semua", "Baru", "Diproses", "Selesai" }
    );
    cbFilterStatus.addActionListener(e -> loadData());
    filterPanel.add(cbFilterStatus);

    JButton btnRefresh = new JButton("Refresh");
    btnRefresh.addActionListener(e -> loadData());
    filterPanel.add(btnRefresh);

    tableModel = new DefaultTableModel(
      new Object[] {
        "ID",
        "ID Kamar",
        "No. Kamar",
        "ID Pelapor",
        "Nama Pelapor",
        "Deskripsi",
        "Tanggal Lapor",
        "Status",
      },
      0
    ) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };

    table = new JTable(tableModel);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table
      .getSelectionModel()
      .addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
          isiFormDariTabel(table.getSelectedRow());
        }
      });

    tableContainer.add(filterPanel, BorderLayout.NORTH);
    tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);

    add(formPanel, BorderLayout.NORTH);
    add(tableContainer, BorderLayout.CENTER);
  }

  private void loadData() {
    tableModel.setRowCount(0);
    String filter = (String) cbFilterStatus.getSelectedItem();
    List<Keluhan> list = "Semua".equals(filter)
      ? keluhanDAO.findAll()
      : keluhanDAO.findByStatus(filter);

    for (Keluhan k : list) {
      tableModel.addRow(
        new Object[] {
          k.getIdKeluhan(),
          k.getIdKamar(),
          k.getNomorKamar() != null ? k.getNomorKamar() : "-",
          k.getIdPelapor(),
          k.getNamaPelapor() != null ? k.getNamaPelapor() : "-",
          k.getDeskripsi(),
          k.getTanggalLapor(),
          k.getStatus(),
        }
      );
    }
  }

  private void isiFormDariTabel(int row) {
    selectedIdKeluhan = (int) tableModel.getValueAt(row, 0);
    txtIdKamar.setText(String.valueOf(tableModel.getValueAt(row, 1)));
    txtIdPelapor.setText(String.valueOf(tableModel.getValueAt(row, 3)));
    txtDeskripsi.setText(String.valueOf(tableModel.getValueAt(row, 5)));
    txtTanggalLapor.setText(String.valueOf(tableModel.getValueAt(row, 6)));
    cbStatus.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 7)));
  }

  private Keluhan bacaForm(boolean includeId) {
    int idKamar = Integer.parseInt(txtIdKamar.getText().trim());
    int idPelapor = Integer.parseInt(txtIdPelapor.getText().trim());
    Date tanggal = Date.valueOf(txtTanggalLapor.getText().trim());
    String status = String.valueOf(cbStatus.getSelectedItem());
    String deskripsi = txtDeskripsi.getText().trim();

    if (includeId) {
      return new Keluhan(
        selectedIdKeluhan,
        idKamar,
        idPelapor,
        deskripsi,
        tanggal,
        status
      );
    }
    return new Keluhan(idKamar, idPelapor, deskripsi, tanggal, status);
  }

  private void simpanKeluhan() {
    try {
      Keluhan k = bacaForm(false);
      if (keluhanDAO.insert(k)) {
        JOptionPane.showMessageDialog(this, "Keluhan berhasil disimpan.");
        resetForm();
        loadData();
      } else {
        JOptionPane.showMessageDialog(
          this,
          "Gagal menyimpan keluhan ke database.",
          "Error",
          JOptionPane.ERROR_MESSAGE
        );
      }
    } catch (IllegalArgumentException ex) {
      JOptionPane.showMessageDialog(
        this,
        "Input tidak valid: " + ex.getMessage(),
        "Peringatan",
        JOptionPane.WARNING_MESSAGE
      );
    }
  }

  private void updateKeluhan() {
    if (selectedIdKeluhan <= 0) {
      JOptionPane.showMessageDialog(
        this,
        "Pilih data keluhan dari tabel terlebih dahulu."
      );
      return;
    }
    try {
      Keluhan k = bacaForm(true);
      if (keluhanDAO.update(k)) {
        JOptionPane.showMessageDialog(
          this,
          "Data keluhan berhasil diperbarui."
        );
        resetForm();
        loadData();
      } else {
        JOptionPane.showMessageDialog(
          this,
          "Gagal memperbarui data keluhan.",
          "Error",
          JOptionPane.ERROR_MESSAGE
        );
      }
    } catch (IllegalArgumentException ex) {
      JOptionPane.showMessageDialog(
        this,
        "Input tidak valid: " + ex.getMessage(),
        "Peringatan",
        JOptionPane.WARNING_MESSAGE
      );
    }
  }

  private void ubahStatusSaja() {
    if (selectedIdKeluhan <= 0) {
      JOptionPane.showMessageDialog(
        this,
        "Pilih data keluhan dari tabel terlebih dahulu."
      );
      return;
    }
    String statusBaru = String.valueOf(cbStatus.getSelectedItem());
    if (keluhanDAO.updateStatus(selectedIdKeluhan, statusBaru)) {
      JOptionPane.showMessageDialog(
        this,
        "Status keluhan diperbarui menjadi: " + statusBaru
      );
      loadData();
    } else {
      JOptionPane.showMessageDialog(
        this,
        "Gagal memperbarui status keluhan.",
        "Error",
        JOptionPane.ERROR_MESSAGE
      );
    }
  }

  private void hapusKeluhan() {
    if (selectedIdKeluhan <= 0) {
      JOptionPane.showMessageDialog(
        this,
        "Pilih data keluhan dari tabel terlebih dahulu."
      );
      return;
    }
    int confirm = JOptionPane.showConfirmDialog(
      this,
      "Yakin ingin menghapus keluhan ID " + selectedIdKeluhan + "?",
      "Konfirmasi Hapus",
      JOptionPane.YES_NO_OPTION
    );
    if (confirm == JOptionPane.YES_OPTION) {
      if (keluhanDAO.delete(selectedIdKeluhan)) {
        JOptionPane.showMessageDialog(this, "Keluhan berhasil dihapus.");
        resetForm();
        loadData();
      } else {
        JOptionPane.showMessageDialog(
          this,
          "Gagal menghapus keluhan.",
          "Error",
          JOptionPane.ERROR_MESSAGE
        );
      }
    }
  }

  private void resetForm() {
    selectedIdKeluhan = -1;
    txtIdKamar.setText("");
    txtIdPelapor.setText("");
    txtTanggalLapor.setText(LocalDate.now().toString());
    cbStatus.setSelectedIndex(0);
    txtDeskripsi.setText("");
    table.clearSelection();
  }
}
