package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import manajemenkos.dao.PenggunaDAO;
import manajemenkos.dao.impl.PenggunaDAOImpl;
import manajemenkos.model.Pengguna;
import manajemenkos.util.UITheme;

public class LoginForm extends JFrame {
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JButton btnLogin = UITheme.createPrimaryButton("Masuk");
    private final PenggunaDAO penggunaDAO = new PenggunaDAOImpl();

    public LoginForm() {
        setTitle("Login - Manajemen Kos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        initUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void initUI() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG_LIGHT);
        wrapper.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;

        JLabel lblTitle = new JLabel("Manajemen Kos", SwingConstants.CENTER);
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.PRIMARY_HOVER);
        gbc.gridx = 0; gbc.gridy = 0;
        card.add(lblTitle, gbc);

        JLabel lblSub = new JLabel("Silakan masuk untuk melanjutkan", SwingConstants.CENTER);
        lblSub.setFont(UITheme.FONT_SUBTITLE);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 6, 16, 6);
        card.add(lblSub, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 6, 6, 6);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UITheme.FONT_BOLD);
        lblUser.setForeground(UITheme.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 2;
        card.add(lblUser, gbc);

        UITheme.styleTextField(txtUsername);
        gbc.gridx = 1;
        card.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("Kata Sandi");
        lblPass.setFont(UITheme.FONT_BOLD);
        lblPass.setForeground(UITheme.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 3;
        card.add(lblPass, gbc);

        UITheme.styleTextField(txtPassword);
        gbc.gridx = 1;
        card.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 4, 6);
        card.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin);

        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Username dan kata sandi wajib diisi.",
                "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Memeriksa...");
        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return penggunaDAO.login(username, password);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                btnLogin.setText("Masuk");
                try {
                    Pengguna user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(LoginForm.this,
                            "Username atau kata sandi salah.",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    UITheme.fadeIn(new MainFrame(user));
                    dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LoginForm.this,
                        "Gagal terhubung ke database: " + ex.getMessage(),
                        "Kesalahan", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
