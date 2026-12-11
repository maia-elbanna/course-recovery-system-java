package crs.Eligibility;
import java.io.*;
import java.util.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class EligibilityCheckEnrolment {
    private List<Student> students;
    private List<CourseGrade> grades;
    private List<Course> courses;
    private static final DecimalFormat df = new DecimalFormat("0.00");
    private static final String ENROLLMENT_FILE = "enrollment_records.txt";

    public EligibilityCheckEnrolment() {
        this.students = new ArrayList<>();
        this.grades = new ArrayList<>();
        this.courses = new ArrayList<>();
        loadData();
        initializeEnrollmentFile();
    }

    // Initialize enrollment file with headers if it doesn't exist
    private void initializeEnrollmentFile() {
        File file = new File(ENROLLMENT_FILE);
        if (!file. exists()) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(ENROLLMENT_FILE))) {
                pw.println("EnrollmentID,StudentID,FirstName,LastName,EnrollmentDate,CGPA,FailedCourses,Status");
                pw.flush();
            } catch (IOException e) {
                System.err. println("Error initializing enrollment file: " + e.getMessage());
            }
        }
    }

    // Public method to reload CSV data from disk (clears existing lists then loads)
    public void reloadData() {
        students. clear();
        grades.clear();
        courses.clear();
        loadData();
    }

    // Data model classes
    public static class Student {
        private String studentId;
        private String firstName;
        private String lastName;
        private String major;
        private String year;
        private String email;
        private int failedCourses;

        public Student(String studentId, String firstName, String lastName,
                       String major, String year, String email, int failedCourses) {
            this.studentId = studentId;
            this.firstName = firstName;
            this.lastName = lastName;
            this.major = major;
            this.year = year;
            this.email = email;
            this.failedCourses = failedCourses;
        }

        // Getters and setters
        public String getStudentId() { return studentId; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getMajor() { return major; }
        public String getYear() { return year; }
        public String getEmail() { return email; }
        public int getFailedCourses() { return failedCourses; }
    }

    public static class CourseGrade {
        private String studentId;
        private String courseId;
        private String component;
        private String grade;
        private int resit;

        public CourseGrade(String studentId, String courseId, String component,
                           String grade, int resit) {
            this.studentId = studentId;
            this.courseId = courseId;
            this.component = component;
            this.grade = grade;
            this.resit = resit;
        }

        // Getters
        public String getStudentId() { return studentId; }
        public String getCourseId() { return courseId; }
        public String getComponent() { return component; }
        public String getGrade() { return grade; }
        public int getResit() { return resit; }
    }

    public static class Course {
        private String courseId;
        private String courseName;
        private int credits;

        public Course(String courseId, String courseName, int credits) {
            this.courseId = courseId;
            this.courseName = courseName;
            this. credits = credits;
        }

        // Getters
        public String getCourseId() { return courseId; }
        public String getCourseName() { return courseName; }
        public int getCredits() { return credits; }
    }

    public static class EligibilityResult {
        private Student student;
        private double cgpa;
        private int failedCourses;
        private boolean isEligible;
        private String reason;

        public EligibilityResult(Student student, double cgpa, int failedCourses,
                                 boolean isEligible, String reason) {
            this.student = student;
            this.cgpa = cgpa;
            this. failedCourses = failedCourses;
            this. isEligible = isEligible;
            this.reason = reason;
        }

        // Getters
        public Student getStudent() { return student; }
        public double getCgpa() { return cgpa; }
        public int getFailedCourses() { return failedCourses; }
        public boolean isEligible() { return isEligible; }
        public String getReason() { return reason; }
    }

    private void loadData() {
        loadStudents();
        loadCourses();
        loadGrades();
        // Debug summary so you can see on the console what was loaded
        System.out.println("Loaded data summary: students=" + students.size() + ", grades=" + grades.size() + ", courses=" + courses.size());
    }

    private void loadStudents() {
        try (BufferedReader br = new BufferedReader(new FileReader("student_information.txt"))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (firstLine) { firstLine = false; continue; }
                // split and trim each field
                String[] values = line.split(",");
                if (values.length >= 7) {
                    try {
                        int failedCourses = Integer.parseInt(values[6]. trim());
                        students.add(new Student(values[0]. trim(), values[1].trim(), values[2].trim(),
                                values[3].trim(), values[4].trim(), values[5].trim(), failedCourses));
                    } catch (NumberFormatException ex) {
                        // on parse error assume 0
                        students.add(new Student(values[0].trim(), safeGet(values,1), safeGet(values,2),
                                safeGet(values,3), safeGet(values,4), safeGet(values,5), 0));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading student data: " + e.getMessage());
        }
    }

    private void loadCourses() {
        try (BufferedReader br = new BufferedReader(new FileReader("course_information.txt"))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (firstLine) { firstLine = false; continue; }
                String[] values = line.split(",");
                if (values.length >= 3) {
                    try {
                        int credits = Integer.parseInt(values[2].trim());
                        courses.add(new Course(values[0].trim(), values[1].trim(), credits));
                    } catch (NumberFormatException ex) {
                        // If credits not parseable, treat as 0
                        courses. add(new Course(values[0].trim(), safeGet(values,1), 0));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading course data: " + e.getMessage());
        }
    }

    private void loadGrades() {
        try (BufferedReader br = new BufferedReader(new FileReader("Grades.txt"))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (line.trim(). isEmpty()) continue;
                if (firstLine) { firstLine = false; continue; }
                // handle BOM
                if (line.startsWith("\uFEFF")) line = line.substring(1);
                String[] values = line.split(",");
                if (values. length >= 5) {
                    String studentId = values[0].trim();
                    String courseId = values[1].trim();
                    String component = values[2]. trim();
                    String grade = values[3].trim();
                    int resit = 0;
                    try { resit = Integer.parseInt(values[4].trim()); } catch (Exception ignored) {}
                    grades.add(new CourseGrade(studentId, courseId, component, grade, resit));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading grades data: " + e.getMessage());
        }
    }

    private static String safeGet(String[] arr, int idx) {
        if (arr == null || idx < 0 || idx >= arr. length) return "";
        return arr[idx] == null ? "" : arr[idx]. trim();
    }

    // Calculate grade points based on grade
    private double getGradePoints(String grade) {
        if (grade == null) return 0.0;
        switch (grade. trim(). toUpperCase()) {
            case "A": return 4.0;
            case "A-": return 3.7;
            case "B+": return 3.3;
            case "B": return 3.0;
            case "B-": return 2.7;
            case "C+": return 2.3;
            case "C": return 2.0;
            case "C-": return 1.7;
            case "D+": return 1.3;
            case "D": return 1.0;
            case "F": return 0.0;
            default: return 0.0;
        }
    }

    // Check if a grade indicates failure
    private boolean isFailedGrade(String grade) {
        if (grade == null) return false;
        return grade.trim().equalsIgnoreCase("F");
    }

    // Compute per-course average grade points for a given student
    private Map<String, Double> computeCourseAverageGradePointsForStudent(String studentId) {
        Map<String, Double> courseSum = new HashMap<>();
        Map<String, Integer> courseCount = new HashMap<>();

        for (CourseGrade grade : grades) {
            if (grade.getStudentId().equals(studentId)) {
                String courseId = grade.getCourseId();
                double gp = getGradePoints(grade.getGrade());
                courseSum.put(courseId, courseSum.getOrDefault(courseId, 0.0) + gp);
                courseCount.put(courseId, courseCount.getOrDefault(courseId, 0) + 1);
            }
        }

        Map<String, Double> courseAverages = new HashMap<>();
        for (String courseId : courseSum.keySet()) {
            double avg = courseSum.get(courseId) / courseCount.get(courseId);
            courseAverages.put(courseId, avg);
        }

        return courseAverages;
    }

    // Calculate CGPA for a student using per-course averaged grade points (weighted by course credits)
    public double calculateCGPA(String studentId) {
        Map<String, Double> courseAverages = computeCourseAverageGradePointsForStudent(studentId);
        double totalGradePoints = 0.0;
        int totalCredits = 0;

        for (Map.Entry<String, Double> entry : courseAverages.entrySet()) {
            String courseId = entry.getKey();
            double avgGradePoint = entry.getValue();
            Course course = findCourse(courseId);

            if (course != null) {
                int credits = course.getCredits();
                totalGradePoints += avgGradePoint * credits;
                totalCredits += credits;
            }
        }

        return totalCredits > 0 ? totalGradePoints / totalCredits : 0.0;
    }

    // Return set of course IDs that are counted as failed for the student.
    public Set<String> getFailedCourseIds(String studentId) {
        Set<String> failedCourseIds = new HashSet<>();
        for (CourseGrade cg : grades) {
            if (! cg.getStudentId().equals(studentId)) continue;
            if (isFailedGrade(cg.getGrade())) {
                String cid = cg.getCourseId();
                if (cid != null && !cid.isEmpty()) failedCourseIds.add(cid. trim());
            }
        }
        return failedCourseIds;
    }

    // Return detailed list of failures (courseId -> list of failing components)
    public Map<String, List<String>> getFailedCourseDetails(String studentId) {
        Map<String, List<String>> details = new HashMap<>();
        for (CourseGrade cg : grades) {
            if (!cg.getStudentId().equals(studentId)) continue;
            if (isFailedGrade(cg.getGrade())) {
                String cid = cg.getCourseId();
                List<String> comps = details.getOrDefault(cid, new ArrayList<>());
                comps.add(cg.getComponent() + " (" + cg.getGrade() + ")");
                details. put(cid, comps);
            }
        }
        return details;
    }

    // Count failed courses for a student:
    // Now uses the FailedCourses value declared in the student_information.csv file
    public int countFailedCourses(String studentId) {
        Student s = findStudentById(studentId);
        if (s == null) return 0;
        return s.getFailedCourses();
    }

    private Course findCourse(String courseId) {
        if (courseId == null) return null;
        for (Course course : courses) {
            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }

    // Find student record by id
    private Student findStudentById(String studentId) {
        if (studentId == null) return null;
        for (Student s : students) {
            if (s.getStudentId().equals(studentId)) return s;
        }
        return null;
    }

    // Check eligibility for all students
    public List<EligibilityResult> checkAllStudentsEligibility() {
        List<EligibilityResult> results = new ArrayList<>();

        for (Student student : students) {
            double cgpa = calculateCGPA(student.getStudentId());
            int failedCourses = countFailedCourses(student. getStudentId());

            boolean isEligible = true;
            String reason = "Eligible for progression";

            // NOTE: you asked that 3 or more failed courses should be flagged; enforce >= 3 here.
            if (cgpa < 2.0) {
                isEligible = false;
                reason = "CGPA below 2.0";
            } else if (failedCourses >= 3) {
                isEligible = false;
                reason = (failedCourses == 1) ? "1 failed course" : failedCourses + " failed courses";
            }

            results. add(new EligibilityResult(student, cgpa, failedCourses, isEligible, reason));
        }

        return results;
    }

    // Get students who are NOT eligible
    public List<EligibilityResult> getNonEligibleStudents() {
        List<EligibilityResult> allResults = checkAllStudentsEligibility();
        List<EligibilityResult> nonEligible = new ArrayList<>();

        for (EligibilityResult result : allResults) {
            if (!result.isEligible()) {
                nonEligible. add(result);
            }
        }

        return nonEligible;
    }

    // Record enrollment to file
    private void recordEnrollment(Student student, double cgpa, int failedCourses) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ENROLLMENT_FILE, true))) {
            // Generate enrollment ID (timestamp-based)
            String enrollmentId = "ENR" + System.currentTimeMillis();

            // Get current date and time
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter. ofPattern("yyyy-MM-dd HH:mm:ss");
            String enrollmentDate = now.format(formatter);

            // Write enrollment record
            pw.println(enrollmentId + "," + student.getStudentId() + "," +
                    student.getFirstName() + "," + student.getLastName() + "," +
                    enrollmentDate + "," + df.format(cgpa) + "," + failedCourses + ",Enrolled");
            pw.flush();

            System.out.println("Enrollment record saved for student " + student.getStudentId());
        } catch (IOException e) {
            System.err.println("Error writing enrollment record: " + e.getMessage());
        }
    }

    // Update student year in the student_information.txt file
    private void updateStudentYear(String studentId) {
        try {
            // Read all lines from the file
            List<String> lines = new ArrayList<>();
            try (BufferedReader br = new BufferedReader(new FileReader("student_information.txt"))) {
                String line;
                while ((line = br.readLine()) != null) {
                    lines.add(line);
                }
            }

            // Update the specific student's year
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.trim().isEmpty() || i == 0) continue; // Skip empty lines and header

                String[] values = line.split(",");
                if (values.length >= 5 && values[0].trim().equals(studentId)) {
                    String currentYear = values[4].trim();
                    String newYear = getNextYear(currentYear);
                    values[4] = newYear;
                    lines.set(i, String.join(",", values));
                    break;
                }
            }

            // Write back to file
            try (PrintWriter pw = new PrintWriter(new FileWriter("student_information.txt"))) {
                for (String line : lines) {
                    pw.println(line);
                }
            }

            System.out.println("Updated year for student " + studentId);
        } catch (IOException e) {
            System.err.println("Error updating student year: " + e.getMessage());
        }
    }

    // Helper method to get the next year
    private String getNextYear(String currentYear) {
        if (currentYear == null) return currentYear;
        
        String year = currentYear.trim();
        
        // Handle numeric years (1, 2, 3, 4)
        if (year.matches("\\d+")) {
            int yearNum = Integer.parseInt(year);
            if (yearNum < 4) {
                return String.valueOf(yearNum + 1);
            }
            return year; // Already at max
        }
        
        // Handle "Year X" format
        if (year.toLowerCase().startsWith("year ")) {
            String numPart = year.substring(5).trim();
            if (numPart.matches("\\d+")) {
                int yearNum = Integer.parseInt(numPart);
                if (yearNum < 4) {
                    return "Year " + (yearNum + 1);
                }
            }
            return year;
        }
        
        // Handle named years
        switch (year.toLowerCase()) {
            case "freshman":
                return "Sophomore";
            case "sophomore":
                return "Junior";
            case "junior":
                return "Senior";
            case "senior":
                return "Senior"; // Already at max
            default:
                return year;
        }
    }

    // Enroll eligible student (now updates enrollment records file AND student year)
    public boolean enrollStudent(String studentId) {
        EligibilityResult result = getStudentEligibility(studentId);

        if (result != null && result.isEligible()) {
            // Do not allow enrollment if already at final year (Year 4 / 4 / Senior)
            String currentYear = result.getStudent().getYear();
            String nextYear = getNextYear(currentYear);
            if (nextYear != null && nextYear.equals(currentYear)) {
                System.out.println("Enrollment blocked: Student " + studentId + " is already in the final year (" + currentYear + ")");
                return false;
            }

            // Record the enrollment to file
            recordEnrollment(result.getStudent(), result.getCgpa(), result.getFailedCourses());
            // Update the student's year in student_information.txt
            updateStudentYear(studentId);
            System.out.println("Student " + studentId + " successfully enrolled for next level");
            return true;
        } else {
            System.out.println("Student " + studentId + " is not eligible for enrollment");
            return false;
        }
    }

    EligibilityResult getStudentEligibility(String studentId) {
        List<EligibilityResult> allResults = checkAllStudentsEligibility();

        for (EligibilityResult result : allResults) {
            if (result.getStudent().getStudentId().equals(studentId)) {
                return result;
            }
        }
        return null;
    }

    // Audit: write a simple text file listing students with their failed courses and counts
    public void generateFailedCoursesAudit(String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (Student s : students) {
                Set<String> failedIds = getFailedCourseIds(s.getStudentId());
                if (!failedIds.isEmpty()) {
                    pw.println("Student: " + s.getStudentId() + " - " + s.getFirstName() + " " + s.getLastName()
                            + " | Failed courses: " + failedIds.size());
                    Map<String, List<String>> details = getFailedCourseDetails(s.getStudentId());
                    for (Map.Entry<String, List<String>> e : details.entrySet()) {
                        pw.println("  " + e.getKey() + " -> " + String.join(", ", e.getValue()));
                    }
                    pw.println();
                }
            }
            System.out.println("Failed-courses audit written to: " + filename);
        } catch (IOException e) {
            System.err.println("Error writing audit file: " + e.getMessage());
        }
    }

    // Generate eligibility report
    public String generateEligibilityReport() {
        StringBuilder report = new StringBuilder();
        List<EligibilityResult> results = checkAllStudentsEligibility();

        report.append("ELIGIBILITY CHECK REPORT\n");
        report.append("=======================\n\n");

        report.append(String.format("%-10s %-15s %-15s %-8s %-8s %-10s %-30s\n",
                "StudentID", "First Name", "Last Name", "CGPA", "Failed", "Eligible", "Reason"));
        report.append(String.format("%-10s %-15s %-15s %-8s %-8s %-10s %-30s\n",
                "---------", "----------", "---------", "----", "------", "--------", "------"));

        for (EligibilityResult result : results) {
            Student student = result.getStudent();
            report.append(String.format("%-10s %-15s %-15s %-8s %-8d %-10s %-30s\n",
                    student. getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    df.format(result.getCgpa()),
                    result.getFailedCourses(),
                    result. isEligible() ? "Yes" : "No",
                    result.getReason()));
        }

        return report.toString();
    }
}