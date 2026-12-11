package crs.usermanagement;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordWindow extends JFrame {
    
    private JTextField userText;
    
    
    public ChangePasswordWindow(User user, UserManager manager) {
        setupUI(manager, user.getUsername(), false); 
    }

    
    public ChangePasswordWindow(UserManager manager) {
        setupUI(manager, "", true); 
    }

    private void setupUI(UserManager manager, String defaultUser, boolean isEditable) {
        setTitle("Change Password");
        setSize(400, 300);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(Color.decode("#90d5ff"));
        panel.setLayout(null);

        
        JLabel userLbl = new JLabel("Username:");
        userLbl.setBounds(20, 30, 120, 25);
        panel.add(userLbl);
        
        userText = new JTextField(defaultUser);
        userText.setBounds(150, 30, 200, 25);
        userText.setEditable(isEditable); 
        panel.add(userText);

        JLabel oldLbl = new JLabel("Current Password:");
        oldLbl.setBounds(20, 70, 120, 25);
        panel.add(oldLbl);
        JPasswordField oldTxt = new JPasswordField();
        oldTxt.setBounds(150, 70, 200, 25);
        panel.add(oldTxt);

     
        JLabel newLbl = new JLabel("New Password:");
        newLbl.setBounds(20, 110, 120, 25);
        panel.add(newLbl);
        JPasswordField newTxt = new JPasswordField();
        newTxt.setBounds(150, 110, 200, 25);
        panel.add(newTxt);

        JButton btn = new JButton("UPDATE PASSWORD");
        btn.setBounds(100, 160, 200, 35);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        panel.add(btn);

        btn.addActionListener(e -> {
            String targetUser = userText.getText().trim();
            String oldP = new String(oldTxt.getPassword());
            String newP = new String(newTxt.getPassword());
            
            if (targetUser.isEmpty() || oldP.isEmpty() || newP.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            
            if(manager.changePassword(targetUser, oldP, newP)) {
                JOptionPane.showMessageDialog(this, "Password Changed Successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect Current Password or User Not Found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(panel);
        setVisible(true);
    }
}