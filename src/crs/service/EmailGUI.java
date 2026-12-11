package crs.service;

import javax.swing.*;
import java.awt.*;

import crs.Academic.ReportGUI3;
import crs.Recovery.MainGUI;
import crs.usermanagement.AdminDashboard;
import crs.service.EmailService;
import crs.usermanagement.User;
import crs.usermanagement.UserManager;
import crs.usermanagement.AdminDashboard;

public class EmailGUI extends JFrame {

    private JTextField recipientField;
    private JTextField subjectField;
    private JTextArea messageArea;
    private JButton backButton;
    private JButton sendButton;
    private JLabel statusLabel;
    private crs.usermanagement.User adminUser;
    private crs.usermanagement.UserManager userManager;



    public EmailGUI(User adminUser, UserManager userManager,String role) {

        setTitle("Email Notification System");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center window

        recipientField = new JTextField(30);
        subjectField = new JTextField(30);
        messageArea = new JTextArea(10, 30);
        sendButton = new JButton("Send Email");
        backButton = new JButton("Back");
        statusLabel = new JLabel("Status: Idle");

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Recipient
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Recipient Email:"), gbc);
        gbc.gridx = 1;
        panel.add(recipientField, gbc);

        // Subject
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Subject:"), gbc);
        gbc.gridx = 1;
        panel.add(subjectField, gbc);

        // Message
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.NORTH;
        panel.add(new JLabel("Message:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(messageArea), gbc);

        // Panel for Send and Back buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.add(sendButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        // Status label
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(statusLabel, gbc);

        add(panel);

        // Send button action
        sendButton.addActionListener(e -> {
            String to = recipientField.getText();
            String subject = subjectField.getText();
            String message = messageArea.getText();

            if (to.isEmpty() || subject.isEmpty() || message.isEmpty()) {
                statusLabel.setText("Status: Please fill all fields.");
                return;
            }

            try {
                crs.service.EmailService.sendCustomEmailbyemail(to, subject, message);
                statusLabel.setText("Status: Email Sent Successfully!");
            } catch (Exception ex) {
                ex.printStackTrace();
                statusLabel.setText("Status: Failed to send email.");
            }
        });

        // Back button action

        backButton.addActionListener(e -> {
            this.dispose();
            if ("admin".equals(role)) {
                new AdminDashboard(adminUser, userManager);
            } else if ("officer".equals(role)) {
                new crs.usermanagement.OfficerView(adminUser, userManager);
            }
        });


        setVisible(true);
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            UserManager userManager = new UserManager();
            User adminUser = userManager.findByUsername("admin"); // returns Admin instance
            new EmailGUI(adminUser, userManager, adminUser.getRole());
        });
    }
}
