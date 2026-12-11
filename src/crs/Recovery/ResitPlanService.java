package crs.Recovery;

import java.io.IOException;
import java.util.*;

public class ResitPlanService {
    private ResitDataRepository dataRepository;

    public ResitPlanService() {
        this.dataRepository = new ResitDataRepository();
    }

    public List<ResitComponentPlan> createResitPlansForStudent(String studentID) throws IOException {
        List<ResitTask> studentTasks = dataRepository.loadTasksByStudent(studentID);
        if (studentTasks.isEmpty()) {
            throw new IOException("Student " + studentID + " has no resit tasks.");
        }
        List<ResitTask> validTasks = new ArrayList<>();
        List<String> emptyCourseTasks = new ArrayList<>();
        for (ResitTask task : studentTasks) {
            if (task.getNewCourseID() == null || task.getNewCourseID().trim().isEmpty()) {
                emptyCourseTasks.add(task.getComponent());
            } else {
                validTasks.add(task);
            }
        }
        if (!emptyCourseTasks.isEmpty()) {
            System.out.println("Warning: Skipping " + emptyCourseTasks.size() +
                    " tasks with empty course IDs for student " + studentID +
                    ": " + String.join(", ", emptyCourseTasks));
        }
        if (validTasks.isEmpty()) {
            throw new IOException("Student " + studentID + " has no valid resit tasks with course IDs.");
        }
        return groupTasksByResitComponent(validTasks);
    }

    private List<ResitComponentPlan> groupTasksByResitComponent(List<ResitTask> tasks) {
        Map<String, ResitComponentPlan> planMap = new LinkedHashMap<>();
        for (ResitTask task : tasks) {
            String key = task.getResitID() + "-" + task.getComponent();
            if (!planMap.containsKey(key)) {
                ResitComponentPlan plan = new ResitComponentPlan(
                        task.getResitID(),
                        task.getStudentID(),
                        task.getNewCourseID(),
                        task.getComponent()
                );
                planMap.put(key, plan);
            }
            planMap.get(key).addTask(task);
        }
        List<ResitComponentPlan> plans = new ArrayList<>(planMap.values());
        plans.sort(Comparator.comparing(ResitComponentPlan::getResitID));
        return plans;
    }
}