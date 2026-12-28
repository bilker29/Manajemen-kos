package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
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
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import manajemenkos.dao.KamarDAO;
import manajemenkos.dao.PenghuniDAO;
import manajemenkos.dao.SewaDAO;
import manajemenkos.dao.impl.KamarDAOImpl;
import manajemenkos.dao.impl.PenghuniDAOImpl;
import manajemenkos.dao.impl.SewaDAOImpl;
import manajemenkos.model.Kamar;
import manajemenkos.model.Penghuni;
import manajemenkos.model.Sewa;
import manajemenkos.util.UITheme;

public class SewaForm extends JPanel {
    private final KamarDAO kamarDAO = new KamarDAOImpl();
    private final PenghuniDAO penghuniDAO = new PenghuniDAOImpl();
    private final SewaDAO sewaDAO = new SewaDAOImpl();

    private final JComboBox<Kamar> cbKamarKosong = new JComboBox<>();
    private final JComboBox<Penghuni> cbPenghuni = new JComboBox<>();
    private final JTextField txtTanggalMulai = new JTextField(LocalDate.now().toString());
    private final DefaultTableModel modelSewa = new DefaultTableModel(
        new String[]{"ID Sewa", "Nomor Kamar", "Penghuni", "Tanggal Mulai", "Status"}, 0
    );
    private final JTable table = new JTable(modelSewa);
    private List<Sewa> daftarSewaAktif;

    public SewaForm() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        initUI();
        muatData();
    }

    private void initUI() {
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        UITheme.styleComboBox(cbKamarKosong);
        UITheme.styleComboBox(cbPenghuni);
        UITheme.styleTextField(txtTanggalMulai);

        JButton btnCheckIn = UITheme.createPrimaryButton("Proses Sewa (Check-In)");
        JButton btnCheckOut = UITheme.createSecondaryButton("Check-Out");
        JButton btnRefresh = UITheme.createSecondaryButton("Muat Ulang");

        JLabel lblKamar = new JLabel("Kamar Kosong:");
        lblKamar.setFont(UITheme.FONT_BOLD);
        JLabel lblPenghuni = new JLabel("Penghuni:");
        lblPenghuni.setFont(UITheme.FONT_BOLD);
        JLabel lblTgl = new JLabel("Tanggal Mulai (YYYY-MM-DD):");
        lblTgl.setFont(UITheme.FONT_BOLD);

        form.add(lblKamar); form.add(cbKamarKosong);
        form.add(lblPenghuni); form.add(cbPenghuni);
        form.add(lblTgl); form.add(txtTanggalMulai);
        form.add(btnRefresh); form.add(btnCheckIn);

        btnRefresh.addActionListener(e -> muatData());
        btnCheckIn.addActionListener(e -> prosesCheckIn());
        btnCheckOut.addActionListener(e -> prosesCheckOut());

        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        JPanel bottomPanel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        bottomPanel.setBackground(UITheme.BG_LIGHT);
        bottomPanel.add(btnCheckOut);

        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void prosesCheckOut() {
        int row = table.getSelectedRow();
        if (row < 0 || daftarSewaAktif == null || row >= daftarSewaAktif.size()) {
            JOptionPane.showMessageDialog(this, "Pilih baris sewa aktif pada tabel terlebih dahulu.");
            return;
        }
        Sewa sewa = daftarSewaAktif.get(row);
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Proses check-out untuk kamar " + sewa.getNomorKamar() + " (" + sewa.getNamaPenghuni() + ")?",
            "Konfirmasi Check-Out",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                sewaDAO.checkOut(sewa.getIdSewa(), sewa.getIdKamar());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    muatData();
                    JOptionPane.showMessageDialog(SewaForm.this, "Check-out berhasil. Status kamar kini KOSONG.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SewaForm.this, "Gagal memproses check-out: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void prosesCheckIn() {
        Kamar kamar = (Kamar) cbKamarKosong.getSelectedItem();
        Penghuni penghuni = (Penghuni) cbPenghuni.getSelectedItem();
        if (kamar == null || penghuni == null) {
            JOptionPane.showMessageDialog(this, "Pilih kamar kosong dan penghuni terlebih dahulu.");
            return;
        }
        Date tglMulai;
        try {
            tglMulai = Date.valueOf(txtTanggalMulai.getText().trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.");
            return;
        }

        Sewa sewa = new Sewa(0, kamar.getIdKamar(), penghuni.getIdPenghuni(), tglMulai, null, "AKTIF");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                sewaDAO.checkIn(sewa);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    muatData();
                    JOptionPane.showMessageDialog(SewaForm.this, "Sewa kamar berhasil dicatat. Status kamar kini TERISI.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SewaForm.this, "Gagal memproses sewa: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void muatData() {
        new SwingWorker<Void, Void>() {
            List<Kamar> kamarKosong;
            List<Penghuni> penghuniAktif;
            List<Sewa> sewaAktif;

            @Override
            protected Void doInBackground() throws Exception {
                kamarKosong = kamarDAO.findByStatus("KOSONG");
                penghuniAktif = penghuniDAO.findAktif();
                sewaAktif = sewaDAO.findAllAktif();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cbKamarKosong.removeAllItems();
                    for (Kamar k : kamarKosong) {
                        cbKamarKosong.addItem(k);
                    }
                    cbPenghuni.removeAllItems();
                    for (Penghuni p : penghuniAktif) {
                        cbPenghuni.addItem(p);
                    }
                    daftarSewaAktif = sewaAktif;
                    modelSewa.setRowCount(0);
                    for (Sewa s : sewaAktif) {
                        modelSewa.addRow(new Object[]{
                            s.getIdSewa(), s.getNomorKamar(), s.getNamaPenghuni(), s.getTanggalMulai(), s.getStatus()
                        });
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }
}
