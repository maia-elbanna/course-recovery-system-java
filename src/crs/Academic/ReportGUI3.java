package crs.Academic;

import crs.Eligibility.*;
import crs.service.*;
import crs.usermanagement.*;
import crs.Recovery.*;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.List;
import crs.usermanagement.LoginWindow;
import crs.usermanagement.UserManager;

public class ReportGUI3 extends JFrame {
    private static Student currentStudent = null;
    private static final Color BG_COLOR = Color.LIGHT_GRAY;
    private static final Font SERIF_FONT_PLAIN = new Font("Serif", Font.PLAIN, 14);
    private static final Font SERIF_FONT_BOLD = new Font("Serif", Font.BOLD, 20);
    private User adminUser;
    private crs.usermanagement.UserManager userManager;
    private String fileName = "";
    public String role;


    public ReportGUI3(User adminUser, UserManager userManager, String role) {
        this.adminUser = adminUser;
        this.userManager = userManager;
        this.role = role;
        applyGlobalStyles();
        initializeGUI();
        setVisible(true);
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserManager um = new UserManager();
            User adminUser = um.findByUsername("admin");
            new ReportGUI3(adminUser, um, adminUser.getRole()).setVisible(true);
        });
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
        UIManager.put("OptionPane.buttonFont", SERIF_FONT_PLAIN);
    }

    private void initializeGUI() {
        setTitle("Course Recovery System - Academic Performance Reporting");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(BG_COLOR);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_COLOR);

        JButton btnBack = new JButton("<< Back");
        btnBack.setPreferredSize(new Dimension(100, 30));

        btnBack.addActionListener(e -> {
            this.dispose();
            if ("admin".equals(role)) {
                new AdminDashboard(adminUser, userManager);
            } else if ("officer".equals(role)) {
                new OfficerView(adminUser, userManager);
            }
        });

        JLabel titleLabel = new JLabel("Academic Performance Reporting", JLabel.CENTER);
        titleLabel.setFont(SERIF_FONT_BOLD);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(BG_COLOR);

        headerPanel.add(btnBack, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(SERIF_FONT_PLAIN);

        tabbedPane.addTab("View Report", createViewReportPanel());

        tabbedPane.addTab("Generate Report & Recommendations", createViewRcmndPanel());;

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private JPanel createViewReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        topPanel.setBackground(BG_COLOR);

        JLabel lblID = new JLabel("Enter Student ID:");
        JTextField txtID = new JTextField(15);
        JButton btnFind = new JButton("Find & View Report");

        txtID.addActionListener(e -> btnFind.doClick());

        topPanel.add(lblID);
        topPanel.add(txtID);
        topPanel.add(btnFind);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"Code", "Course Title", "Credits", "Grade", "Point"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable reportTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(reportTable);

        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Student Academic Record", TitledBorder.LEFT, TitledBorder.TOP));

        panel.add(scrollPane, BorderLayout.CENTER);
        btnFind.addActionListener(e -> {
            String id = txtID.getText().trim().toUpperCase();
            if(id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a Student ID.");
                return;
            }

            try {
                currentStudent = findStudentData(id);
                if (currentStudent != null) {
                    tableModel.setRowCount(0);
                    for (Course c : currentStudent.getCourses()) {
                        tableModel.addRow(new Object[]{
                                c.getCode(), c.getTitle(), c.getCreditHours(), c.getGrade(), c.getGradePoint()
                        });
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found.");
                    tableModel.setRowCount(0);
                }
            } catch (FileNotFoundException ex) {
                JOptionPane.showMessageDialog(this, "Error: Data files not found.");
            }
        });
        return panel;
    }

    private JPanel createViewRcmndPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 100));
        topPanel.setBackground(BG_COLOR);

        JButton btnGoToRecommendations = new JButton("Open Recommendations Panel");
        btnGoToRecommendations.setPreferredSize(new Dimension(250, 30));

        btnGoToRecommendations.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Redirecting to the Recommendations Panel...",
                    "Redirecting",
                    JOptionPane.INFORMATION_MESSAGE);


            SwingUtilities.invokeLater(() -> {
                //new CourseRecovery().panel1.setVisible(true);
                System.out.println("Opened Recommendations GUI");
            });
        });

        JLabel lblID = new JLabel("Enter Student ID:");
        JTextField txtID = new JTextField(15);
        JButton btnLoad = new JButton("Load Student Data");

        txtID.addActionListener(e -> btnLoad.doClick());

        topPanel.add(lblID);
        topPanel.add(txtID);
        topPanel.add(btnLoad);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BG_COLOR);

        JButton btnExportPDF = new JButton("Export to PDF");
        JButton btnEmail = new JButton("Send Report to Email");

        btnExportPDF.setPreferredSize(new Dimension(200, 30));
        btnEmail.setPreferredSize(new Dimension(200, 30));
        btnExportPDF.setEnabled(false);
        btnEmail.setEnabled(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(btnExportPDF, gbc);

        gbc.gridx = 1;
        centerPanel.add(btnEmail, gbc);

        gbc.gridx = 2;
        centerPanel.add(btnGoToRecommendations,gbc);

        panel.add(centerPanel, BorderLayout.CENTER);

        btnLoad.addActionListener(e -> {
            String id = txtID.getText().trim().toUpperCase();
            if(id.isEmpty()) return;

            try {
                currentStudent = findStudentData(id);
                if (currentStudent != null) {
                    JOptionPane.showMessageDialog(this, "Student " + currentStudent.getName() + " loaded.");
                    btnExportPDF.setEnabled(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Student not found.");
                    btnExportPDF.setEnabled(false);
                    btnEmail.setEnabled(false);
                }
            } catch (FileNotFoundException ex) {
                ex.printStackTrace();
            }
        });

        btnExportPDF.addActionListener(e -> {
            if (currentStudent != null) {
                try {
                    fileName = currentStudent.getStudentId() + " Report.pdf";
                    ReportGenerator.exportToPDF(currentStudent, "Semester 1", fileName);
                    JOptionPane.showMessageDialog(this, "Report saved as '" + fileName + "'!");
                    btnEmail.setEnabled(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }

            }
        });

        btnEmail.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                crs.service.EmailService.sendReportEmail(txtID.getText(),fileName);
            });
        });

        return panel;
    }

    private String calculateGradePoint(String grade) {
        switch (grade.toUpperCase().trim()) {
            case "A":  return "4.0";
            case "A-": return "3.7";
            case "B+": return "3.3";
            case "B":  return "3.0";
            case "B-": return "2.7";
            case "C+": return "2.3";
            case "C":  return "2.0";
            case "C-": return "1.7";
            case "D+": return "1.3";
            case "D":  return "1.0";
            case "F":  return "0.0";
            default:   return "0.0";
        }
    }

    private Student findStudentData(String studentIDToFind) throws FileNotFoundException {
        Map<String, Course> courseMasterList = new HashMap<>();
        try (Scanner courseScanner = new Scanner(new File("course_information.txt"))) {
            if (courseScanner.hasNextLine()) courseScanner.nextLine();
            while (courseScanner.hasNextLine()) {
                String[] parts = courseScanner.nextLine().split(",");
                if (parts.length >= 3) {
                    courseMasterList.put(parts[0], new Course(parts[0], parts[1], Integer.parseInt(parts[2].trim()), "N/A", "0.0"));
                }
            }
        }

        String studentName = null;
        String studentYear = null;
        String stdntProgram = null;

        try (Scanner studentScanner = new Scanner(new File("student_information.txt"))) {
            if (studentScanner.hasNextLine()) studentScanner.nextLine();
            while (studentScanner.hasNextLine()) {
                String line = studentScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length >= 5 && parts[0].trim().equals(studentIDToFind)) {
                    studentName = parts[1].trim() + " " + parts[2].trim();
                    studentYear = parts[4].trim();
                    stdntProgram = parts[3].trim();
                    break;
                }
            }
        }

        if (studentName == null) return null;

        Student student = new Student(studentIDToFind, studentName, studentYear, stdntProgram);

        try (Scanner gradeScanner = new Scanner(new File("Grades.txt"))) {
            if (gradeScanner.hasNextLine()) gradeScanner.nextLine();
            while (gradeScanner.hasNextLine()) {
                String[] parts = gradeScanner.nextLine().split(",");
                if (parts.length >= 4 && parts[0].trim().equals(studentIDToFind)) {
                    String moduleCode = parts[1].trim();
                    String grade = parts[3].trim();
                    Course masterCourse = courseMasterList.get(moduleCode);
                    if (masterCourse != null) {
                        String calculatedPoint = calculateGradePoint(grade);
                        student.addCourse(new Course(
                                moduleCode,
                                masterCourse.getTitle(),
                                masterCourse.getCreditHours(),
                                grade,
                                calculatedPoint
                        ));
                    }
                }
            }
        }
        return student;
    }


}
