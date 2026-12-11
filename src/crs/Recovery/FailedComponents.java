package crs.Recovery;

import javax.swing.*;
import javax.swing.text.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;


public class FailedComponents {
    private ArrayList<String> courseCodes;
    private ArrayList<String> courseNames;
    private ArrayList<String> courseCredits;
    private ArrayList<String> courseDates;
    private ArrayList <String> PossibleCodes;
    private ArrayList <String> component;

    public FailedComponents() {
        courseCodes = new ArrayList<>();
        courseNames = new ArrayList<>();
        courseCredits = new ArrayList<>();
        courseDates = new ArrayList<>();
        PossibleCodes = new ArrayList<>();
        component = new ArrayList<>();
    }
    public void OutputFailedComponents(String studentID, JTextPane ComponentGrades){
        ComponentGrades.setText("");
        courseCodes.clear();
        component.clear();
        List<String> lines = FileService.readFile("Grades.txt");
        StyledDocument doc = ComponentGrades.getStyledDocument();
        Style defaultStyle = doc.addStyle("default", null);
        StyleConstants.setFontFamily(defaultStyle, "serif");
        StyleConstants.setFontSize(defaultStyle, 14);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",", -1);
            if (data[0].equals(studentID) && (data[3].equals("D") ||  data[3].equals("F"))) {
                courseCodes.add(data[1]);
                component.add(data[2]);
                try {
                    doc.insertString(doc.getLength(), "\n Student ID: "+ data[0], defaultStyle);
                    doc.insertString(doc.getLength(),"\n Course ID: "+ data[1], defaultStyle);
                } catch (BadLocationException e) {
                    throw new RuntimeException(e);
                }
                ComponentGrades.setText(ComponentGrades.getText() + "\n Component: "+ data[2]);
                ComponentGrades.setText(ComponentGrades.getText() + "\n Grade: "+ data[3]+ "\n");
            }
        }
    }
    public ArrayList<String> getCourseCodes(){return  courseCodes;}

    public ArrayList<String> getCourseNames() {
        courseNames.clear();
        ArrayList<String> courseCodes = getCourseCodes();
        for(String courseCode : courseCodes) {
            List<String> lines = FileService.readFile("course_information.txt");
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                String[] data = line.split(",", -1);
                if (courseCode.equals(data[0])) {
                    courseNames.add(data[1]);
                }
            }
        }
        courseNames.add("end");
        return courseNames;}

    public ArrayList<String> getCourseCredits() {
        courseCredits.clear();
        ArrayList<String> courseCodes = getCourseCodes();
        for(String courseCode : courseCodes) {
            List<String> lines = FileService.readFile("course_information.txt");
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                String[] data = line.split(",", -1);
                if (courseCode.equals(data[0])) {
                    courseCredits.add(data[2]);
                }
            }
        }
        return courseCredits;}

    public void OutputPossibleCodes(JTextPane CourseOptions, String courseName, String courseCredit) {
        courseDates.clear();
        PossibleCodes.clear();
        List<String> lines = FileService.readFile("course_information.txt");
        StyledDocument doc2 = CourseOptions.getStyledDocument();
        Style defaultStyle = doc2.addStyle("default", null);
        StyleConstants.setFontFamily(defaultStyle, "serif");
        StyleConstants.setFontSize(defaultStyle, 14);
        CourseOptions.setText("===Available Recovery Options===");
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",", -1);
            if (data[1].equals(courseName) && data[2].equals(courseCredit)) {
                try {
                    doc2.insertString(doc2.getLength(), "\n Course ID: "+ data[0], defaultStyle);
                    doc2.insertString(doc2.getLength(),"\n Instructor: "+ data[4], defaultStyle);
                } catch (BadLocationException e) {
                    throw new RuntimeException(e);
                }
                CourseOptions.setText(CourseOptions.getText() + "\n Intake: "+ data[3]);
                CourseOptions.setText(CourseOptions.getText() + "\n Examination Date: "+ data[5]+ "\n");
                courseDates.add(data[5]);
                PossibleCodes.add(data[0]);
            }
        }
    }

    public ArrayList<String> getCourseDates() {return courseDates;}

    public ArrayList<String> getPossibleCodes() {return PossibleCodes;}

    public ArrayList<String> getComponent() {return component;}

    public int findClosestDate() {
        List<String> dates = courseDates;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
        LocalDate today = LocalDate.now();
        int closestIndex = -1;
        long minDiff = Long.MAX_VALUE;
        for (int i = 0; i < dates.size(); i++) {
            try {
                LocalDate date = LocalDate.parse(dates.get(i).trim(), formatter);
                long diff = Math.abs(ChronoUnit.DAYS.between(today, date));
                if (diff < minDiff) {
                    minDiff = diff;
                    closestIndex = i;
                }
            } catch (Exception e) {}
        }
        return closestIndex;
    }
}
