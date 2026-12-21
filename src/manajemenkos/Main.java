package manajemenkos;

import javax.swing.SwingUtilities;
import manajemenkos.util.UITheme;
import manajemenkos.view.LoginForm;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> UITheme.fadeIn(new LoginForm()));
    }
}
