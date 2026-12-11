package crs.usermanagement;

import javax.swing.*;
import java.awt.*;

public class ResetPasswordWindow extends JFrame {

    public JTextField userText;
    public JPasswordField newPassText;
    public UserManager userManager;

    private static final int WINDOW_WIDTH = 400;
    private static final int WINDOW_HEIGHT = 250;
    private static final String FONT_STYLE = "Serif";

    public ResetPasswordWindow(UserManager manager) {
        this.userManager = manager;

        setTitle("Reset User Password");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(Color.decode("#d0e0ff"));
        panel.setLayout(null);
        Font componentFont = new Font(FONT_STYLE, Font.PLAIN, 12);
        int y_pos = 30; 

        JLabel userLabel = new JLabel("Username to Reset:");
        userLabel.setBounds(30, y_pos, 120, 25);
        userLabel.setFont(componentFont);
        panel.add(userLabel);

        userText = new JTextField(20);
        userText.setBounds(160, y_pos, 200, 25);
        panel.add(userText);
        y_pos += 40;

        JLabel newPassLabel = new JLabel("New Password:");
        newPassLabel.setBounds(30, y_pos, 120, 25);
        newPassLabel.setFont(componentFont);
        panel.add(newPassLabel);

        newPassText = new JPasswordField(20);
        newPassText.setBounds(160, y_pos, 200, 25);
        panel.add(newPassText);
        y_pos += 50;

        JButton resetButton = new JButton("RESET PASSWORD");
        resetButton.setBounds(160, y_pos, 150, 30);
        resetButton.setFont(componentFont);
        panel.add(resetButton);

        resetButton.addActionListener(e -> handleReset());

        add(panel);
        setVisible(true);
    }

    private void handleReset() {
        String username = userText.getText().trim();
        String newPassword = new String(newPassText.getPassword());

        if (username.isEmpty() || newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and New Password cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = userManager.resetPassword(username, newPassword);

        if (success) {
            JOptionPane.showMessageDialog(this, "Password for user '" + username + "' has been reset successfully.", "Password Reset Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose(); 
        } else {
            JOptionPane.showMessageDialog(this, "Reset Failed: Username '" + username + "' not found.", "Reset Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}