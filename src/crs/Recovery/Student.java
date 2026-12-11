package crs.Recovery;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Student
{
    private String studentId;
    private String name;
    private ArrayList<String> failedCourseIds;
    private ArrayList<String> failedComponents;
    private ArrayList<String> failedGrades;

    public Student(String studentId)
    {
        this.studentId = studentId;
        this.name = "Unknown";
        this.failedCourseIds = new ArrayList<>();
        this.failedComponents = new ArrayList<>();
        this.failedGrades = new ArrayList<>();
    }

        public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentId() { return this.studentId; }
    public void setName(String name) { this.name = name; }
    public ArrayList<String> getFailedCourseIds() { return failedCourseIds; }
    public ArrayList<String> getFailedComponents() { return failedComponents; }
    public ArrayList<String> getFailedGrades() { return failedGrades; }

    public boolean isValidStudent()
    {
        return this.studentId != null && !this.studentId.trim().isEmpty();
    }
    public void addFailedCourse(String courseId, String component, String grade) {
        this.failedCourseIds.add(courseId);
        this.failedComponents.add(component);
        this.failedGrades.add(grade);
    }

    public boolean hasFailedCourses() {
        return !failedCourseIds.isEmpty();
    }

    public List<String> getUniqueFailedCourses() {
        return failedCourseIds.stream().distinct().toList();
    }

    public String getComponentForCourse(String courseId) {
        for (int i = 0; i < failedCourseIds.size(); i++) {
            if (failedCourseIds.get(i).equals(courseId)) {
                return failedComponents.get(i);
            }
        }
        return "Final Exam";
    }

    public boolean loadFailedCourses()  {
        if (!isValidStudent()) {
            return false;
        }
        failedCourseIds.clear();
        failedComponents.clear();
        failedGrades.clear();
        List<String> lines = null;
        try {
            lines = Files.readAllLines(Paths.get("Resit_Info.txt"));
        } catch (IOException ex) {
            return false;
        }
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",");
            if (data.length >= 6 && data[1].equals(this.studentId) && (data[5].equals("D") || data[5].equals("F"))) {
                String courseID = data[3];
                String component = data[4];
                String grade = data[5];
                failedCourseIds.add(courseID);
                failedComponents.add(component);
                failedGrades.add(grade);
            }
        }
        return !failedCourseIds.isEmpty();
    }
    @Override
    public String toString() {
        return "Student{id='" + studentId + "', name='" + name + "', failedCourses=" + failedCourseIds.size() + "}";
    }

    public boolean hasFailedCourse(String courseCode) {
        return failedCourseIds.contains(courseCode);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Student student = (Student) obj;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}