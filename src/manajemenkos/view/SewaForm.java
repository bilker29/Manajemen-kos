package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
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

    public SewaForm() {
        setLayout(new BorderLayout(8, 8));
        initUI();
        muatData();
    }

    private void initUI() {
        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        JButton btnCheckIn = new JButton("Proses Sewa (Check-In)");
        JButton btnRefresh = new JButton("Muat Ulang");

        form.add(new JLabel("Kamar Kosong:")); form.add(cbKamarKosong);
        form.add(new JLabel("Penghuni:")); form.add(cbPenghuni);
        form.add(new JLabel("Tanggal Mulai (YYYY-MM-DD):")); form.add(txtTanggalMulai);
        form.add(btnRefresh); form.add(btnCheckIn);

        btnRefresh.addActionListener(e -> muatData());
        btnCheckIn.addActionListener(e -> prosesCheckIn());

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modelSewa)), BorderLayout.CENTER);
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
