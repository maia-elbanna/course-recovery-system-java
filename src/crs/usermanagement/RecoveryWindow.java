package crs.usermanagement;

import javax.swing.*;
import java.util.Random;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;


public class RecoveryWindow extends JFrame {

    private JTextField emailField, codeField;
    private JButton sendCodeButton, verifyCodeButton;
    private String generatedCode;
    private UserManager userManager;

    public RecoveryWindow(UserManager userManager) {
        this.userManager = userManager;

        setTitle("Account Recovery");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel emailLabel = new JLabel("Enter Email:");
        emailLabel.setBounds(40, 30, 100, 25);
        add(emailLabel);

        emailField = new JTextField(20);
        emailField.setBounds(150, 30, 200, 25);
        add(emailField);

        sendCodeButton = new JButton("Send Code");
        sendCodeButton.setBounds(150, 70, 200, 28);
        add(sendCodeButton);

        JLabel codeLabel = new JLabel("Enter Code:");
        codeLabel.setBounds(40, 120, 100, 25);
        add(codeLabel);

        codeField = new JTextField(20);
        codeField.setBounds(150, 120, 200, 25);
        codeField.setEnabled(false);
        add(codeField);

        verifyCodeButton = new JButton("Verify Code");
        verifyCodeButton.setBounds(150, 160, 200, 28);
        verifyCodeButton.setEnabled(false);
        add(verifyCodeButton);
        verifyCodeButton.addActionListener(e -> verifyCode());

        sendCodeButton.addActionListener(e -> {
            String email = emailField.getText().trim();

            if (!EmailCheck(email)) {
                JOptionPane.showMessageDialog(this,
                        "Email not registered!",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            generatedCode = generateVerificationCode();
            crs.service.EmailService.sendPasswordRecoveryCode(emailField.getText(), generatedCode);
            codeField.setEnabled(true);
            verifyCodeButton.setEnabled(true);

            JOptionPane.showMessageDialog(this,
                    "Verification code has been sent to your email!");
        });


        setVisible(true);

    }

    public boolean EmailCheck(String email) {
        try {
            List<String> lines = Files.readAllLines(Paths.get("user_email.txt"));

            for (String line : lines) {
                String[] data = line.split(",");

                if (data.length >= 5) {
                    String fileEmail = data[4].trim();
                    if (fileEmail.equalsIgnoreCase(email)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading user file: " + e.getMessage());
        }

        return false;
    }


    private static String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }

    private void verifyCode() {
        String inputCode = codeField.getText().trim();

        if (inputCode.equals(generatedCode)) {
            JOptionPane.showMessageDialog(this,
                    "Code verified! You may now reset your password.");

            dispose();
            new ChangePassword2(emailField.getText().trim());
        } else {
            JOptionPane.showMessageDialog(this,
                    "Incorrect code!",
                    "Verification Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
