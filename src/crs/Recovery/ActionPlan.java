package crs.Recovery;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ActionPlan extends BaseBackend {

    public ActionPlan() {
        super("");
    }

    @Override
    public void initializePanel(JPanel panel) {}

    @Override
    public void refreshData() {}

    @Override
    public void cleanup() {}

    // Code--------------------------------------------------------------------------------
    private ArrayList<String> FailedCourse2 = new ArrayList<>();
    private ArrayList<String> FailedComponent = new ArrayList<>();
    private ArrayList<String> CourseReference = new ArrayList<>();

    public void LoadCourses(String studentID22) {
        FailedCourse2.clear();
        FailedComponent.clear();
        CourseReference.clear();
        studentID22 = studentID22.trim();
        if (studentID22.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter a Student ID");
            return;
        }
        List<String> lines = null;
        try {
            lines = Files.readAllLines(Paths.get("Resit_Info.txt"));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error reading Resit_Info.txt: " + ex.getMessage());
            return;
        }
        Set<String> uniqueCourses = new LinkedHashSet<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",");
            if (data.length >= 4 && data[1].equals(studentID22) && (data[5].equals("D") || data[5].equals("F"))) {
                String courseID = data[3];
                if (uniqueCourses.add(courseID)) {
                    String component = data[4];
                    String grade = data[5];
                    FailedCourse2.add(courseID);
                    FailedComponent.add(component);
                    CourseReference.add(courseID);
                }
            }
        }
    }

    public void addCourse(JComboBox<String> Course2Enroll2) {
        Course2Enroll2.removeAllItems();
        Course2Enroll2.addItem("Select an option");
        for (String course : FailedCourse2) {
            Course2Enroll2.addItem(course);
        }
    }
}