package crs.Recovery;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ResitActionPlan {
    private String courseCode;
    private String courseName;
    private String component;
    private String[] CTPTplan = {"Gather notes and study materials","Study first major topic","Study next challenging topic","Practice mixed problems","Final review of summary sheets"};
    private String[] MCFEplan = {"Take practice exam on first half","Take practice exam on second half","Intensive review with flashcards","Final cumulative practice exam","Light review of key summaries"};
    private String[] Aplan = {"Understand requirements and begin research","Create detailed outline","Write first draft","Revise and finalize draft","Proofread and submit assignment"};

    private String getCourseName(String courseCode) {
        List<String> lines = FileService.readFile("course_information.txt");
        String courseName = "";
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",", -1);
            if (data[0].equals(courseCode)) {
                courseName = data[1];
            }
        }
        return courseName;
    }

    private ArrayList<String> gatherData(String studentID) {
        ArrayList<String> APOptions = new ArrayList<>();
        List<String> lines = FileService.readFile("Resit_Info.txt");
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",", -1);
            if (data[1].equals(studentID)) {
                courseCode = data[3];
                if (courseCode == null || courseCode.trim().isEmpty()) {
                    continue;
                }
                courseName = getCourseName(courseCode);
                component = data[4];
                APOptions.add(String.format("%s → %s → %s", courseCode, courseName, component));
            }
        }
        return APOptions;
    }

    public void populateCourseSelection(String studentID, JComboBox CourseSelection) {
        ArrayList<String> APOptions = gatherData(studentID);
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("Select an option");
        for (String option : APOptions) {
            model.addElement(option);
        }
        CourseSelection.setModel(model);
    }

    private String[] getDates(String date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
        LocalDate resitDate = LocalDate.parse(date, formatter);
        String minus10Days = resitDate.minusDays(10).toString();
        String minus7Days = resitDate.minusDays(7).toString();
        String minus5Days = resitDate.minusDays(5).toString();
        String minus3Days = resitDate.minusDays(3).toString();
        String minus1Day = resitDate.minusDays(1).toString();
        String[] Alldates = {minus10Days, minus7Days, minus5Days, minus3Days, minus1Day, date};
        return Alldates;
    }

    private String[] extractData(String selectedCourse) {
        String[] parts = selectedCourse.split(" → ");
        if (parts.length < 3) {
            return new String[0];
        }
        if (selectedCourse == null || !selectedCourse.contains(" → ")) {
            return new String[0];
        }
        String courseCode = parts[0];
        String SubmisionDate = "";
        String[] Alldates = new String[0];
        List<String> lines = FileService.readFile("course_information.txt");
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] data = line.split(",", -1);
            if (data[0].equals(courseCode)) {
                SubmisionDate = data[5];
                Alldates = getDates(SubmisionDate);
                break;
            }
        }
        return Alldates;
    }

    public void populateAP(String studentID, DefaultTableModel tableModel, String selectedCourse) {
        if (selectedCourse == null || selectedCourse.equals("Select an option") || selectedCourse.trim().isEmpty() || !selectedCourse.contains(" → ")) {
            tableModel.setRowCount(0);
            return;
        }

        tableModel.setRowCount(0);
        String[] parts = selectedCourse.split(" → ");
        if (parts.length < 3) {
            return;
        }
        String courseCode = parts[0];
        String component = parts[2];
        String[] Alldates = extractData(selectedCourse);
        if (Alldates == null || Alldates.length == 0) {
            return;
        }
        String[] Tasks = new String[0];
        switch (component) {
            case "Final Exam":{}
            case "Multiple Components": {
                Tasks = MCFEplan;
                break;
            }
            case "Practical Test":{}
            case "Class Test": {
                Tasks = CTPTplan;
                break;
            }
            case "Assignment": {
                Tasks = Aplan;
                break;
            }
        }
        for (int i = 0; i < 5 && i < Alldates.length && i < Tasks.length; i++) {
            tableModel.addRow(new Object[]{Alldates[i], Tasks[i], false});
        }
        if (Alldates.length > 5) {
            tableModel.addRow(new Object[]{Alldates[5], component + " Submission/Exam", false});
        }
    }

    public void APGeneration(String studentID, DefaultTableModel tableModel, String selectedCourse, JTable table,JPanel panel,JProgressBar progressbar) {
        boolean notEmpty = false;
        if (selectedCourse == null || selectedCourse.equals("Select an option") ||
                !selectedCourse.contains(" → ")) {
            return;
        }
        String[] parts = selectedCourse.split(" → ");
        if (parts.length < 3) {
            JOptionPane.showMessageDialog(null, "Invalid course format: " + selectedCourse);
            return;
        }
        String courseCode = selectedCourse.split(" → ")[0];
        String component = selectedCourse.split(" → ")[2];
        String[] Alldates = extractData(selectedCourse);
        String[] Tasks = new String[0];
        switch (component) {
            case "Final Exam":{}
            case "Multiple Components": {
                Tasks = MCFEplan;
                break;
            }
            case "Practical Test":{}
            case "Class Test": {
                Tasks = CTPTplan;
                break;
            }
            case "Assignment": {
                Tasks = Aplan;
                break;
            }
        }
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
            if (data[1].equals(studentID) && data[2].equals(courseCode) && data[3].equals(component)) {
                if (data[6].isEmpty()){
                    populateAP(studentID,tableModel,selectedCourse);
                    if (data[4].equals("Task1")) {
                        data[5]= Alldates[0]; data[6]= Tasks[0]; data[7]= "Not Started";
                    }else if (data[4].equals("Task2")) {
                        data[5]= Alldates[1]; data[6]= Tasks[1]; data[7]= "Not Started";
                    }else if (data[4].equals("Task3")) {
                        data[5]= Alldates[2]; data[6]= Tasks[2]; data[7]= "Not Started";
                    }else if (data[4].equals("Task4")) {
                        data[5]= Alldates[3]; data[6]= Tasks[3]; data[7]= "Not Started";
                    }else if (data[4].equals("Task5")) {
                        data[5]= Alldates[4]; data[6]= Tasks[4]; data[7]= "Not Started";
                    }
                } else {notEmpty = true;}
            }
            updatedLines2.add(String.join(",", data));
        }
        FileService.writeFile("Resit_Action_Plan.txt", updatedLines2);
        if (notEmpty) {loadActionPlan(studentID, courseCode, component, tableModel, table, panel, progressbar);}
    }
    public void loadActionPlan(String studentId, String courseCode, String component, DefaultTableModel model, JTable actionPlanTable, JPanel panel, JProgressBar progressBar) {
        model.setRowCount(0);
        List<String[]> tasks = new ArrayList<>();
        try {
            List<String> lines = FileService.readFile("Resit_Action_Plan.txt");
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",", -1);
                if (data.length >= 8 &&
                        data[1] != null && data[1].trim().equals(studentId) &&
                        data[2] != null && data[2].trim().equals(courseCode) &&
                        data[3] != null && data[3].trim().equals(component)) {  // Filter by component
                    tasks.add(data);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error reading action plan: " + ex.getMessage());
            ex.printStackTrace();
        }

        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No action plan found for " + component);
            return;
        }

        for (String[] task : tasks) {
            String dueDate = task[5];
            String taskDescription = task[6];
            boolean isCompleted = "Completed".equals(task[7]);
            model.addRow(new Object[]{dueDate, taskDescription, isCompleted});
        }
        actionPlanTable.setModel(model);
        actionPlanTable.setPreferredScrollableViewportSize(new Dimension(600, 350));
        actionPlanTable.setFillsViewportHeight(true);
        actionPlanTable.revalidate();
        actionPlanTable.repaint();
        if (actionPlanTable.getParent() != null) {
            actionPlanTable.getParent().revalidate();
            actionPlanTable.getParent().repaint();
        }
        panel.revalidate();
        panel.repaint();
        updateProgressBar(progressBar, model);
    }
    public void loadExistingActionPlan(String studentId, String courseCode,DefaultTableModel  model,JTable actionPlanTable,JPanel panel, JProgressBar progressBar) {
        model.setRowCount(0);
        List<String[]> tasks = getActionPlanTasksFromtxt(studentId, courseCode);
        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No action plan found for this course");
            String[] columnNames = {"Due Date", "Task", "Completed"};
            model.setColumnIdentifiers(columnNames);
            return;
        }
        for (String[] task : tasks) {
            String dueDate = task[5];
            String taskDescription = task[6];
            boolean isCompleted = "Completed".equals(task[7]);
            model.addRow(new Object[]{dueDate, taskDescription, isCompleted});
        }
        actionPlanTable.setModel(model);
        actionPlanTable.setPreferredScrollableViewportSize(new Dimension(600, 350));
        actionPlanTable.setFillsViewportHeight(true);
        actionPlanTable.revalidate();
        actionPlanTable.repaint();
        if (actionPlanTable.getParent() != null) {
            actionPlanTable.getParent().revalidate();
            actionPlanTable.getParent().repaint();
        }
        panel.revalidate();
        panel.repaint();
        updateProgressBar(progressBar,model);
    }

    public List<String[]> getActionPlanTasksFromtxt(String studentId, String courseCode) {
        List<String[]> tasks = new ArrayList<>();
        try {
            List<String> lines = FileService.readFile("Resit_Action_Plan.txt");
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",", -1);
                if (data.length >= 8 &&
                        data[1] != null && data[1].trim().equals(studentId) &&
                        data[2] != null && data[2].trim().equals(courseCode)) {
                    tasks.add(data);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error reading action plan: " + ex.getMessage());
            ex.printStackTrace();
        }
        return tasks;
    }

    public void updateTaskCompletion(String studentId, String courseCode, String taskDescription, boolean isCompleted) {
        try {
            List<String> lines = FileService.readFile("Resit_Action_Plan.txt");
            List<String> updatedLines = new ArrayList<>();
            if (!lines.isEmpty()) {
                updatedLines.add(lines.get(0));
            }
            boolean found = false;
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.trim().isEmpty()) {
                    updatedLines.add(line);
                    continue;
                }
                String[] data = line.split(",", -1);
                if (data.length >= 8 &&
                        data[1] != null && data[1].trim().equals(studentId) &&
                        data[2] != null && data[2].trim().equals(courseCode) &&
                        data[6] != null && data[6].trim().equals(taskDescription)) {
                    data[7] = isCompleted ? "Completed" : "Not Started";
                    found = true;
                }
                updatedLines.add(String.join(",", data));
            }
            if (found) {
                FileService.writeFile("Resit_Action_Plan.txt", updatedLines);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error updating task: " + ex.getMessage());
        }
    }

    public void updateProgressBar(JProgressBar progressBar,DefaultTableModel model) {
        int totalTasks = model.getRowCount();
        int completedTasks = 0;
        for (int i = 0; i < totalTasks; i++) {
            Boolean isCompleted = (Boolean) model.getValueAt(i, 2);
            if (isCompleted != null && isCompleted) {
                completedTasks++;
            }
        }
        int progressPercentage = (totalTasks == 0) ? 0 : (completedTasks * 100) / totalTasks;
        progressBar.setValue(progressPercentage);
    }

    public void loadCoursesWithActionPlans(String studentId, JComboBox Course2Enroll2) {
        Course2Enroll2.removeAllItems();
        Course2Enroll2.addItem("Select an option");
        try {
            List<String> lines = FileService.readFile("Resit_Action_Plan.txt");
            Set<String> uniqueCourses = new LinkedHashSet<>();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",", -1);
                if (data.length >= 3 && data[1] != null && data[1].trim().equals(studentId) && data[2] != null && !data[2].trim().isEmpty()) {
                    uniqueCourses.add(data[2].trim());
                }
            }
            for (String course : uniqueCourses) {
                Course2Enroll2.addItem(course);
            }
            if (uniqueCourses.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No action plans found for this student");
                Course2Enroll2.setEnabled(false);
            } else {
                Course2Enroll2.setEnabled(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error loading courses: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}