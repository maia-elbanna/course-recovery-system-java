package crs.Recovery;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ResitComponentPlan {
    private String resitID;
    private String studentID;
    private String newCourseID;
    private String component;
    private List<ResitTask> tasks;

    public ResitComponentPlan(String resitID, String studentID, String newCourseID, String component) {
        this.resitID = resitID;
        this.studentID = studentID;
        this.newCourseID = newCourseID;
        this.component = component;
        this.tasks = new ArrayList<>();
    }

    public List<ResitTask> getSortedTasks() {
        List<ResitTask> sorted = new ArrayList<>(tasks);
        sorted.sort(Comparator.comparing(ResitTask::getFormattedDate));
        return sorted;
    }

    public void addTask(ResitTask task) {
        tasks.add(task);
    }

    public String getDisplayName() {
        return String.format("Resit %s - %s", resitID, component);
    }

    public String getResitID() { return resitID; }
    public String getNewCourseID() { return newCourseID; }
    public String getComponent() { return component; }


}