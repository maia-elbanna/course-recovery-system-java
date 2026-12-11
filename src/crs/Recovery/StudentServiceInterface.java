package crs.Recovery;

import java.util.List;

public interface StudentServiceInterface {
    Student loadStudent(String studentId);
    List<String> getFailedCourses(String studentId);
    boolean canResitCourse(String studentId, String courseCode);
    void processThirdResit(String studentId, String courseCode);
}