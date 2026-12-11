package crs.Academic;

import java.util.ArrayList;
import java.util.List;
import crs.Eligibility.*;


public class Student {
    private String studentId;
    private String name;
    private String year;
    private String program;
    private List<Course> courses;

    public Student(String studentId, String name, String year, String program) {
        this.studentId = studentId;
        this.name = name;
        this.year = year;
        this.program = program;
        this.courses = new ArrayList<>();
    }

    public void addCourse(Course course) {
        this.courses.add(course);
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getYear() { return year; }
    public String getProgram() { return program; }
    public List<Course> getCourses() { return courses; }
}