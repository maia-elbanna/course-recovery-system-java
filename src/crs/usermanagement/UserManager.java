package crs.usermanagement;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.StringTokenizer;

public class UserManager {
    private final String txtFile = "user_email.txt";
    private final String logFile = "audit.dat";
    private User[] users = new User[100];
    private int userCount = 0;

    public UserManager() {
        loadUsers();
    }

    public void loadUsers() {
        users = new User[100];
        userCount = 0;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(txtFile));
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                StringTokenizer tokens = new StringTokenizer(line, ",");
                if (tokens.countTokens() >= 5) {
                    String uname = tokens.nextToken().trim();
                    String pwd = tokens.nextToken().trim();
                    String role = tokens.nextToken().trim();
                    String status = tokens.nextToken().trim();
                    String email = tokens.nextToken().trim();

                    User user = null;
                    if (role.equals("Admin")) {
                        user = new Admin(uname, pwd, status, email);
                    } else if (role.equals("Officer")) {
                        user = new Officer(uname, pwd, status, email);
                    }

                    if (user != null && userCount < users.length) {
                        users[userCount] = user;
                        userCount++;
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found. Creating new database.");
            users[0] = new Admin("admin", "Admin@123456", "Active", "admin@example.com");
            userCount = 1;
            saveUsers();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void saveUsers() {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(txtFile, false));
            pw.println("username,password,role,status,email");
            for (int i = 0; i < userCount; i++) {
                pw.println(users[i].totxt());
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }
    private boolean validatePasswordComplexity(String password) {
        if (password.length() < 12) {
            System.out.println("Password Error: Must be at least 12 characters.");
            return false;
        }

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;
        String symbols = "!@#$%^&*()_+-=[]{}|;':\",./<>?";

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (symbols.indexOf(c) != -1) hasSymbol = true;
        }

        if (!hasUpper || !hasLower || !hasDigit || !hasSymbol) {
            System.out.println("Password Error: Must mix Uppercase, Lowercase, Numbers, and Symbols.");
            return false;
        }
        return true;
    }

    private boolean isPasswordUnique(String password) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getPassword().equals(password)) {
                System.out.println("Password Error: This password is already used by another account.");
                return false;
            }
        }
        return true;
    }


    public User findByUsername(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(username)) {
                return users[i];
            }
        }
        return null;
    }

    public User authenticate(String username, String password) {
        User u = findByUsername(username);
        if (u != null && u.getPassword().equals(password) && u.getStatus().equals("Active")) {
            logUserTimestamp(username, "Login");
            return u;
        }
        return null;
    }

    public void logUserTimestamp(String username, String action) {
        DataOutputStream dos = null;
        try {
            dos = new DataOutputStream(new FileOutputStream(logFile, true));
            long timestamp = System.currentTimeMillis();
            dos.writeUTF(new Date().toString() + " - " + username + " - " + action);
            dos.writeLong(timestamp);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (dos != null) {
                try {
                    dos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    public boolean addUser(User newUser) {
        if (findByUsername(newUser.getUsername()) != null) return false;


        if (!validatePasswordComplexity(newUser.getPassword())) return false;
        if (!isPasswordUnique(newUser.getPassword())) return false;

        if (userCount < users.length) {
            users[userCount] = newUser;
            userCount++;
            saveUsers();
            return true;
        }
        return false;
    }

    public boolean deactivateUser(String username) {
        User user = findByUsername(username);
        if (user != null) {
            user.setStatus("Inactive");
            saveUsers();
            logUserTimestamp(username, "Deactivated");
            return true;
        }
        return false;
    }

    public boolean resetPassword(String username, String newPassword) {
        User user = findByUsername(username);
        if (user != null) {
            if (!validatePasswordComplexity(newPassword)) return false;
            if (!isPasswordUnique(newPassword)) return false;

            user.setPassword(newPassword);
            saveUsers();
            logUserTimestamp(username, "Password Reset by Admin");
            return true;
        }
        return false;
    }
    public boolean changePassword(String username, String currentPass, String newPass) {
        User user = findByUsername(username);
        if (user != null && user.getPassword().equals(currentPass)) {

            if (!validatePasswordComplexity(newPass)) return false;
            if (!isPasswordUnique(newPass)) return false;

            user.setPassword(newPass);
            saveUsers();
            logUserTimestamp(username, "Password Changed");
            return true;
        }
        return false;
    }

    public void updateUser(User u) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(u.getUsername())) {
                users[i] = u;
                saveUsers();
                return;
            }
        }
    }

    public User[] getAllUsers() {
        User[] activeUsers = new User[userCount];
        System.arraycopy(users, 0, activeUsers, 0, userCount);
        return activeUsers;
    }
}