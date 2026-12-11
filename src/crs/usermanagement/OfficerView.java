package crs.usermanagement;

import javax.swing.*;
import java.awt.*;

public class OfficerView extends JFrame {
    private UserManager userManager;
    private User currentUser;
    private static final Font BTN_FONT = new Font("SansSerif", Font.BOLD, 13);

    public OfficerView(User officerUser,  UserManager userManager) {
        this.userManager = userManager;
        this.currentUser = officerUser;


        setTitle("Officer Dashboard - " + officerUser);
        setSize(500, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.decode("#90d5ff"));

        JLabel title = new JLabel("Academic Officer Control Panel", SwingConstants.CENTER);
        title.setBounds(50, 20, 400, 30);
        title.setFont(new Font("Serif", Font.BOLD, 22));
        panel.add(title);

        int y = 70;
        int w = 300;
        int h = 35;
        int x = 100;


        JButton deactBtn = new JButton("1. Deactivate Officer");
        setupButton(deactBtn, x, y, w, h, panel);
        deactBtn.addActionListener(e -> handleDeactivate());
        y += 45;

        JButton addUserBtn = new JButton("2. Add New User");
        setupButton(addUserBtn, x, y, w, h, panel);
        addUserBtn.addActionListener(e -> {
            new RegistrationWindow(userManager);
        });
        y += 45;

        JButton changePassBtn = new JButton("3. Change Password");
        setupButton(changePassBtn, x, y, w, h, panel);
        changePassBtn.addActionListener(e -> new crs.usermanagement.ChangePasswordWindow(userManager));
        y += 45;

        JButton eligibilityButton = new JButton("4. Eligibility Check");
        setupButton(eligibilityButton, x, y, w, h, panel);
        y += 50;

        JButton emailButton = new JButton("5. Email System");
        setupButton(emailButton, x, y, w, h, panel);
        y += 50;

        JButton performanceButton = new JButton("6. Performance Report");
        setupButton(performanceButton, x, y, w, h, panel);
        y += 50;

        JButton recoveryButton = new JButton("7. Course Recovery Plan");
        setupButton(recoveryButton, x, y, w, h, panel);
        y += 50;

        JButton logoutBtn = new JButton("LOGOUT");
        logoutBtn.setBounds(150, y + 15, 200, 35);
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

        recoveryButton.addActionListener(e -> {
            this.setVisible(false);
            new crs.Recovery.MainGUI(officerUser,userManager);
        });

        eligibilityButton.addActionListener(e -> {
            this.setVisible(false);
            new crs.Eligibility.EligibilityCheckGUI(officerUser,userManager,"officer");
        });

        emailButton.addActionListener(e -> {
            this.setVisible(false);
            new crs.service.EmailGUI(officerUser, userManager,"officer");
        });

        performanceButton.addActionListener(e -> {
            this.setVisible(false);
            new crs.Academic.ReportGUI3(officerUser, userManager,"officer");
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
                JOptionPane.showMessageDialog(this, "User Deactivated Successfully.");
            } else {
                JOptionPane.showMessageDialog(this, "User not found.");
            }
        }
    }

    private void handleUserReset() {
        String target = JOptionPane.showInputDialog(this, "Enter Username to Reset:");
        if (target != null && !target.trim().isEmpty()) {
            User u = userManager.findByUsername(target.trim());
            if (u != null) {
                new RecoveryWindow(userManager);
            } else {
                JOptionPane.showMessageDialog(this, "User not found.");
            }
        }
    }
}