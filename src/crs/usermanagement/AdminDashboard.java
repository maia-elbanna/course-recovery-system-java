package crs.usermanagement;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private UserManager userManager;
    private User currentUser;
    private static final Font BTN_FONT = new Font("SansSerif", Font.BOLD, 13);

    public AdminDashboard(User adminUser, UserManager userManager) {
        this.userManager = userManager;
        this.currentUser = adminUser;

        setTitle("Admin Dashboard - " + adminUser.getUsername());
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.decode("#90d5ff"));

        JLabel title = new JLabel("Admin Control Panel", SwingConstants.CENTER);
        title.setBounds(50, 20, 400, 30);
        title.setFont(new Font("Serif", Font.BOLD, 22));
        panel.add(title);

        int y = 70;
        int w = 300;
        int h = 40;
        int x = 100;

        JButton addUserBtn = new JButton("1. Add New User");
        setupButton(addUserBtn, x, y, w, h, panel);
        y += 50;

        JButton deactBtn = new JButton("2. Deactivate User");
        setupButton(deactBtn, x, y, w, h, panel);
        y += 50;

        JButton changePassBtn = new JButton("3. Change Password");
        setupButton(changePassBtn, x, y, w, h, panel);
        changePassBtn.addActionListener(e -> new crs.usermanagement.ChangePasswordWindow(userManager));
        y += 50;

        JButton eligibilityButton = new JButton("4. Eligibility Check");
        setupButton(eligibilityButton, x, y, w, h, panel);
        y += 50;

        JButton emailButton = new JButton("5. Email System");
        setupButton(emailButton, x, y, w, h, panel);
        y += 50;

        JButton performanceButton = new JButton("6. Performance Report");
        setupButton(performanceButton, x, y, w, h, panel);
        y += 50;

        JButton logoutBtn = new JButton("LOGOUT");
        logoutBtn.setBounds(150, y + 10, 200, 35);
        logoutBtn.setBackground(Color.decode("#ffcccc"));
        logoutBtn.setFont(BTN_FONT);
        panel.add(logoutBtn);

        logoutBtn.addActionListener(e -> {
            dispose();
            userManager.logUserTimestamp(currentUser.getUsername(), "Logout");
            new LoginWindow();
        });

        add(panel);
        setVisible(true);

        eligibilityButton.addActionListener(e -> {
            this.setVisible(false);
            new crs.Eligibility.EligibilityCheckGUI(adminUser, userManager,"admin").setVisible(true);
        });

        emailButton.addActionListener(e -> {
            this.setVisible(false);
            new crs.service.EmailGUI(adminUser, userManager,"admin").setVisible(true);
        });

        performanceButton.addActionListener(e -> {
            this.setVisible(false);
            new crs.Academic.ReportGUI3(adminUser, userManager,"admin").setVisible(true);
        });

        addUserBtn.addActionListener(e -> {
            new RegistrationWindow(userManager);
        });

        deactBtn.addActionListener(e -> {
            handleDeactivate();
        });
    }

    private void setupButton(JButton btn, int x, int y, int w, int h, JPanel p) {
        btn.setBounds(x, y, w, h);
        btn.setFont(BTN_FONT);
        btn.setBackground(Color.WHITE);
        btn.setFocusPainted(false);
        p.add(btn);
    }

    private void handleDeactivate() {
        String target = JOptionPane.showInputDialog(this, "Enter Username to Deactivate:");
        if (target != null && !target.trim().isEmpty()) {
            if (userManager.deactivateUser(target.trim())) {
                JOptionPane.showMessageDialog(this, "User Deactivated.");
            } else {
                JOptionPane.showMessageDialog(this, "User not found.");
            }
        }
    }
}
