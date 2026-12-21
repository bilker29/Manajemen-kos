package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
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
import manajemenkos.util.UITheme;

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
        setBackground(UITheme.BG_LIGHT);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.setBackground(UITheme.BG_LIGHT);
        tabs.addTab("Tipe Kamar", createTipeKamarPanel());
        tabs.addTab("Kamar", createKamarPanel());
        tabs.addTab("Penghuni", createPenghuniPanel());
        add(tabs, BorderLayout.CENTER);
        muatSemuaData();
    }

    private JPanel createCardForm(int rows) {
        JPanel form = new JPanel(new GridLayout(rows, 2, 10, 10));
        form.setBackground(UITheme.CARD_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        return form;
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_DARK);
        return lbl;
    }

    private JPanel createTipeKamarPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = createCardForm(4);
        JTextField txtNama = new JTextField();
        JTextField txtHarga = new JTextField();
        JTextField txtFasilitas = new JTextField();
        UITheme.styleTextField(txtNama);
        UITheme.styleTextField(txtHarga);
        UITheme.styleTextField(txtFasilitas);
        JButton btnSimpan = UITheme.createPrimaryButton("Tambah Tipe");

        form.add(createLabel("Nama Tipe:")); form.add(txtNama);
        form.add(createLabel("Harga Bulanan:")); form.add(txtHarga);
        form.add(createLabel("Fasilitas:")); form.add(txtFasilitas);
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

        JTable table = new JTable(modelTipe);
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKamarPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = createCardForm(4);
        JTextField txtNomor = new JTextField();
        JTextField txtLantai = new JTextField("1");
        UITheme.styleTextField(txtNomor);
        UITheme.styleTextField(txtLantai);
        UITheme.styleComboBox(cbTipeKamar);
        JButton btnSimpan = UITheme.createPrimaryButton("Tambah Kamar");

        form.add(createLabel("Nomor Kamar:")); form.add(txtNomor);
        form.add(createLabel("Tipe Kamar:")); form.add(cbTipeKamar);
        form.add(createLabel("Lantai:")); form.add(txtLantai);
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

        JTable table = new JTable(modelKamar);
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPenghuniPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = createCardForm(5);
        JTextField txtNik = new JTextField();
        JTextField txtNama = new JTextField();
        JTextField txtHp = new JTextField();
        JTextField txtAlamat = new JTextField();
        UITheme.styleTextField(txtNik);
        UITheme.styleTextField(txtNama);
        UITheme.styleTextField(txtHp);
        UITheme.styleTextField(txtAlamat);
        JButton btnSimpan = UITheme.createPrimaryButton("Tambah Penghuni");

        form.add(createLabel("NIK:")); form.add(txtNik);
        form.add(createLabel("Nama Lengkap:")); form.add(txtNama);
        form.add(createLabel("No HP:")); form.add(txtHp);
        form.add(createLabel("Alamat Asal:")); form.add(txtAlamat);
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

        JTable table = new JTable(modelPenghuni);
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        panel.add(form, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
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
