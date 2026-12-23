package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Date;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import manajemenkos.dao.DetailTagihanDAO;
import manajemenkos.dao.SewaDAO;
import manajemenkos.dao.TagihanDAO;
import manajemenkos.dao.impl.DetailTagihanDAOImpl;
import manajemenkos.dao.impl.SewaDAOImpl;
import manajemenkos.dao.impl.TagihanDAOImpl;
import manajemenkos.model.Biaya;
import manajemenkos.model.BiayaSewa;
import manajemenkos.model.BiayaTambahan;
import manajemenkos.model.DetailTagihan;
import manajemenkos.model.Sewa;
import manajemenkos.model.Tagihan;
import manajemenkos.util.UITheme;

public class TagihanForm extends JPanel {
    private final SewaDAO sewaDAO = new SewaDAOImpl();
    private final TagihanDAO tagihanDAO = new TagihanDAOImpl();
    private final DetailTagihanDAO detailDAO = new DetailTagihanDAOImpl();

    private final NumberFormat rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));

    private final JComboBox<Sewa> cbSewaAktif = new JComboBox<>();
    private final JComboBox<Integer> cbBulan = new JComboBox<>(
        new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12}
    );
    private final JTextField txtTahun = new JTextField(String.valueOf(LocalDate.now().getYear()));
    private final JTextField txtJatuhTempo = new JTextField();

    private final JComboBox<String> cbKategoriTambahan = new JComboBox<>(
        new String[]{"Listrik", "Laundry", "Air", "Parkir", "Lainnya"}
    );
    private final JTextField txtDeskripsiTambahan = new JTextField();
    private final JTextField txtNominalTambahan = new JTextField();

    private final DefaultTableModel modelTagihan = new DefaultTableModel(
        new String[]{"ID", "Kamar", "Penghuni", "Periode", "Jatuh Tempo", "Total Tagihan", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelDetail = new DefaultTableModel(
        new String[]{"ID Detail", "Jenis Biaya", "Deskripsi", "Nominal"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tblTagihan = new JTable(modelTagihan);
    private final JTable tblDetail = new JTable(modelDetail);
    private final JLabel lblDetailInfo = new JLabel("Rincian Biaya: (pilih tagihan pada tabel di atas)");

    public TagihanForm() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        cbBulan.setSelectedItem(LocalDate.now().getMonthValue());
        updateDefaultJatuhTempo();

        initUI();
        muatData();
    }

    private void initUI() {
        JPanel topCard = new JPanel(new BorderLayout(10, 10));
        topCard.setBackground(UITheme.CARD_BG);
        topCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JPanel formGrid = new JPanel(new GridLayout(4, 4, 10, 8));
        formGrid.setOpaque(false);

        UITheme.styleComboBox(cbSewaAktif);
        UITheme.styleComboBox(cbBulan);
        UITheme.styleTextField(txtTahun);
        UITheme.styleTextField(txtJatuhTempo);
        UITheme.styleComboBox(cbKategoriTambahan);
        UITheme.styleTextField(txtDeskripsiTambahan);
        UITheme.styleTextField(txtNominalTambahan);

        cbSewaAktif.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Sewa) {
                    Sewa s = (Sewa) value;
                    setText(s.getNomorKamar() + " - " + s.getNamaPenghuni() + " (Sewa #" + s.getIdSewa() + ")");
                }
                return this;
            }
        });

        cbBulan.addActionListener(e -> updateDefaultJatuhTempo());

        formGrid.add(createLabel("Sewa Aktif:"));
        formGrid.add(cbSewaAktif);
        formGrid.add(createLabel("Kategori Tambahan:"));
        formGrid.add(cbKategoriTambahan);

        formGrid.add(createLabel("Bulan (1-12):"));
        formGrid.add(cbBulan);
        formGrid.add(createLabel("Deskripsi Tambahan:"));
        formGrid.add(txtDeskripsiTambahan);

        formGrid.add(createLabel("Tahun:"));
        formGrid.add(txtTahun);
        formGrid.add(createLabel("Nominal Tambahan (Rp):"));
        formGrid.add(txtNominalTambahan);

        formGrid.add(createLabel("Jatuh Tempo (YYYY-MM-DD):"));
        formGrid.add(txtJatuhTempo);
        formGrid.add(createLabel("Info:"));
        JLabel lblHint = new JLabel("Biaya tambahan opsional saat buat tagihan");
        lblHint.setFont(UITheme.FONT_SUBTITLE);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        formGrid.add(lblHint);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);

        JButton btnRefresh = UITheme.createSecondaryButton("Muat Ulang");
        JButton btnTambahBiaya = UITheme.createSecondaryButton("Tambah Biaya ke Tagihan Dipilih");
        JButton btnHapusTagihan = UITheme.createSecondaryButton("Hapus Tagihan");
        JButton btnBuatTagihan = UITheme.createPrimaryButton("Buat Tagihan Bulanan");

        btnRefresh.addActionListener(e -> muatData());
        btnBuatTagihan.addActionListener(e -> prosesBuatTagihan());
        btnTambahBiaya.addActionListener(e -> prosesTambahBiayaTambahan());
        btnHapusTagihan.addActionListener(e -> prosesHapusTagihan());

        buttonBar.add(btnRefresh);
        buttonBar.add(btnHapusTagihan);
        buttonBar.add(btnTambahBiaya);
        buttonBar.add(btnBuatTagihan);

        topCard.add(formGrid, BorderLayout.CENTER);
        topCard.add(buttonBar, BorderLayout.SOUTH);

        UITheme.styleTable(tblTagihan);
        tblTagihan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTagihan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblTagihan.getSelectedRow();
                if (selectedRow >= 0) {
                    int idTagihan = (int) modelTagihan.getValueAt(selectedRow, 0);
                    String kamar = String.valueOf(modelTagihan.getValueAt(selectedRow, 1));
                    String periode = String.valueOf(modelTagihan.getValueAt(selectedRow, 3));
                    lblDetailInfo.setText("Rincian Biaya — Tagihan #" + idTagihan + " (" + kamar + ", " + periode + ")");
                    muatDetailTagihan(idTagihan);
                } else {
                    lblDetailInfo.setText("Rincian Biaya: (pilih tagihan pada tabel di atas)");
                    modelDetail.setRowCount(0);
                }
            }
        });

        JScrollPane scrollTagihan = new JScrollPane(tblTagihan);
        scrollTagihan.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        JPanel detailPanel = new JPanel(new BorderLayout(6, 6));
        detailPanel.setBackground(UITheme.BG_LIGHT);

        JPanel detailHeader = new JPanel(new BorderLayout());
        detailHeader.setOpaque(false);
        lblDetailInfo.setFont(UITheme.FONT_BOLD);
        lblDetailInfo.setForeground(UITheme.TEXT_DARK);
        JButton btnHapusDetail = UITheme.createSecondaryButton("Hapus Rincian Dipilih");
        btnHapusDetail.addActionListener(e -> prosesHapusDetail());
        detailHeader.add(lblDetailInfo, BorderLayout.WEST);
        detailHeader.add(btnHapusDetail, BorderLayout.EAST);

        UITheme.styleTable(tblDetail);
        tblDetail.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollDetail = new JScrollPane(tblDetail);
        scrollDetail.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        detailPanel.add(detailHeader, BorderLayout.NORTH);
        detailPanel.add(scrollDetail, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollTagihan, detailPanel);
        splitPane.setResizeWeight(0.58);
        splitPane.setBorder(null);
        splitPane.setBackground(UITheme.BG_LIGHT);

        add(topCard, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_DARK);
        return lbl;
    }

    private void updateDefaultJatuhTempo() {
        try {
            Integer bulan = (Integer) cbBulan.getSelectedItem();
            int tahun = Integer.parseInt(txtTahun.getText().trim());
            if (bulan != null && tahun >= 2000 && tahun <= 2100) {
                LocalDate jt = LocalDate.of(tahun, bulan, 10);
                txtJatuhTempo.setText(jt.toString());
            }
        } catch (Exception ignored) {
        }
    }

    private String formatRupiah(long nominal) {
        return "Rp " + rupiahFormat.format(nominal);
    }

    private void prosesBuatTagihan() {
        Sewa sewa = (Sewa) cbSewaAktif.getSelectedItem();
        if (sewa == null) {
            JOptionPane.showMessageDialog(this, "Pilih sewa aktif terlebih dahulu.");
            return;
        }

        int bulan = (Integer) cbBulan.getSelectedItem();
        int tahun;
        try {
            tahun = Integer.parseInt(txtTahun.getText().trim());
            if (tahun < 2000 || tahun > 2100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tahun harus berupa angka valid (2000-2100).");
            return;
        }

        Date jatuhTempo;
        try {
            jatuhTempo = Date.valueOf(txtJatuhTempo.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format jatuh tempo harus YYYY-MM-DD.");
            return;
        }

        String rawNominal = txtNominalTambahan.getText().trim();
        String deskTambahan = txtDeskripsiTambahan.getText().trim();
        String kategori = String.valueOf(cbKategoriTambahan.getSelectedItem());
        BiayaTambahan biayaTambahan = null;

        if (!rawNominal.isEmpty() || !deskTambahan.isEmpty()) {
            long nominalTambahan;
            try {
                nominalTambahan = Long.parseLong(rawNominal);
                if (nominalTambahan <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nominal biaya tambahan harus berupa angka > 0.");
                return;
            }
            String deskripsiFinal = deskTambahan.isEmpty()
                ? kategori + " " + String.format("%02d", bulan) + "/" + tahun
                : kategori + " - " + deskTambahan;
            biayaTambahan = new BiayaTambahan(kategori, deskripsiFinal, nominalTambahan, 1);
        }

        final BiayaTambahan ekstraFinal = biayaTambahan;
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                long hargaBulanan = tagihanDAO.findHargaBulananBySewa(sewa.getIdSewa());

                Tagihan tagihan = new Tagihan(0, sewa.getIdSewa(), bulan, tahun, jatuhTempo, 0L, "BELUM_LUNAS");
                Biaya biayaSewa = new BiayaSewa(
                    "Sewa Kamar " + sewa.getNomorKamar() + " (" + String.format("%02d", bulan) + "/" + tahun + ")",
                    hargaBulanan
                );
                tagihan.tambahBiaya(biayaSewa);

                if (ekstraFinal != null) {
                    tagihan.tambahBiaya(ekstraFinal);
                }

                List<DetailTagihan> details = new ArrayList<>();
                for (Biaya b : tagihan.getDaftarBiaya()) {
                    details.add(DetailTagihan.fromBiaya(0, b));
                }

                return tagihanDAO.createWithDetails(tagihan, details);
            }

            @Override
            protected void done() {
                try {
                    int idBaru = get();
                    txtDeskripsiTambahan.setText("");
                    txtNominalTambahan.setText("");
                    muatData();
                    JOptionPane.showMessageDialog(
                        TagihanForm.this,
                        "Tagihan bulanan #" + idBaru + " berhasil dibuat."
                    );
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(TagihanForm.this, "Gagal membuat tagihan: " + msg);
                }
            }
        }.execute();
    }

    private void prosesTambahBiayaTambahan() {
        int selectedRow = tblTagihan.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan pada tabel terlebih dahulu.");
            return;
        }
        int idTagihan = (int) modelTagihan.getValueAt(selectedRow, 0);
        String status = String.valueOf(modelTagihan.getValueAt(selectedRow, 6));
        if ("LUNAS".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Tagihan yang sudah LUNAS tidak dapat ditambah biaya.");
            return;
        }

        String kategori = String.valueOf(cbKategoriTambahan.getSelectedItem());
        String deskripsi = txtDeskripsiTambahan.getText().trim();
        String rawNominal = txtNominalTambahan.getText().trim();

        long nominal;
        try {
            nominal = Long.parseLong(rawNominal);
            if (nominal <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Isi nominal biaya tambahan dengan angka > 0.");
            return;
        }

        String deskripsiFinal = deskripsi.isEmpty() ? kategori : kategori + " - " + deskripsi;
        Biaya biayaTambahan = new BiayaTambahan(kategori, deskripsiFinal, nominal, 1);
        DetailTagihan detail = DetailTagihan.fromBiaya(idTagihan, biayaTambahan);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                detailDAO.insert(detail);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    txtDeskripsiTambahan.setText("");
                    txtNominalTambahan.setText("");
                    muatData();
                    muatDetailTagihan(idTagihan);
                    JOptionPane.showMessageDialog(
                        TagihanForm.this,
                        "Biaya tambahan berhasil ditambahkan ke tagihan #" + idTagihan + "."
                    );
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(TagihanForm.this, "Gagal menambah biaya: " + msg);
                }
            }
        }.execute();
    }

    private void prosesHapusDetail() {
        int rowTagihan = tblTagihan.getSelectedRow();
        int rowDetail = tblDetail.getSelectedRow();
        if (rowTagihan < 0 || rowDetail < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris tagihan dan rincian biaya yang ingin dihapus.");
            return;
        }

        int idTagihan = (int) modelTagihan.getValueAt(rowTagihan, 0);
        int idDetail = (int) modelDetail.getValueAt(rowDetail, 0);
        String jenis = String.valueOf(modelDetail.getValueAt(rowDetail, 1));
        if ("SEWA".equalsIgnoreCase(jenis)) {
            JOptionPane.showMessageDialog(this, "Komponen biaya pokok SEWA tidak boleh dihapus.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus rincian biaya #" + idDetail + " dari tagihan #" + idTagihan + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                detailDAO.delete(idDetail, idTagihan);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    muatData();
                    muatDetailTagihan(idTagihan);
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(TagihanForm.this, "Gagal menghapus rincian: " + msg);
                }
            }
        }.execute();
    }

    private void prosesHapusTagihan() {
        int row = tblTagihan.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan yang ingin dihapus.");
            return;
        }
        int idTagihan = (int) modelTagihan.getValueAt(row, 0);
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Hapus tagihan #" + idTagihan + " beserta seluruh rincian biayanya?",
            "Konfirmasi Hapus Tagihan",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                tagihanDAO.delete(idTagihan);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    modelDetail.setRowCount(0);
                    muatData();
                    JOptionPane.showMessageDialog(TagihanForm.this, "Tagihan #" + idTagihan + " berhasil dihapus.");
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(TagihanForm.this, "Gagal menghapus tagihan: " + msg);
                }
            }
        }.execute();
    }

    private void muatData() {
        new SwingWorker<Void, Void>() {
            List<Sewa> sewaAktif;
            List<Tagihan> daftarTagihan;

            @Override
            protected Void doInBackground() throws Exception {
                sewaAktif = sewaDAO.findAllAktif();
                daftarTagihan = tagihanDAO.findAll();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cbSewaAktif.removeAllItems();
                    for (Sewa s : sewaAktif) {
                        cbSewaAktif.addItem(s);
                    }
                    modelTagihan.setRowCount(0);
                    for (Tagihan t : daftarTagihan) {
                        modelTagihan.addRow(new Object[]{
                            t.getIdTagihan(),
                            t.getNomorKamar(),
                            t.getNamaPenghuni(),
                            String.format("%02d/%d", t.getBulan(), t.getTahun()),
                            t.getTanggalJatuhTempo(),
                            formatRupiah(t.getTotalTagihan()),
                            t.getStatus()
                        });
                    }
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(TagihanForm.this, "Gagal memuat data tagihan: " + msg);
                }
            }
        }.execute();
    }

    private void muatDetailTagihan(int idTagihan) {
        new SwingWorker<List<DetailTagihan>, Void>() {
            @Override
            protected List<DetailTagihan> doInBackground() throws Exception {
                return detailDAO.findByTagihan(idTagihan);
            }

            @Override
            protected void done() {
                try {
                    List<DetailTagihan> list = get();
                    modelDetail.setRowCount(0);
                    for (DetailTagihan d : list) {
                        modelDetail.addRow(new Object[]{
                            d.getIdDetail(),
                            d.getJenisBiaya(),
                            d.getDeskripsi(),
                            formatRupiah(d.getNominal())
                        });
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }
}
