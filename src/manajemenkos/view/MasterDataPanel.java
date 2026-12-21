package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import manajemenkos.dao.KamarDAO;
import manajemenkos.dao.PenghuniDAO;
import manajemenkos.dao.TipeKamarDAO;
import manajemenkos.dao.impl.KamarDAOImpl;
import manajemenkos.dao.impl.PenghuniDAOImpl;
import manajemenkos.dao.impl.TipeKamarDAOImpl;
import manajemenkos.model.Kamar;
import manajemenkos.model.Penghuni;
import manajemenkos.model.TipeKamar;

public class MasterDataPanel extends JPanel {
    private final TipeKamarDAO tipeDAO = new TipeKamarDAOImpl();
    private final KamarDAO kamarDAO = new KamarDAOImpl();
    private final PenghuniDAO penghuniDAO = new PenghuniDAOImpl();

    private final DefaultTableModel modelTipe = new DefaultTableModel(new String[]{"ID", "Nama Tipe", "Harga Bulanan", "Fasilitas"}, 0);
    private final DefaultTableModel modelKamar = new DefaultTableModel(new String[]{"ID", "Nomor", "Tipe", "Lantai", "Status"}, 0);
    private final DefaultTableModel modelPenghuni = new DefaultTableModel(new String[]{"ID", "NIK", "Nama Lengkap", "No HP", "Alamat"}, 0);

    private final JComboBox<TipeKamar> cbTipeKamar = new JComboBox<>();

    public MasterDataPanel() {
        setLayout(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tipe Kamar", createTipeKamarPanel());
        tabs.addTab("Kamar", createKamarPanel());
        tabs.addTab("Penghuni", createPenghuniPanel());
        add(tabs, BorderLayout.CENTER);
        muatSemuaData();
    }

    private JPanel createTipeKamarPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        JTextField txtNama = new JTextField();
        JTextField txtHarga = new JTextField();
        JTextField txtFasilitas = new JTextField();
        JButton btnSimpan = new JButton("Tambah Tipe");

        form.add(new JLabel("Nama Tipe:")); form.add(txtNama);
        form.add(new JLabel("Harga Bulanan:")); form.add(txtHarga);
        form.add(new JLabel("Fasilitas:")); form.add(txtFasilitas);
        form.add(new JLabel()); form.add(btnSimpan);

        btnSimpan.addActionListener(e -> {
            String nama = txtNama.getText().trim();
            String hargaText = txtHarga.getText().trim();
            if (nama.isEmpty() || hargaText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama tipe dan harga wajib diisi.");
                return;
            }
            long harga;
            try {
                harga = Long.parseLong(hargaText);
                if (harga <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Harga harus berupa angka positif.");
                return;
            }
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    tipeDAO.insert(new TipeKamar(0, nama, harga, txtFasilitas.getText().trim()));
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        txtNama.setText(""); txtHarga.setText(""); txtFasilitas.setText("");
                        muatSemuaData();
                        JOptionPane.showMessageDialog(MasterDataPanel.this, "Tipe kamar berhasil ditambahkan.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(MasterDataPanel.this, "Gagal: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelTipe)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKamarPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        JTextField txtNomor = new JTextField();
        JTextField txtLantai = new JTextField("1");
        JButton btnSimpan = new JButton("Tambah Kamar");

        form.add(new JLabel("Nomor Kamar:")); form.add(txtNomor);
        form.add(new JLabel("Tipe Kamar:")); form.add(cbTipeKamar);
        form.add(new JLabel("Lantai:")); form.add(txtLantai);
        form.add(new JLabel()); form.add(btnSimpan);

        btnSimpan.addActionListener(e -> {
            String nomor = txtNomor.getText().trim();
            TipeKamar tipe = (TipeKamar) cbTipeKamar.getSelectedItem();
            if (nomor.isEmpty() || tipe == null) {
                JOptionPane.showMessageDialog(this, "Nomor kamar dan tipe wajib diisi.");
                return;
            }
            int lantai;
            try {
                lantai = Integer.parseInt(txtLantai.getText().trim());
                if (lantai <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Lantai harus berupa angka positif.");
                return;
            }
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    kamarDAO.insert(new Kamar(0, nomor, tipe.getIdTipe(), lantai, "KOSONG"));
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        txtNomor.setText("");
                        muatSemuaData();
                        JOptionPane.showMessageDialog(MasterDataPanel.this, "Kamar berhasil ditambahkan.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(MasterDataPanel.this, "Gagal: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelKamar)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPenghuniPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        JTextField txtNik = new JTextField();
        JTextField txtNama = new JTextField();
        JTextField txtHp = new JTextField();
        JTextField txtAlamat = new JTextField();
        JButton btnSimpan = new JButton("Tambah Penghuni");

        form.add(new JLabel("NIK:")); form.add(txtNik);
        form.add(new JLabel("Nama Lengkap:")); form.add(txtNama);
        form.add(new JLabel("No HP:")); form.add(txtHp);
        form.add(new JLabel("Alamat Asal:")); form.add(txtAlamat);
        form.add(new JLabel()); form.add(btnSimpan);

        btnSimpan.addActionListener(e -> {
            String nik = txtNik.getText().trim();
            String nama = txtNama.getText().trim();
            String hp = txtHp.getText().trim();
            if (nik.isEmpty() || nama.isEmpty() || hp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "NIK, nama, dan no HP wajib diisi.");
                return;
            }
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    penghuniDAO.insert(new Penghuni(0, nik, nama, hp, txtAlamat.getText().trim(), true));
                    return null;
                }
                @Override
                protected void done() {
                    try {
                        get();
                        txtNik.setText(""); txtNama.setText(""); txtHp.setText(""); txtAlamat.setText("");
                        muatSemuaData();
                        JOptionPane.showMessageDialog(MasterDataPanel.this, "Penghuni berhasil ditambahkan.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(MasterDataPanel.this, "Gagal: " + ex.getMessage());
                    }
                }
            }.execute();
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelPenghuni)), BorderLayout.CENTER);
        return panel;
    }

    private void muatSemuaData() {
        new SwingWorker<Void, Void>() {
            List<TipeKamar> listTipe;
            List<Kamar> listKamar;
            List<Penghuni> listPenghuni;

            @Override
            protected Void doInBackground() throws Exception {
                listTipe = tipeDAO.findAll();
                listKamar = kamarDAO.findAll();
                listPenghuni = penghuniDAO.findAktif();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    modelTipe.setRowCount(0);
                    cbTipeKamar.removeAllItems();
                    for (TipeKamar t : listTipe) {
                        modelTipe.addRow(new Object[]{t.getIdTipe(), t.getNamaTipe(), t.getHargaBulanan(), t.getFasilitas()});
                        cbTipeKamar.addItem(t);
                    }

                    modelKamar.setRowCount(0);
                    for (Kamar k : listKamar) {
                        modelKamar.addRow(new Object[]{k.getIdKamar(), k.getNomorKamar(), k.getNamaTipe(), k.getLantai(), k.getStatus()});
                    }

                    modelPenghuni.setRowCount(0);
                    for (Penghuni p : listPenghuni) {
                        modelPenghuni.addRow(new Object[]{p.getIdPenghuni(), p.getNik(), p.getNamaLengkap(), p.getNoHp(), p.getAlamatAsal()});
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }
}
