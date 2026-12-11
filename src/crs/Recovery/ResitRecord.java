package crs.Recovery;

import java.time.LocalDate;

public class ResitRecord {
    private String resitId;
    private String studentId;
    private String originalCourse;
    private String resitCourse;
    private String component;
    private String status;
    private int attempt;
    private LocalDate date;
    private String scheduleStatus;
    private String newgrade;

    public ResitRecord(String resitId, String studentId, String originalCourse, String resitCourse, String component, int attempt) {
        this.resitId = resitId;
        this.studentId = studentId;
        this.originalCourse = originalCourse;
        this.resitCourse = resitCourse;
        this.component = component;
        this.attempt = attempt;
        this.status = "Pending";
        this.date = LocalDate.now();
        this.scheduleStatus = "Scheduled";
        this.newgrade = "";
    }
    public String getStudentId() { return studentId; }
    public String getComponent() { return component; }
    public String getStatus() { return status; }
    public LocalDate getDate() { return date; }
    public void setStatus(String status) { this.status = status; }
}