package crs.usermanagement;

import javax.swing.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.regex.Pattern;

public class ChangePassword2 extends JFrame {

    private JPasswordField newPassField, confirmPassField;
    private JButton btnUpdate;
    private String email;

    public ChangePassword2(String email) {
        this.email = email;

        setTitle("Change Password");
        setSize(400, 200);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel lblNew = new JLabel("New Password:");
        lblNew.setBounds(40, 30, 120, 25);
        add(lblNew);

        newPassField = new JPasswordField();
        newPassField.setBounds(160, 30, 180, 25);
        add(newPassField);

        JLabel lblConfirm = new JLabel("Confirm Password:");
        lblConfirm.setBounds(40, 70, 120, 25);
        add(lblConfirm);

        confirmPassField = new JPasswordField();
        confirmPassField.setBounds(160, 70, 180, 25);
        add(confirmPassField);

        btnUpdate = new JButton("Update Password");
        btnUpdate.setBounds(120, 120, 150, 30);
        add(btnUpdate);

        btnUpdate.addActionListener(e -> updatePass());

        setVisible(true);
    }

    private void updatePass() {
        String newPass = new String(newPassField.getPassword()).trim();
        String confirmPass = new String(confirmPassField.getPassword()).trim();

        if (newPass.equals("") || confirmPass.equals("")) {
            JOptionPane.showMessageDialog(this, "Please fill both fields!");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        if (!checkPasswordComplex(newPass)) {
            JOptionPane.showMessageDialog(this, "Password must be 12+ chars and have upper, lower, number, symbol!");
            return;
        }

        try {
            Path userFile = Paths.get("user_email.txt");
            List<String> users = Files.readAllLines(userFile);

            for (String line : users) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[1].trim().equals(newPass)) {
                    JOptionPane.showMessageDialog(this, "This password is already used. Try another one!");
                    return;
                }
            }

            Path emailFile = Paths.get("user_email.txt");
            List<String> emails = Files.readAllLines(emailFile);
            String username = "";
            boolean found = false;

            for (int i = 0; i < emails.size(); i++) {
                String[] data = emails.get(i).split(",");
                if (data.length >= 5 && data[4].trim().equalsIgnoreCase(email)) {
                    username = data[0].trim();
                    data[1] = newPass;
                    emails.set(i, String.join(",", data));
                    found = true;
                    break;
                }
            }

            if (!found) {
                JOptionPane.showMessageDialog(this, "Email not found in records!");
                return;
            }

            Files.write(emailFile, emails, StandardOpenOption.TRUNCATE_EXISTING);

            boolean userFound = false;
            for (int i = 0; i < users.size(); i++) {
                String[] parts = users.get(i).split(",");
                if (parts.length >= 2 && parts[0].trim().equalsIgnoreCase(username)) {
                    parts[1] = newPass;
                    users.set(i, String.join(",", parts));
                    userFound = true;
                    break;
                }
            }

            if (userFound) {
                Files.write(userFile, users, StandardOpenOption.TRUNCATE_EXISTING);
                JOptionPane.showMessageDialog(this, "Password changed successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "User not found in user.txt!");
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Something went wrong: " + ex.getMessage());
        }
    }

    private boolean checkPasswordComplex(String pass) {
        if (pass.length() < 12) return false;
        boolean upper = Pattern.compile("[A-Z]").matcher(pass).find();
        boolean lower = Pattern.compile("[a-z]").matcher(pass).find();
        boolean digit = Pattern.compile("[0-9]").matcher(pass).find();
        boolean symbol = Pattern.compile("[^a-zA-Z0-9]").matcher(pass).find();
        if (upper && lower && digit && symbol) return true;
        else return false;
    }
}
