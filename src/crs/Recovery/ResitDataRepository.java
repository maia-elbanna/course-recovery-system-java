package crs.Recovery;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ResitDataRepository {
    private static final String DEFAULT_DATA_FILE = "Resit_Action_Plan.txt";
    private String dataFilePath;

    public ResitDataRepository() {
        this.dataFilePath = DEFAULT_DATA_FILE;
    }

    public List<ResitTask> loadAllTasks() throws IOException {
        List<ResitTask> tasks = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(dataFilePath))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                String[] fields = line.split(",", -1);
                if (fields.length >= 8) {
                    ResitTask task = new ResitTask(fields);
                    tasks.add(task);
                }
            }
        }
        return tasks;
    }

    public List<ResitTask> loadTasksByStudent(String studentID) throws IOException {
        List<ResitTask> allTasks = loadAllTasks();
        List<ResitTask> studentTasks = new ArrayList<>();
        for (ResitTask task : allTasks) {
            if (studentID.equals(task.getStudentID())) {
                studentTasks.add(task);
            }
        }
        return studentTasks;
    }
}