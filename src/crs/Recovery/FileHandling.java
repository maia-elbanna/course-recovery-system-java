package crs.Recovery;

import java.util.ArrayList;
import java.util.List;

public class FileHandling {
    private FailedComponents failedComponents;
    public FileHandling(FailedComponents failedComponents) {
        this.failedComponents = failedComponents;
    }

    public void addNewResitCode(String NewCode,String studentID,int index){
        String ResitCode = "";
        String oldCourse = failedComponents.getCourseCodes().get(index);
        List<String> lines = FileService.readFile("Resit_Info.txt");
        List<String> updatedLines = new ArrayList<>();
        if (!lines.isEmpty()) {
            updatedLines.add(lines.get(0));
        } else {
            updatedLines.add("RESITID,STUDENTID,oldcourseid,newcourseid,component,grade,resitattempt,date,completionstatus,newgrade");
        }
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",", -1);
            if (data[1].equals(studentID) && data[2].equals(oldCourse)) {
                data[3]= NewCode;
                ResitCode = data[0];
            }
            updatedLines.add(String.join(",", data));
        }
        FileService.writeFile("Resit_Info.txt", updatedLines);

        List<String> lines2 = FileService.readFile("Resit_Action_Plan.txt");
        List<String> updatedLines2 = new ArrayList<>();
        if (!lines2.isEmpty()) {
            updatedLines2.add(lines2.get(0));
        } else {
            updatedLines2.add("ResitID,StudentID,NewCourseID,Component,TaskNumber,TaskDate,TaskDescription,CompletionStatus");
        }
        for (int i = 1; i < lines2.size(); i++) {
            String line = lines2.get(i);
            String[] data = line.split(",", -1);
            if (data[0].equals(ResitCode)) {
                data[2]= NewCode;
            }
            updatedLines2.add(String.join(",", data));
        }
        FileService.writeFile("Resit_Action_Plan.txt", updatedLines2);
    }

    public void clear(String studentID){
        List<String> lines = FileService.readFile("Resit_Info.txt");
        List<String> updatedLines = new ArrayList<>();
        if (!lines.isEmpty()) {
            updatedLines.add(lines.get(0));
        } else {
            updatedLines.add("RESITID,STUDENTID,oldcourseid,newcourseid,component,grade,resitattempt,date,completionstatus,newgrade");
        }
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",", -1);
            if (data[1].equals(studentID)) {
                data[3]= "";
            }
            updatedLines.add(String.join(",", data));
        }
        FileService.writeFile("Resit_Info.txt", updatedLines);

        List<String> lines2 = FileService.readFile("Resit_Action_Plan.txt");
        List<String> updatedLines2 = new ArrayList<>();
        if (!lines2.isEmpty()) {
            updatedLines2.add(lines2.get(0));
        } else {
            updatedLines2.add("ResitID,StudentID,NewCourseID,Component,TaskNumber,TaskDate,TaskDescription,CompletionStatus");
        }
        for (int i = 1; i < lines2.size(); i++) {
            String line = lines2.get(i);
            String[] data = line.split(",", -1);
            if (data[1].equals(studentID)) {
                data[2]= "";
                data[5]= "";
                data[6]= "";
                data[7]= "";
            }
            updatedLines2.add(String.join(",", data));
        }
        FileService.writeFile("Resit_Action_Plan.txt", updatedLines2);
    }
}
