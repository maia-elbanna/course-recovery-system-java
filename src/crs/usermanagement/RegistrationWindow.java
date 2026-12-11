package crs.usermanagement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegistrationWindow extends JFrame {

    private JTextField userText;
    private JPasswordField passText;
    private JComboBox<String> roleCombo;
    private UserManager userManager;
    private JTextField emailText;

    private static final int WINDOW_WIDTH = 450;
    private static final int WINDOW_HEIGHT = 280;
    private static final String FONT_STYLE = "Serif";

    public RegistrationWindow(UserManager manager) {
        this.userManager = manager;

        setTitle("CRS User Registration");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(Color.decode("#d0e0ff"));
        panel.setLayout(null);
        Font componentFont = new Font(FONT_STYLE, Font.PLAIN, 12);
        int y_pos = 30;

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, y_pos, 80, 25); userLabel.setFont(componentFont); panel.add(userLabel);
        userText = new JTextField(20);
        userText.setBounds(140, y_pos, 250, 25); panel.add(userText); y_pos += 40;

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, y_pos, 80, 25); passLabel.setFont(componentFont); panel.add(passLabel);
        passText = new JPasswordField(20);
        passText.setBounds(140, y_pos, 250, 25); panel.add(passText); y_pos += 40;

        JLabel roleLabel = new JLabel("User Role:");
        roleLabel.setBounds(50, y_pos, 80, 25); roleLabel.setFont(componentFont); panel.add(roleLabel);
        String[] roles = {"Officer", "Admin"};
        roleCombo = new JComboBox<>(roles);
        roleCombo.setBounds(140, y_pos, 150, 25); panel.add(roleCombo); y_pos += 50;

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(50, y_pos, 80, 25); emailLabel.setFont(componentFont); panel.add(emailLabel);
        emailText = new JTextField(20);
        emailText.setBounds(140, y_pos, 250, 25); panel.add(emailText);
        y_pos += 40;

        JButton registerButton = new JButton("REGISTER");
        registerButton.setBounds(140, y_pos, 120, 30); registerButton.setFont(componentFont); panel.add(registerButton);

        registerButton.addActionListener(e -> handleRegistration());

        add(panel);
        setVisible(true);
    }

    private void handleRegistration() {
        String username = userText.getText().trim();
        String password = new String(passText.getPassword());
        String role = (String) roleCombo.getSelectedItem();
        String email = emailText.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and Password cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if(email.isEmpty()) {
            email = "noemail@example.com"; // default placeholder if user doesn't enter
        }

        User newUser = null;
        String status = "Active";

        if (role.equals("Admin")) {
            newUser = new Admin(username, password, status,email);
        } else if (role.equals("Officer")) {
            newUser = new Officer(username, password, status,email);
        }

        if (newUser == null) {
            JOptionPane.showMessageDialog(this, "Failed to create user object.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = userManager.addUser(newUser);

        if (success) {
            JOptionPane.showMessageDialog(this, "User " + username + " registered successfully as " + role + ". Saved to txt.", "Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration Failed: Username '" + username + "' already exists or system array is full.", "Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}