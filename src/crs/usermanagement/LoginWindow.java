package crs.usermanagement;

import javax.swing.*;
import java.awt.*;


public class LoginWindow extends JFrame {

    private JTextField userText;
    private JPasswordField passText;
    private UserManager userManager;
    private UserManager userManager2menu;
    private User user2menu;

    private static final int W_WIDTH = 450;
    private static final int W_HEIGHT = 400;
    private static final Font MAIN_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);

    public LoginWindow() {
        userManager = new UserManager();
        setTitle("CRS Login Portal");
        setSize(W_WIDTH, W_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(Color.decode("#90d5ff"));
        panel.setLayout(null);

        JLabel title = new JLabel("System Login", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 24));
        title.setBounds(0, 20, W_WIDTH, 40);
        panel.add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 100, 25);
        userLabel.setFont(BOLD_FONT);
        panel.add(userLabel);

        userText = new JTextField(20);
        userText.setBounds(150, 80, 200, 25);
        userText.setFont(MAIN_FONT);
        panel.add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 100, 25);
        passLabel.setFont(BOLD_FONT);
        panel.add(passLabel);

        passText = new JPasswordField(20);
        passText.setBounds(150, 120, 200, 25);
        passText.setFont(MAIN_FONT);
        panel.add(passText);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(50, 170, 160, 35);
        loginButton.setFont(BOLD_FONT);
        loginButton.setBackground(Color.WHITE);
        panel.add(loginButton);

        JButton registerButton = new JButton("REGISTER");
        registerButton.setBounds(230, 170, 160, 35);
        registerButton.setFont(BOLD_FONT);
        registerButton.setBackground(Color.WHITE);
        panel.add(registerButton);

        JButton forgotButton = new JButton("Forgot Password?");
        forgotButton.setBounds(140, 220, 160, 35);
        forgotButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        forgotButton.setBackground(Color.decode("#ffe6e6"));
        panel.add(forgotButton);

        forgotButton.addActionListener(e -> new RecoveryWindow(userManager));
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> new RegistrationWindow(userManager));

        add(panel);
        setVisible(true);
    }

    public void handleLogin() {
        String username = userText.getText();
        String password = new String(passText.getPassword());
        User user = userManager.authenticate(username, password);


        if (user != null) {
            this.dispose();
            if (user.getRole().equals("Admin")) {
                new AdminDashboard(user, userManager);
            } else if (user.getRole().equals("Officer")) {
                this.userManager2menu = userManager;
                this.user2menu = user;
                new OfficerView(user, userManager2menu);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Credentials or Account Inactive", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new LoginWindow();
    }
}