package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import manajemenkos.model.Pengguna;

public class MainFrame extends JFrame {
    private final Pengguna penggunaAktif;
    private final JTabbedPane tabbedPane = new JTabbedPane();

    public MainFrame(Pengguna penggunaAktif) {
        this.penggunaAktif = penggunaAktif;
        setTitle("Manajemen Kos - " + penggunaAktif.getNamaLengkap() + " (" + penggunaAktif.getPeran() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JLabel lblUser = new JLabel("Login sebagai: " + penggunaAktif.getNamaLengkap() + " [" + penggunaAktif.getPeran() + "]");
        JButton btnLogout = new JButton("Keluar");
        btnLogout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
        topBar.add(lblUser);
        topBar.add(btnLogout);

        tabbedPane.addTab("Master Data", new MasterDataPanel());
        tabbedPane.addTab("Sewa Kamar", new SewaForm());

        add(topBar, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
}
