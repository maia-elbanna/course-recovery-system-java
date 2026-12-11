package crs.Academic;

public class Course {
    private String code;
    private String title;
    private int creditHours;
    private String grade;
    private String gradePoint;

    public Course(String code, String title, int creditHours, String grade, String gradePoint) {
        this.code = code;
        this.title = title;
        this.creditHours = creditHours;
        this.grade = grade;
        this.gradePoint = gradePoint;
    }

    // getters
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCreditHours() { return creditHours; }
    public String getGrade() { return grade; }
    public String getGradePoint() { return gradePoint; }
}
