package crs.Recovery;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseBackend {

    private String studentID;
    private String currentUser;

    public BaseBackend(String studentID) {
        this.studentID = studentID;
        this.currentUser = "Student_" + studentID;
    }

    public abstract void initializePanel(JPanel panel);
    public abstract void refreshData();
    public abstract void cleanup();

    protected List<String> read(String filePath) {
        try {
            return Files.readAllLines(Paths.get(filePath));
        } catch (IOException e) {
            showError("Error reading file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    protected void write(String filePath, List<String> lines) {
        try {
            Files.write(Paths.get(filePath), lines);
        } catch (IOException e) {
            showError("Error writing file: " + e.getMessage());
        }
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(null, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public String getStudentID() {
        return studentID;
    }

    public void setStudentID(String studentID) {
        if (studentID != null && !studentID.trim().isEmpty()) {
            this.studentID = studentID;
        }
    }
}