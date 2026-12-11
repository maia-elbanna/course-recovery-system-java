package crs.Recovery;

public class ResitTask {
    private String resitID;
    private String studentID;
    private String newCourseID;
    private String component;
    private String taskNumber;
    private String taskDate;
    private String taskDescription;

    public ResitTask(String[] fields) {
        if (fields.length >= 8) {
            this.resitID = fields[0];
            this.studentID = fields[1];
            this.newCourseID = fields[2];
            this.component = fields[3];
            this.taskNumber = fields[4];
            this.taskDate = fields[5];
            this.taskDescription = fields[6];
        }
    }

    public String getResitID() { return resitID; }
    public String getStudentID() { return studentID; }
    public String getNewCourseID() { return newCourseID; }
    public String getComponent() { return component; }
    public String getTaskNumber() { return taskNumber; }
    public String getTaskDescription() { return taskDescription; }
    public String getFormattedDate() {
        if (taskDate == null || taskDate.isEmpty() || !taskDate.contains("-")) {
            return "";
        }
        try {
            String[] parts = taskDate.split("-");
            if (parts.length == 3) {
                return String.format("%s-%s-%s", parts[2], parts[0].length() == 1 ? "0" + parts[0] : parts[0], parts[1].length() == 1 ? "0" + parts[1] : parts[1]);
            }
        } catch (Exception e) {
            return taskDate;
        }
        return taskDate;
    }
}