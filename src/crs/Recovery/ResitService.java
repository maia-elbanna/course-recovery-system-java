package crs.Recovery;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ResitService extends BaseBackend {

    public ResitService() {
        super("");
    }
    public void processThirdResitFailure(String studentId, String courseCode) {
        JOptionPane.showMessageDialog(null, "The Student Has To Resit All the Modules' Components Since Its Their 3rd Resit ");
        try {
            List<String> lines = FileService.readFile("Grades.txt");
            List<String> updatedLines = new ArrayList<>();
            List<String> NewResit = new ArrayList<>();
            List<String> ResitNum = new ArrayList<>();
            if (!lines.isEmpty()) {
                updatedLines.add(lines.get(0));
            }
            for (int j = 1; j < lines.size(); j++) {
                String line2 = lines.get(j);
                String[] data2 = line2.split(",");
                if (data2.length >= 5 && data2[0].equals(studentId) && data2[1].equals(courseCode) && !data2[3].equals("F") && !data2[3].equals("D")) {
                    NewResit.add(data2[2]);
                    data2[3] = "F";
                    int resit = Integer.parseInt(data2[4]);
                    resit++;
                    ResitNum.add(String.valueOf(resit));
                    data2[4] = String.valueOf(resit);
                    line2 = String.join(",", data2);
                }
                updatedLines.add(line2);
            }
            try {
                Files.write(Paths.get("Grades.txt"), updatedLines);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            //---------------------------------------------------------------------------------------------------
            try {
                List<String> resitLines = new ArrayList<>();
                if (Files.exists(Paths.get("Resit_Info.txt"))) {
                    resitLines = Files.readAllLines(Paths.get("Resit_Info.txt"));
                } else {
                    resitLines.add("ResitID,StudentID,OriginalCourse,ResitCourse,Component,Status,Attempt,Date,ScheduleStatus,NewGrade");
                }
                List<String> updatedResitLines = new ArrayList<>();
                if (!resitLines.isEmpty()) {
                    updatedResitLines.add(resitLines.get(0));
                }
                String resitId = "";
                boolean foundResitRecord = false;
                for (int j = 1; j < resitLines.size(); j++) {
                    String line2 = resitLines.get(j);
                    String[] data2 = line2.split(",", -1);
                    if (data2.length >= 3 && data2[1] != null && data2[1].equals(studentId) && data2[2] != null && data2[2].equals(courseCode)) {
                        resitId = data2[0];
                        if (data2.length > 4) {
                            data2[4] = "Multiple Components";
                        }
                        foundResitRecord = true;
                    }
                    updatedResitLines.add(String.join(",", data2));
                }
                Files.write(Paths.get("Resit_Info.txt"), updatedResitLines);

                // --------------------------------------------------------------------------
                List<String> actionLines = new ArrayList<>();
                if (Files.exists(Paths.get("Resit_Action_Plan.txt"))) {
                    actionLines = Files.readAllLines(Paths.get("Resit_Action_Plan.txt"));
                } else {
                    actionLines.add("ResitID,StudentID,NewCourseID,Component,TaskNumber,TaskDate,TaskDescription,CompletionStatus");
                }
                List<String> updatedActionLines = new ArrayList<>();
                if (!actionLines.isEmpty()) {
                    updatedActionLines.add(actionLines.get(0));
                }
                for (int j = 1; j < actionLines.size(); j++) {
                    String line2 = actionLines.get(j);
                    String[] data2 = line2.split(",", -1);
                    if (data2.length >= 3 && data2[1] != null && data2[1].equals(studentId) && data2[0] != null && data2[0].equals(resitId)) {
                        if (data2.length > 4) {
                            data2[3] = "Multiple Components";
                        }
                    }
                    updatedActionLines.add(String.join(",", data2));
                }
                Files.write(Paths.get("Resit_Action_Plan.txt"), updatedActionLines);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Error processing third resit failure: " + e.getMessage());
            }
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public void checkStudentResitStatus(String studentId) {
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
                    processThirdResitFailure(studentId, code);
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

    @Override
    public void initializePanel(JPanel panel) {

    }

    @Override
    public void refreshData() {

    }

    @Override
    public void cleanup() {

    }
}