package crs.Recovery;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class StudentHandlingService implements StudentServiceInterface {
    private ResitService resitService;

    public StudentHandlingService() {
        this.resitService = new ResitService();
    }

    @Override
    public Student loadStudent(String studentId) {
        Student student = new Student(studentId);
        loadStudentFailedCourses(student);
        return student;
    }

    private void loadStudentFailedCourses(Student student) {
        List<String> lines = null;
        try {
            lines = Files.readAllLines(Paths.get("Grades.txt"));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error reading Grades.txt: " + ex.getMessage());
            return;
        }
        student.getFailedCourseIds().clear();
        student.getFailedComponents().clear();
        student.getFailedGrades().clear();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",");
            if (data.length >= 4 && data[0].equals(student.getStudentId()) && (data[3].equals("D") || data[3].equals("F"))) {
                String courseID = data[1];
                String component = data[2];
                String grade = data[3];
                student.addFailedCourse(courseID, component, grade);
            }
        }
    }

    @Override
    public List<String> getFailedCourses(String studentId) {
        Student student = loadStudent(studentId);
        return student.getUniqueFailedCourses();
    }

    @Override
    public boolean canResitCourse(String studentId, String courseCode) {
        List<String> lines = null;
        try {
            lines = Files.readAllLines(Paths.get("Grades.txt"));
        } catch (IOException e) {
            return false;
        }

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",");
            if (data.length >= 5 && data[0].equals(studentId) && data[1].equals(courseCode)) {
                int attempt = Integer.parseInt(data[4]);
                if (attempt >= 3) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void processThirdResit(String studentId, String courseCode) {
        resitService.processThirdResitFailure(studentId, courseCode);
    }

    public void checkResitAttempts(String studentId) {
        List<String> lines = new ArrayList<>();
        try {
            lines = Files.readAllLines(Paths.get("Grades.txt"));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error reading file: " + e.getMessage());
            return;
        }

        boolean processedThirdResit = false;
        boolean foundFourthOrMore = false;
        boolean hasResits = false;

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",");
            if (data.length >= 5 && data[0].equals(studentId) && (data[4].equals("1") || data[4].equals("2") || data[4].equals("3"))) {
                hasResits = true;
                if (data.length >= 5 && data[0].equals(studentId) && data[4].equals("3")) {
                    processedThirdResit = true;
                    String code = data[1];
                    resitService.processThirdResitFailure(studentId, code);
                }
            } else if (data.length >= 5 && data[0].equals(studentId) && !data[4].equals("0") && !data[4].equals("1") && !data[4].equals("2") && !data[4].equals("3")) {
                foundFourthOrMore = true;
            }
        }

        if (foundFourthOrMore) {
            JOptionPane.showMessageDialog(null, "Student Has Already Failed 3 Resits. They Must Retake The Module As A Whole");
        }
        if (!hasResits) {
            JOptionPane.showMessageDialog(null, "Student Has No Resits");
        }
    }
}