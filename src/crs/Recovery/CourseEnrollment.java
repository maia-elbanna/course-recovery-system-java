package crs.Recovery;

import javax.swing.*;
import java.util.ArrayList;

public class CourseEnrollment {
    private FailedComponents failedComponents;
    private String oldCourse;
    private String component;

    public CourseEnrollment(FailedComponents failedComponents) {
        this.failedComponents = failedComponents;
    }

    public void ResitCodesProcess(int index, JLabel lbl12, JTextPane CourseOptions, JLabel lbl14, JComboBox Course2enroll) {
        ArrayList<String> courseNames = failedComponents.getCourseNames();
        ArrayList<String> courseCredits = failedComponents.getCourseCredits();
        if (courseNames.isEmpty() || courseCredits.isEmpty() ) {
            lbl12.setText("No courses available");
            CourseOptions.setText("No recovery options found");
            lbl14.setText("");
            return;
        }
        String courseName = courseNames.get(index);
        String courseCredit = courseCredits.get(index);
        failedComponents.OutputPossibleCodes(CourseOptions,  courseName,  courseCredit);
        lbl12.setText(courseName);
        int DateIndex = failedComponents.findClosestDate();
        lbl14.setText(failedComponents.getPossibleCodes().get(DateIndex) + " (" + failedComponents.getCourseDates().get(DateIndex) + ")");
        populateCourse2Enroll(Course2enroll);
        this.oldCourse = failedComponents.getCourseCodes().get(index);
        this.component = failedComponents.getComponent().get(index);
    }

    public void populateCourse2Enroll(JComboBox Course2enroll) {
        Course2enroll.removeAllItems();
        Course2enroll.addItem("Select an Option");
        for (String PossibleCode : failedComponents.getPossibleCodes()) {
            Course2enroll.addItem(PossibleCode);
        }
    }

    public String getComponent(){return component;}

    public String getOldCourse() {return oldCourse;}

}