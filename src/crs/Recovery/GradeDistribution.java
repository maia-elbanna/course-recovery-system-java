package crs.Recovery;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class GradeDistribution {
    private JButton back3;
    private JComboBox<String> Module2Grade;
    private JComboBox<String> Component2Grade;
    private JComboBox<String> NewGrade;
    private JButton Search3;
    private JTextField StudentID3;
    private JTextPane ModulesView;
    private ArrayList<String> FailedCourse2 = new ArrayList<>();
    private ArrayList<String> FailedComponent = new ArrayList<>();
    private ArrayList<String> CourseReference = new ArrayList<>();

    private Student currentStudent;

    public GradeDistribution() {
        initializeComponents();
    }

    private void initializeComponents() {
        Module2Grade = new JComboBox<>();
        Component2Grade = new JComboBox<>();
        NewGrade = new JComboBox<>();
        back3 = new JButton("Back To Menu");
        Search3 = new JButton("Load Course");
        StudentID3 = new JTextField();
        ModulesView = new JTextPane();
        Module2Grade.addItem("Select an option");
        Component2Grade.addItem("Select an option");
        NewGrade.addItem("Select an option");
        Module2Grade.addActionListener(e -> {
            String selectedCourse = (String) Module2Grade.getSelectedItem();
            if (selectedCourse != null && !selectedCourse.equals("Select an option")) {
            } else {
                Component2Grade.removeAllItems();
                Component2Grade.addItem("Select an option");
            }
        });

    }
    public ArrayList<String> getCourseReference() {
        return CourseReference;
    }
    public ArrayList<String> getFailedComponent() {
        return FailedComponent;
    }

    public void DisplayModules(String studentID3, JTextPane courseComp) {
        this.currentStudent = new Student(studentID3);
        ModulesView = courseComp;
        FailedCourse2.clear();
        FailedComponent.clear();
        CourseReference.clear();
        boolean populate = false;
        if (courseComp != null) {
            courseComp.setText("");
        }
        if (!currentStudent.isValidStudent()) {
            JOptionPane.showMessageDialog(null, "Please enter a Student ID");
            resetComboboxes();
            return;
        }
        if (!currentStudent.loadFailedCourses()) {
            JOptionPane.showMessageDialog(null, "Student has no failed courses or error reading data");
            resetComboboxes();
            return;
        }
        FailedCourse2.addAll(currentStudent.getFailedCourseIds());
        FailedComponent.addAll(currentStudent.getFailedComponents());
        CourseReference.addAll(currentStudent.getFailedCourseIds());

        if (Module2Grade != null) {
            Module2Grade.removeAllItems();
            Module2Grade.setEnabled(true);
        }
        if (Component2Grade != null) {
            Component2Grade.removeAllItems();
            Component2Grade.setEnabled(true);
        }
        if (courseComp != null) {
            StyledDocument doc = courseComp.getStyledDocument();
            Style defaultStyle = doc.addStyle("default", null);
            StyleConstants.setFontFamily(defaultStyle, "serif");
            StyleConstants.setFontSize(defaultStyle, 18);

            for (int i = 0; i < FailedCourse2.size(); i++) {
                String courseID = FailedCourse2.get(i);
                String component = FailedComponent.get(i);
                String grade = currentStudent.getFailedGrades().get(i);

                try {
                    doc.insertString(doc.getLength(), "Course ID: " + courseID + " /Course Component: " + component + " /Previous Grade: " + grade + "\n\n", defaultStyle);
                    populate = true;
                } catch (BadLocationException ex) {
                }
            }
        }
        if (populate) {
            Module2Grade.setEnabled(true);

        } else {
            resetComboboxes();
        }
    }

    private void resetComboboxes() {
        if (Module2Grade != null) {
            Module2Grade.removeAllItems();
            Module2Grade.addItem("Select an option");
            Module2Grade.setEnabled(false);
        }
        if (Component2Grade != null) {
            Component2Grade.removeAllItems();
            Component2Grade.addItem("Select an option");
            Component2Grade.setEnabled(false);
        }
    }

    public void addModules(JComboBox<String> Module2Grade) {
        Component2Grade.removeAllItems();
        Component2Grade.addItem("Select an option");
        for (int i = FailedCourse2.size() - 1; i > 0; i--) {
            if (FailedCourse2.get(i).equals(FailedCourse2.get(i - 1))) {
                FailedCourse2.remove(i);
            }
        }
        for (int i = 0; i < FailedCourse2.size(); i++) {
            Module2Grade.addItem(FailedCourse2.get(i));
        }
    }

    public void addComponent(String selectedCode, JComboBox<String> Component2Grade) {
        if (selectedCode != null && !selectedCode.equals("Select an option")) {
            Component2Grade.removeAllItems();
            Component2Grade.addItem("Select an option");
            for (int i = 0; i < CourseReference.size(); i++) {
                if (CourseReference.get(i).equals(selectedCode)) {
                    Component2Grade.addItem(FailedComponent.get(i));
                }
            }
        }
    }

    public void addG (JComboBox<String> NewGrade) {
        NewGrade.removeAllItems();
        NewGrade.addItem("Select an option");
        NewGrade.addItem("C+");
        NewGrade.addItem("C");
        NewGrade.addItem("C-");
        NewGrade.addItem("D");
        NewGrade.addItem("F");
    }

    public static void resetAllComboboxes(JComboBox<String> Module2Grade, JComboBox<String> Component2Grade, JComboBox<String> NewGrade) {
        Module2Grade.removeAllItems();
        Module2Grade.addItem("Select an option");
        Module2Grade.setEnabled(false);

        Component2Grade.removeAllItems();
        Component2Grade.addItem("Select an option");
        Component2Grade.setEnabled(false);

        NewGrade.setSelectedItem("Select an option");
        NewGrade.setEnabled(false);
    }

    public void updateGrades (String selectedCode, String selectedComponent, String selectedGrade, String studentID3) {
        if (selectedGrade == null || selectedGrade.equals("Select an option")) {
            return;
        }
        String oldCode= "";
        List<String> lines = null;
        try {
            lines = Files.readAllLines(Paths.get("Resit_Info.txt"));
        } catch (IOException ex) {
        }
        List<String> updatedLines = new ArrayList<>();
        if (!lines.isEmpty()) {
            updatedLines.add(lines.get(0));
        }
        for (int k = 1; k < lines.size(); k++) {
            String line = lines.get(k);
            String[] data = line.split(",",-1);
            if (data[1].equals(studentID3) && data[3].equals(selectedCode) && data[4].equals(selectedComponent)) {
                data[9] = selectedGrade;
                data[8] = "Completed";
                oldCode = data[2];
            }
            String updatedLine = String.join(",", data);
            updatedLines.add(updatedLine);
        }
        try {
            Files.write(Paths.get("Resit_Info.txt"), updatedLines);
            JOptionPane.showMessageDialog(null, "Grades Has Been Added! ", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        List<String> lines2 = null;
        try {
            lines2 = Files.readAllLines(Paths.get("Grades.txt"));
        } catch (IOException ex) {
        }
        List<String> updatedLines2 = new ArrayList<>();
        if (!lines2.isEmpty()) {
            updatedLines2.add(lines2.get(0));
        }
        for (int k = 1; k < lines2.size(); k++) {
            String line2 = lines2.get(k);
            String[] data2 = line2.split(",");
            if (data2[0].equals(studentID3) && data2[1].equals(oldCode) && data2[2].equals(selectedComponent)) {
                data2[1] = selectedCode;
                data2[3] = selectedGrade;
            }
            String updatedLine2 = String.join(",", data2);
            updatedLines2.add(updatedLine2);
        }
        try {
            Files.write(Paths.get("Grades.txt"), updatedLines2);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        List<String> lines3 = null;
        try {
            lines3 = Files.readAllLines(Paths.get("Resit_Action_Plan.txt"));
        } catch (IOException ex) {
        }
        List<String> updatedlines3 = new ArrayList<>();
        if (!lines3.isEmpty()) {
            updatedlines3.add(lines3.get(0));
        }
        for (int k = 1; k < lines3.size(); k++) {
            String line3 = lines3.get(k);
            String[] data3 = line3.split(",",-1);
            if (data3[1].equals(studentID3) && data3[2].equals(selectedCode) && data3[3].equals(selectedComponent)) {
                data3[7] = "Completed";
            }
            String updatedLine3 = String.join(",", data3);
            updatedlines3.add(updatedLine3);
        }
        try {
            Files.write(Paths.get("Resit_Action_Plan.txt"), updatedlines3);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

    }
}