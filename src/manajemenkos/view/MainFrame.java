package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import manajemenkos.model.Pengguna;
import manajemenkos.util.UITheme;

public class MainFrame extends JFrame {

  private final Pengguna penggunaAktif;
  private final JTabbedPane tabbedPane = new JTabbedPane();

  public MainFrame(Pengguna penggunaAktif) {
    this.penggunaAktif = penggunaAktif;
    setTitle(
      "Manajemen Kos - " +
        penggunaAktif.getNamaLengkap() +
        " (" +
        penggunaAktif.getPeran() +
        ")"
    );
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1020, 660);
    setLocationRelativeTo(null);
    initUI();
  }

  private void initUI() {
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(UITheme.BG_LIGHT);

    JPanel topBar = new JPanel(new BorderLayout());
    topBar.setBackground(UITheme.PRIMARY);
    topBar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

    JLabel lblBrand = new JLabel("Manajemen Kos");
    lblBrand.setFont(UITheme.FONT_TITLE);
    lblBrand.setForeground(Color.WHITE);

    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
    rightPanel.setOpaque(false);

    JLabel lblUser = new JLabel(
      penggunaAktif.getNamaLengkap() + " [" + penggunaAktif.getPeran() + "]"
    );
    lblUser.setFont(UITheme.FONT_BOLD);
    lblUser.setForeground(Color.WHITE);

    JButton btnLogout = UITheme.createSecondaryButton("Keluar");
    btnLogout.addActionListener(e -> {
      UITheme.fadeIn(new LoginForm());
      dispose();
    });

    rightPanel.add(lblUser);
    rightPanel.add(btnLogout);

    topBar.add(lblBrand, BorderLayout.WEST);
    topBar.add(rightPanel, BorderLayout.EAST);

    tabbedPane.setFont(UITheme.FONT_BOLD);
    tabbedPane.setBackground(UITheme.BG_LIGHT);
    tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

    if ("Admin".equalsIgnoreCase(penggunaAktif.getPeran())) {
      tabbedPane.addTab("Master Data", new MasterDataPanel());
    }
    tabbedPane.addTab("Sewa Kamar", new SewaForm());
    tabbedPane.addTab("Tagihan Bulanan", new TagihanForm());
    tabbedPane.addTab("Pembayaran", new PembayaranForm());
    tabbedPane.addTab("Pencarian", new PencarianPanel());
    tabbedPane.addTab("Laporan", new LaporanForm());
    tabbedPane.addTab("Keluhan & Perbaikan", new KeluhanForm());

    root.add(topBar, BorderLayout.NORTH);
    root.add(tabbedPane, BorderLayout.CENTER);
    add(root);
  }
}
