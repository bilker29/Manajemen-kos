package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.Date;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import manajemenkos.dao.PembayaranDAO;
import manajemenkos.dao.TagihanDAO;
import manajemenkos.dao.impl.PembayaranDAOImpl;
import manajemenkos.dao.impl.TagihanDAOImpl;
import manajemenkos.model.Pembayaran;
import manajemenkos.model.Tagihan;
import manajemenkos.util.UITheme;

public class PembayaranForm extends JPanel {
    private static final DateTimeFormatter STRICT_DATE_FMT =
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final TagihanDAO tagihanDAO = new TagihanDAOImpl();
    private final PembayaranDAO pembayaranDAO = new PembayaranDAOImpl();
    private final NumberFormat rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));

    private final JComboBox<Tagihan> cbTagihan = new JComboBox<>();
    private final JTextField txtTanggalBayar = new JTextField(LocalDate.now().toString());
    private final JTextField txtJumlahBayar = new JTextField();
    private final JTextField txtKeterangan = new JTextField();

    private final JButton btnRefresh = UITheme.createSecondaryButton("Muat Ulang");
    private final JButton btnSimpan = UITheme.createPrimaryButton("Simpan Pembayaran");

    private final JLabel lblTotalTagihan = createValueLabel("-");
    private final JLabel lblSudahDibayar = createValueLabel("-");
    private final JLabel lblSisaPokok = createValueLabel("-");
    private final JLabel lblJatuhTempo = createValueLabel("-");
    private final JLabel lblDendaTerbayar = createValueLabel("-");
    private final JLabel lblEstimasiDenda = createValueLabel("-");

    private final DefaultTableModel modelRiwayat = new DefaultTableModel(
        new String[]{"ID", "Tagihan", "Penghuni / Kamar", "Tanggal Bayar", "Jumlah Bayar", "Denda", "Keterangan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRiwayat = new JTable(modelRiwayat);

    // Nilai ringkasan terakhir untuk preview estimasi denda di UI
    private long currentDendaTerbayar = 0L;
    private boolean sedangMemuatCombo = false;

    public PembayaranForm() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        initUI();
        muatData();
    }

    private void initUI() {
        JPanel topWrapper = new JPanel(new BorderLayout(12, 10));
        topWrapper.setOpaque(false);

        // Card Input Pembayaran
        JPanel inputCard = new JPanel(new BorderLayout(10, 10));
        inputCard.setBackground(UITheme.CARD_BG);
        inputCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JPanel formGrid = new JPanel(new GridLayout(4, 2, 10, 8));
        formGrid.setOpaque(false);

        UITheme.styleComboBox(cbTagihan);
        UITheme.styleTextField(txtTanggalBayar);
        UITheme.styleTextField(txtJumlahBayar);
        UITheme.styleTextField(txtKeterangan);

        cbTagihan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Tagihan) {
                    Tagihan t = (Tagihan) value;
                    setText("ID #" + t.getIdTagihan()
                        + " - " + t.getNomorKamar()
                        + " - " + t.getNamaPenghuni()
                        + " (" + String.format("%02d", t.getBulan()) + "/" + t.getTahun() + ")"
                        + " [" + t.getStatus() + "]");
                }
                return this;
            }
        });

        cbTagihan.addActionListener(e -> {
            if (!sedangMemuatCombo) {
                muatRingkasanTagihan();
            }
        });

        txtTanggalBayar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { perbaruiEstimasiDenda(); }
            @Override
            public void removeUpdate(DocumentEvent e) { perbaruiEstimasiDenda(); }
            @Override
            public void changedUpdate(DocumentEvent e) { perbaruiEstimasiDenda(); }
        });

        formGrid.add(createLabel("Tagihan Belum Lunas:"));
        formGrid.add(cbTagihan);
        formGrid.add(createLabel("Tanggal Bayar (YYYY-MM-DD):"));
        formGrid.add(txtTanggalBayar);
        formGrid.add(createLabel("Jumlah Bayar (Rp):"));
        formGrid.add(txtJumlahBayar);
        formGrid.add(createLabel("Keterangan (opsional):"));
        formGrid.add(txtKeterangan);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);
        btnRefresh.addActionListener(e -> muatData());
        btnSimpan.addActionListener(e -> prosesSimpanPembayaran());
        buttonBar.add(btnRefresh);
        buttonBar.add(btnSimpan);

        inputCard.add(formGrid, BorderLayout.CENTER);
        inputCard.add(buttonBar, BorderLayout.SOUTH);

        // Card Ringkasan Tagihan
        JPanel summaryCard = new JPanel(new GridLayout(3, 4, 12, 6));
        summaryCard.setBackground(UITheme.CARD_BG);
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        summaryCard.add(createLabel("Total Tagihan:"));
        summaryCard.add(lblTotalTagihan);
        summaryCard.add(createLabel("Jatuh Tempo:"));
        summaryCard.add(lblJatuhTempo);

        summaryCard.add(createLabel("Sudah Dibayar:"));
        summaryCard.add(lblSudahDibayar);
        summaryCard.add(createLabel("Denda Terbayar:"));
        summaryCard.add(lblDendaTerbayar);

        summaryCard.add(createLabel("Sisa Pokok:"));
        summaryCard.add(lblSisaPokok);
        summaryCard.add(createLabel("Estimasi Denda Baru:"));
        summaryCard.add(lblEstimasiDenda);

        topWrapper.add(inputCard, BorderLayout.CENTER);
        topWrapper.add(summaryCard, BorderLayout.SOUTH);

        // Tabel Riwayat Pembayaran
        UITheme.styleTable(tblRiwayat);
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        aturLebarKolomRiwayat();

        JScrollPane scroll = new JScrollPane(tblRiwayat);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        JPanel riwayatPanel = new JPanel(new BorderLayout(6, 6));
        riwayatPanel.setOpaque(false);
        JLabel lblRiwayat = createLabel("Riwayat Pembayaran");
        riwayatPanel.add(lblRiwayat, BorderLayout.NORTH);
        riwayatPanel.add(scroll, BorderLayout.CENTER);

        add(topWrapper, BorderLayout.NORTH);
        add(riwayatPanel, BorderLayout.CENTER);
    }

    private void aturLebarKolomRiwayat() {
        TableColumnModel cm = tblRiwayat.getColumnModel();
        cm.getColumn(0).setPreferredWidth(50);
        cm.getColumn(1).setPreferredWidth(115);
        cm.getColumn(2).setPreferredWidth(190);
        cm.getColumn(3).setPreferredWidth(105);
        cm.getColumn(4).setPreferredWidth(120);
        cm.getColumn(5).setPreferredWidth(110);
        cm.getColumn(6).setPreferredWidth(210);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_DARK);
        return lbl;
    }

    private static JLabel createValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_REGULAR);
        lbl.setForeground(UITheme.TEXT_DARK);
        return lbl;
    }

    private String formatAngka(long nominal) {
        return rupiahFormat.format(nominal);
    }

    private String formatRupiah(long nominal) {
        return "Rp " + formatAngka(nominal);
    }

    private LocalDate parseTanggalKetat(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(teks.trim(), STRICT_DATE_FMT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void setAksiAktif(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);
    }

    private void resetRingkasan() {
        currentDendaTerbayar = 0L;
        lblTotalTagihan.setText("-");
        lblSudahDibayar.setText("-");
        lblSisaPokok.setText("-");
        lblJatuhTempo.setText("-");
        lblDendaTerbayar.setText("-");
        lblEstimasiDenda.setText("-");
    }

    private void perbaruiEstimasiDenda() {
        Tagihan t = (Tagihan) cbTagihan.getSelectedItem();
        if (t == null) {
            lblEstimasiDenda.setText("-");
            return;
        }
        LocalDate tglBayar = parseTanggalKetat(txtTanggalBayar.getText());
        if (tglBayar == null) {
            lblEstimasiDenda.setText("Format tanggal invalid");
            return;
        }
        long dendaTerhitung = t.hitungDenda(tglBayar);
        long dendaBaru = Math.max(0L, dendaTerhitung - currentDendaTerbayar);
        long hariTerlambat = t.hitungHariTerlambat(tglBayar);
        if (hariTerlambat > 0) {
            lblEstimasiDenda.setText(formatRupiah(dendaBaru) + " (" + hariTerlambat + " hari terlambat)");
        } else {
            lblEstimasiDenda.setText(formatRupiah(0L) + " (tepat waktu)");
        }
    }

    private void muatRingkasanTagihan() {
        Tagihan t = (Tagihan) cbTagihan.getSelectedItem();
        if (t == null) {
            resetRingkasan();
            return;
        }

        new SwingWorker<long[], Void>() {
            @Override
            protected long[] doInBackground() throws Exception {
                long sudahDibayar = pembayaranDAO.getTotalDibayarByTagihan(t.getIdTagihan());
                long dendaDibayar = pembayaranDAO.getTotalDendaDibayarByTagihan(t.getIdTagihan());
                return new long[]{sudahDibayar, dendaDibayar};
            }

            @Override
            protected void done() {
                try {
                    long[] hasil = get();
                    long sudahDibayar = hasil[0];
                    long dendaDibayar = hasil[1];
                    long sisaPokok = Math.max(0L, t.getTotalTagihan() - sudahDibayar);
                    currentDendaTerbayar = dendaDibayar;

                    lblTotalTagihan.setText(formatRupiah(t.getTotalTagihan()));
                    lblSudahDibayar.setText(formatRupiah(sudahDibayar));
                    lblSisaPokok.setText(formatRupiah(sisaPokok));
                    lblJatuhTempo.setText(t.getTanggalJatuhTempo() != null ? t.getTanggalJatuhTempo().toString() : "-");
                    lblDendaTerbayar.setText(formatRupiah(dendaDibayar));
                    perbaruiEstimasiDenda();
                } catch (Exception ex) {
                    resetRingkasan();
                }
            }
        }.execute();
    }

    private void muatData() {
        setAksiAktif(false);
        new SwingWorker<Void, Void>() {
            List<Tagihan> tagihanBelumLunas;
            List<Pembayaran> riwayatPembayaran;

            @Override
            protected Void doInBackground() throws Exception {
                tagihanBelumLunas = tagihanDAO.findBelumLunas();
                riwayatPembayaran = pembayaranDAO.findAll();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    sedangMemuatCombo = true;
                    try {
                        cbTagihan.removeAllItems();
                        for (Tagihan t : tagihanBelumLunas) {
                            cbTagihan.addItem(t);
                        }
                    } finally {
                        sedangMemuatCombo = false;
                    }

                    modelRiwayat.setRowCount(0);
                    for (Pembayaran pb : riwayatPembayaran) {
                        String infoTagihan = "#" + pb.getIdTagihan()
                            + " (" + String.format("%02d", pb.getBulanTagihan()) + "/" + pb.getTahunTagihan() + ")";
                        String infoPenghuni = pb.getNamaPenghuni() + " / " + pb.getNomorKamar();
                        modelRiwayat.addRow(new Object[]{
                            pb.getIdPembayaran(),
                            infoTagihan,
                            infoPenghuni,
                            pb.getTanggalBayar(),
                            formatRupiah(pb.getJumlahBayar()),
                            formatRupiah(pb.getDenda()),
                            pb.getKeterangan() != null ? pb.getKeterangan() : "-"
                        });
                    }

                    if (cbTagihan.getItemCount() > 0) {
                        cbTagihan.setSelectedIndex(0);
                        muatRingkasanTagihan();
                    } else {
                        resetRingkasan();
                    }
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(
                        PembayaranForm.this,
                        "Gagal memuat data pembayaran: " + msg,
                        "Error Database",
                        JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    setAksiAktif(true);
                }
            }
        }.execute();
    }

    private void prosesSimpanPembayaran() {
        Tagihan pilihan = (Tagihan) cbTagihan.getSelectedItem();
        if (pilihan == null) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan dan tanggal bayar yang valid.");
            return;
        }

        LocalDate tanggalBayarLocal = parseTanggalKetat(txtTanggalBayar.getText());
        if (tanggalBayarLocal == null) {
            JOptionPane.showMessageDialog(this, "Pilih tagihan dan tanggal bayar yang valid (format YYYY-MM-DD).");
            return;
        }

        String rawJumlah = txtJumlahBayar.getText().trim();
        long inputJumlahBayar;
        try {
            inputJumlahBayar = Long.parseLong(rawJumlah);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal pembayaran harus berupa angka bulat positif.");
            return;
        }

        if (inputJumlahBayar <= 0) {
            JOptionPane.showMessageDialog(this, "Nominal pembayaran harus lebih dari Rp 0");
            return;
        }

        String keterangan = txtKeterangan.getText().trim();
        Date sqlTanggalBayar = Date.valueOf(tanggalBayarLocal);

        setAksiAktif(false);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                // Ambil ulang status tagihan, total dibayar, dan total denda langsung dari DB
                Tagihan tagihan = tagihanDAO.findById(pilihan.getIdTagihan());
                if (tagihan == null) {
                    throw new IllegalStateException("Tagihan #" + pilihan.getIdTagihan() + " tidak ditemukan.");
                }
                if ("LUNAS".equals(tagihan.getStatus())) {
                    throw new IllegalStateException("Tagihan ini sudah lunas");
                }

                long totalSudahDibayar = pembayaranDAO.getTotalDibayarByTagihan(tagihan.getIdTagihan());
                long sisaPokok = tagihan.getTotalTagihan() - totalSudahDibayar;
                if (sisaPokok <= 0) {
                    throw new IllegalStateException("Tagihan ini sudah lunas");
                }

                if (inputJumlahBayar > sisaPokok) {
                    throw new IllegalStateException(
                        "Nominal melebihi sisa tagihan (maks: Rp " + formatAngka(sisaPokok) + ")"
                    );
                }

                // Hitung denda lewat kontrak Dendaable + anti-dobel denda saat cicilan
                long dendaTerhitung = tagihan.hitungDenda(tanggalBayarLocal);
                long dendaSudahDibayar = pembayaranDAO.getTotalDendaDibayarByTagihan(tagihan.getIdTagihan());
                long dendaTransaksi = Math.max(0L, dendaTerhitung - dendaSudahDibayar);

                long totalSetelahBayar = totalSudahDibayar + inputJumlahBayar;
                String statusBaru = (totalSetelahBayar == tagihan.getTotalTagihan()) ? "LUNAS" : "CICIL";

                Pembayaran pembayaran = new Pembayaran(
                    tagihan.getIdTagihan(),
                    sqlTanggalBayar,
                    inputJumlahBayar,
                    dendaTransaksi,
                    keterangan.isEmpty() ? null : keterangan
                );

                pembayaranDAO.simpanPembayaranDanUpdateStatus(pembayaran, statusBaru);

                return "Pembayaran #" + pembayaran.getIdPembayaran()
                    + " berhasil disimpan.\n"
                    + "Pokok dibayar: " + formatRupiah(inputJumlahBayar) + "\n"
                    + "Denda transaksi: " + formatRupiah(dendaTransaksi) + "\n"
                    + "Status tagihan: " + statusBaru;
            }

            @Override
            protected void done() {
                try {
                    String pesanSukses = get();
                    txtJumlahBayar.setText("");
                    txtKeterangan.setText("");
                    txtTanggalBayar.setText(LocalDate.now().toString());
                    muatData();
                    JOptionPane.showMessageDialog(
                        PembayaranForm.this,
                        pesanSukses,
                        "Pembayaran Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (Exception ex) {
                    String msg = ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(
                        PembayaranForm.this,
                        msg,
                        "Pembayaran Ditolak / Gagal",
                        JOptionPane.WARNING_MESSAGE
                    );
                } finally {
                    setAksiAktif(true);
                }
            }
        }.execute();
    }
}
