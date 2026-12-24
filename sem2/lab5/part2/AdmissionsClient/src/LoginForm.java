import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class LoginForm extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginForm() {
        setTitle("Вход — Приёмная комиссия");
        setSize(340, 160);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 5, 5));
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Войти");
        add(new JLabel("  Логин:"));
        add(usernameField);
        add(new JLabel("  Пароль:"));
        add(passwordField);
        add(new JPanel());
        add(loginButton);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String encodedAuth = Base64.getEncoder()
                    .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));

            System.out.println("Encoded Auth: " + encodedAuth);

            AdmissionsForm mainForm = new AdmissionsForm(encodedAuth, username);
            mainForm.setVisible(true);
            dispose();
        });
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}