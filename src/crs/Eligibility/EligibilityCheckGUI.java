package crs.Eligibility;

import crs.usermanagement.AdminDashboard;
import crs.usermanagement.User;
import crs.usermanagement.UserManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt. event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java. io.IOException;
import java.util.List;
import javax.swing.table.DefaultTableModel;




public class EligibilityCheckGUI extends JFrame {
    private EligibilityCheckEnrolment eligibilityCheck;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JTextArea reportArea;
    private User adminUser;
    private crs.usermanagement.UserManager userManager;
    private String role;


    private static final Color BG_COLOR = Color.decode("#90d5ff");
    private static final Font SERIF_FONT_PLAIN = new Font("Serif", Font.PLAIN, 14);
    private static final Font SERIF_FONT_BOLD = new Font("Serif", Font.BOLD, 18);

    public EligibilityCheckGUI(User adminUser, UserManager userManager,String role) {
        this.adminUser = adminUser;
        this.userManager = userManager;
        this.role = role;
        this.eligibilityCheck = new EligibilityCheckEnrolment();
        applyGlobalStyles();
        initializeGUI();
        setVisible(true);
    }


    private void applyGlobalStyles() {
        UIManager.put("Label.font", SERIF_FONT_PLAIN);
        UIManager.put("Button.font", SERIF_FONT_PLAIN);
        UIManager.put("TextField.font", SERIF_FONT_PLAIN);
        UIManager.put("TextArea.font", SERIF_FONT_PLAIN);
        UIManager.put("Table.font", SERIF_FONT_PLAIN);
        UIManager.put("TableHeader.font", SERIF_FONT_PLAIN);
        UIManager.put("TabbedPane.font", SERIF_FONT_PLAIN);
        UIManager.put("OptionPane.messageFont", SERIF_FONT_PLAIN);
        UIManager. put("OptionPane.buttonFont", SERIF_FONT_PLAIN);
    }

    private void initializeGUI() {
        setTitle("Course Recovery System - Eligibility Check and Enrolment");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);


        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(BG_COLOR);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);

        JButton backButton = new JButton("<< Back");
        backButton.setPreferredSize(new Dimension(100, 30));
        backButton.addActionListener(e -> {
            this.dispose();
            if ("admin".equals(role)) {
                new AdminDashboard(adminUser, userManager);
            } else if ("officer".equals(role)) {
                new crs.usermanagement.OfficerView(adminUser, userManager);
            }
        });

        JLabel titleLabel = new JLabel("Eligibility Check and Enrolment", JLabel.CENTER);
        titleLabel.setFont(SERIF_FONT_BOLD);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(BG_COLOR);

        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(SERIF_FONT_PLAIN);

        tabbedPane.addTab("Non-Eligible Students", createNonEligiblePanel());
        tabbedPane.addTab("All Students", createAllStudentsPanel());
        tabbedPane.addTab("Manual Enrollment", createEnrollmentPanel());
        tabbedPane.addTab("Reports", createReportsPanel());
        tabbedPane.addTab("Enrollment Records", createEnrollmentRecordsPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }


    private JPanel createNonEligiblePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);


        JButton refreshButton = new JButton("Refresh Non-Eligible Students");
        refreshButton.setFont(SERIF_FONT_PLAIN);
        refreshButton. addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Reload from disk before showing
                eligibilityCheck.reloadData();
                loadNonEligibleStudents();
            }
        });

        // Table for non-eligible students
        String[] columnNames = {"Student ID", "First Name", "Last Name", "Major", "Year",
                "CGPA", "Failed Courses", "Reason"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultsTable = new JTable(tableModel);


        resultsTable.setFont(SERIF_FONT_PLAIN);
        resultsTable. setBackground(Color.WHITE);
        resultsTable.setForeground(Color.BLACK);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.getTableHeader().setFont(SERIF_FONT_PLAIN);

        JScrollPane scrollPane = new JScrollPane(resultsTable);

        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(refreshButton, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Load initial data
        loadNonEligibleStudents();

        return panel;
    }

    private JPanel createAllStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);

        JButton showAllButton = new JButton("Refresh All Students");
        showAllButton.setFont(SERIF_FONT_PLAIN);
        showAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eligibilityCheck. reloadData();
                loadAllStudents();
            }
        });

        String[] columnNames = {"Student ID", "First Name", "Last Name", "Major",
                "CGPA", "Failed Courses", "Eligible", "Reason"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultsTable = new JTable(tableModel);


        resultsTable.setFont(SERIF_FONT_PLAIN);
        resultsTable.setBackground(Color.WHITE);
        resultsTable.setForeground(Color.BLACK);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.getTableHeader().setFont(SERIF_FONT_PLAIN);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            private final Color INELIGIBLE_BG = new Color(0xFFB3B3); // light red/pink
            private final Color DEFAULT_BG = Color.WHITE;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                try {
                    Object eligibleVal = table.getModel().getValueAt(row, 6); // "Eligible" col
                    Object failedVal = table.getModel().getValueAt(row, 5);   // "Failed Courses" col

                    boolean ineligible = false;
                    if (eligibleVal != null && "No".equalsIgnoreCase(eligibleVal.toString())) {
                        ineligible = true;
                    } else if (failedVal != null) {
                        try {
                            int failed = Integer.parseInt(failedVal.toString());
                            if (failed >= 3) ineligible = true;
                        } catch (NumberFormatException ignored) {}
                    }

                    if (isSelected) {
                        // keep default selection background so user can still see selection
                    } else {
                        c.setBackground(ineligible ? INELIGIBLE_BG : DEFAULT_BG);
                    }
                } catch (Exception ex) {
                    if (! isSelected) c.setBackground(DEFAULT_BG);
                }
                return c;
            }
        };
        resultsTable.setDefaultRenderer(Object.class, renderer);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(showAllButton, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);


        eligibilityCheck.reloadData();
        loadAllStudents();

        return panel;
    }

    private JPanel createEnrollmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        inputPanel.setBackground(BG_COLOR);
        JTextField studentIdField = new JTextField();
        studentIdField.setFont(SERIF_FONT_PLAIN);
        studentIdField.setBackground(Color.WHITE);
        studentIdField.setForeground(Color.BLACK);


        PlainDocument upperDoc = new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str != null) {
                    super.insertString(offs, str.toUpperCase(), a);
                }
            }

            @Override
            public void replace(int offs, int len, String str, AttributeSet a) throws BadLocationException {
                if (str != null) {
                    str = str.toUpperCase();
                }
                super.replace(offs, len, str, a);
            }
        };
        studentIdField.setDocument(upperDoc);

        JButton checkButton = new JButton("Check Eligibility");
        checkButton.setFont(SERIF_FONT_PLAIN);
        JButton enrollButton = new JButton("Enroll Student");
        enrollButton. setFont(SERIF_FONT_PLAIN);

        JTextArea resultArea = new JTextArea(5, 50);
        resultArea.setEditable(false);
        resultArea.setFont(SERIF_FONT_PLAIN);
        // Make results white to match tables/other tabs
        resultArea.setBackground(Color.WHITE);
        resultArea.setForeground(Color. BLACK);

        inputPanel.add(new JLabel("Student ID:"));
        inputPanel.add(studentIdField);
        inputPanel.add(checkButton);
        inputPanel.add(enrollButton);

        checkButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = studentIdField.getText().trim().toUpperCase();
                if (! studentId.isEmpty()) {
                    // ensure we have latest data
                    eligibilityCheck.reloadData();
                    checkStudentEligibility(studentId, resultArea);
                } else {
                    JOptionPane.showMessageDialog(panel, "Please enter a Student ID");
                }
            }
        });

        enrollButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = studentIdField.getText().trim().toUpperCase();
                if (!studentId.isEmpty()) {
                    eligibilityCheck.reloadData();
                    enrollStudent(studentId, resultArea);
                } else {
                    JOptionPane.showMessageDialog(panel, "Please enter a Student ID");
                }
            }
        });

        panel.add(inputPanel, BorderLayout.NORTH);
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll. getViewport().setBackground(BG_COLOR);
        panel.add(resultScroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);

        JButton generateReportButton = new JButton("Refresh Report");
        generateReportButton.setFont(SERIF_FONT_PLAIN);

        // Create a table to display the report in tidy columns
        String[] columnNames = {"Student ID", "First Name", "Last Name", "CGPA", "Failed", "Eligible", "Reason"};
        DefaultTableModel reportModel = new DefaultTableModel(columnNames, 0);
        JTable reportTable = new JTable(reportModel);
        reportTable.setFont(SERIF_FONT_PLAIN);
        reportTable.setBackground(Color.WHITE);
        reportTable.setForeground(Color.BLACK);
        reportTable.setFillsViewportHeight(true);
        reportTable.getTableHeader().setFont(SERIF_FONT_PLAIN);

        generateReportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // reload before generating
                eligibilityCheck.reloadData();
                // Populate the table
                reportModel.setRowCount(0);
                List<EligibilityCheckEnrolment.EligibilityResult> results = eligibilityCheck.checkAllStudentsEligibility();
                for (EligibilityCheckEnrolment.EligibilityResult r : results) {
                    EligibilityCheckEnrolment.Student s = r.getStudent();
                    reportModel.addRow(new Object[]{
                            s.getStudentId(),
                            s.getFirstName(),
                            s.getLastName(),
                            String.format("%.2f", r.getCgpa()),
                            r.getFailedCourses(),
                            r.isEligible() ? "Yes" : "No",
                            r.getReason()
                    });
                }
            }
        });

        panel.add(generateReportButton, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);

        // Auto-generate on open
        generateReportButton.doClick();

        return panel;
    }

    private JPanel createEnrollmentRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);

        JButton loadRecordsButton = new JButton("Load Enrollment Records");
        loadRecordsButton.setFont(SERIF_FONT_PLAIN);
        loadRecordsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadEnrollmentRecords();
            }
        });

        String[] columnNames = {"Enrollment ID", "Student ID", "First Name", "Last Name",
                "Enrollment Date", "CGPA", "Failed Courses", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0);
        resultsTable = new JTable(tableModel);

        resultsTable.setFont(SERIF_FONT_PLAIN);
        resultsTable.setBackground(Color.WHITE);
        resultsTable.setForeground(Color.BLACK);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.getTableHeader().setFont(SERIF_FONT_PLAIN);

        JScrollPane scrollPane = new JScrollPane(resultsTable);
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(loadRecordsButton, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadEnrollmentRecords() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        try (BufferedReader br = new BufferedReader(new FileReader("enrollment_records.txt"))) {
            String line;
            boolean firstLine = true;
            int recordCount = 0;

            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (firstLine) { firstLine = false; continue; } // Skip header

                String[] values = line.split(",");
                if (values.length >= 8) {
                    Object[] rowData = {
                            values[0]. trim(),  // Enrollment ID
                            values[1].trim(),  // Student ID
                            values[2]. trim(),  // First Name
                            values[3].trim(),  // Last Name
                            values[4].trim(),  // Enrollment Date
                            values[5]. trim(),  // CGPA
                            values[6].trim(),  // Failed Courses
                            values[7].trim()   // Status
                    };
                    tableModel.addRow(rowData);
                    recordCount++;
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Loaded " + recordCount + " enrollment records");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading enrollment records: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadNonEligibleStudents() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        List<EligibilityCheckEnrolment. EligibilityResult> nonEligibleStudents =
                eligibilityCheck.getNonEligibleStudents();

        for (EligibilityCheckEnrolment.EligibilityResult result : nonEligibleStudents) {
            EligibilityCheckEnrolment. Student student = result.getStudent();
            Object[] rowData = {
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getMajor(),
                    student. getYear(),
                    String.format("%.2f", result.getCgpa()),
                    result.getFailedCourses(),
                    result.getReason()
            };
            tableModel.addRow(rowData);
        }

        JOptionPane.showMessageDialog(this,
                "Found " + nonEligibleStudents.size() + " non-eligible students");
    }

    private void loadAllStudents() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        List<EligibilityCheckEnrolment.EligibilityResult> allResults =
                eligibilityCheck. checkAllStudentsEligibility();

        for (EligibilityCheckEnrolment.EligibilityResult result : allResults) {
            EligibilityCheckEnrolment.Student student = result.getStudent();
            Object[] rowData = {
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student. getMajor(),
                    String.format("%.2f", result.getCgpa()),
                    result.getFailedCourses(),
                    result.isEligible() ? "Yes" : "No",
                    result.getReason()
            };
            tableModel.addRow(rowData);
        }
    }

    private void checkStudentEligibility(String studentId, JTextArea resultArea) {
        EligibilityCheckEnrolment. EligibilityResult result =
                eligibilityCheck.getStudentEligibility(studentId);

        if (result != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("Eligibility Check for Student: ").append(studentId). append("\n");
            sb. append("Name: ").append(result.getStudent().getFirstName())
                    .append(" "). append(result.getStudent().getLastName()).append("\n");
            sb.append("CGPA: ").append(String.format("%.2f", result.getCgpa())).append("\n");
            sb.append("Failed Courses: ").append(result.getFailedCourses()).append("\n");
            sb.append("Eligible: ").append(result.isEligible() ? "YES" : "NO").append("\n");
            sb.append("Reason: ").append(result. getReason()).append("\n");

            resultArea.setText(sb. toString());
        } else {
            resultArea.setText("Student with ID " + studentId + " not found.");
        }
    }

    private void enrollStudent(String studentId, JTextArea resultArea) {
        // First check if student exists and get their eligibility result
        EligibilityCheckEnrolment.EligibilityResult result =
                eligibilityCheck.getStudentEligibility(studentId);
        
        if (result == null) {
            resultArea.setText("Enrollment failed! Student " + studentId + " not found.");
            JOptionPane.showMessageDialog(this, "Student not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Check if already at max year
        String currentYear = result.getStudent().getYear();
        String nextYear = getNextYear(currentYear);
        if (nextYear != null && nextYear.equals(currentYear)) {
            String denialReason = "Student is already in the final year (" + currentYear + ") and cannot progress further.";
            resultArea.setText("Enrollment DENIED for Student " + studentId + "\n\n" +
                    "Reason: Already at maximum year\n" +
                    "Current Year: " + currentYear + "\n\n" +
                    denialReason);
            JOptionPane.showMessageDialog(this, 
                    "Enrollment denied - Already at maximum year", 
                    "Enrollment Denied", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Check eligibility
        if (!result.isEligible()) {
            StringBuilder denialMessage = new StringBuilder();
            denialMessage.append("Enrollment DENIED for Student ").append(studentId).append("\n\n");
            denialMessage.append("Name: ").append(result.getStudent().getFirstName())
                    .append(" ").append(result.getStudent().getLastName()).append("\n");
            denialMessage.append("Current Year: ").append(result.getStudent().getYear()).append("\n");
            denialMessage.append("CGPA: ").append(String.format("%.2f", result.getCgpa())).append("\n");
            denialMessage.append("Failed Courses: ").append(result.getFailedCourses()).append("\n\n");
            
            denialMessage.append("DENIAL REASON:\n");
            
            // Provide detailed reason based on the specific issue
            if (result.getCgpa() < 2.0) {
                denialMessage.append("- CGPA is below the minimum requirement of 2.0\n");
                denialMessage.append("  Current CGPA: ").append(String.format("%.2f", result.getCgpa())).append("\n");
                denialMessage.append("  Required CGPA: 2.0 or higher\n");
            }
            
            if (result.getFailedCourses() >= 3) {
                denialMessage.append("- Too many failed courses\n");
                denialMessage.append("  Failed Courses: ").append(result.getFailedCourses()).append("\n");
                denialMessage.append("  Maximum Allowed: 2 failed courses\n");
            }
            
            denialMessage.append("\nStudent must meet all eligibility criteria before enrollment.");
            
            resultArea.setText(denialMessage.toString());
            JOptionPane.showMessageDialog(this, 
                    "Enrollment denied - " + result.getReason(), 
                    "Enrollment Denied", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // If eligible, proceed with enrollment
        boolean success = eligibilityCheck.enrollStudent(studentId);
        
        if (success) {
            resultArea.setText("Student " + studentId + " successfully enrolled for next level!\n\n" +
                    "Name: " + result.getStudent().getFirstName() + " " + result.getStudent().getLastName() + "\n" +
                    "Previous Year: " + currentYear + "\n" +
                    "New Year: " + nextYear + "\n" +
                    "CGPA: " + String.format("%.2f", result.getCgpa()) + "\n" +
                    "Failed Courses: " + result.getFailedCourses());
            JOptionPane.showMessageDialog(this, "Enrollment successful!");
        } else {
            resultArea.setText("Enrollment failed! An unexpected error occurred.");
            JOptionPane.showMessageDialog(this, "Enrollment failed - unexpected error", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper method to get the next year (same logic as in EligibilityCheckEnrolment)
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

    private void generateEligibilityReport() {

        String report = eligibilityCheck.generateEligibilityReport();
        if (reportArea != null) {
            reportArea.setText(report);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserManager userManager = new UserManager();
            User adminUser = userManager.findByUsername("admin"); // Make sure this exists

            if (adminUser == null) {
                JOptionPane.showMessageDialog(null, "Admin user not found!");
                return;
            }

            new EligibilityCheckGUI(adminUser, userManager, adminUser.getRole()).setVisible(true);
        });
    }
}