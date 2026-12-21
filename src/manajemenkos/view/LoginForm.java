package manajemenkos.view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import manajemenkos.dao.PenggunaDAO;
import manajemenkos.dao.impl.PenggunaDAOImpl;
import manajemenkos.model.Pengguna;

public class LoginForm extends JFrame {
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JButton btnLogin = new JButton("Masuk");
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
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Kata Sandi:"), gbc);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin);

        add(panel, BorderLayout.CENTER);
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
        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return penggunaDAO.login(username, password);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    Pengguna user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(LoginForm.this,
                            "Username atau kata sandi salah.",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    new MainFrame(user).setVisible(true);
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
