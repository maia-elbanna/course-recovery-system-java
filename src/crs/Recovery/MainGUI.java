package crs.Recovery;
import crs.usermanagement.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import crs.usermanagement.UserManager;

public class MainGUI extends javax.swing.JFrame {
    private StudentHandlingService studentService = new StudentHandlingService();
    private DefaultTableModel tableModel;
    private JProgressBar progressBar;
    private JTable actionPlanTable;
    private JTextPane CourseOptions;
    private JComboBox<String> CourseSelection;
    private JComboBox<String> Course2Enroll;
    private JButton nextButton;
    private JButton resetCodesButton;
    private JLabel lbl12;
    private JLabel lbl14;
    private JTextPane ComponentGrades;
    private JTextField StudentID;
    private JButton StudentSearch;
    private JPanel panel1;
    private JPanel panel2;
    private JPanel panel3;
    private JPanel panel4;
    private JButton Recovery;
    private JButton ACTIONP;
    private JButton GRADES;
    private JButton Menu;
    private JButton back;
    private JButton back2;
    private JButton Search2;
    private JComboBox<String> Course2Enroll2;
    private JTable actionPlanTable2;
    private DefaultTableModel tableModel2;
    private JProgressBar progressBar2;
    private JTextField StudentID2;
    private JButton back3;
    private JComboBox<String> Module2Grade;
    private JComboBox<String> Component2Grade;
    private JComboBox<String> NewGrade;
    private JButton Search3;
    private JTextField StudentID3;
    private JTextPane ModulesView;
    private JButton PDF;
    private JButton PDF2;
    private UserManager userManager;
    private User officeUSer;
    private crs.usermanagement.UserManager userManager2;
    private GradeDistribution gradeDistribution;
    private FailedComponents failedComponents;
    private CourseEnrollment courseEnrollment;
    private FileHandling fileHandling;
    private int index;
    private int currentDisplayIndex = -1;
    private ResitActionPlan resitActionPlan;

    public MainGUI(User officeUSer, UserManager userManager2) {
        super("Course Recovery Plan");
        this.officeUSer = officeUSer;
        this.userManager2 = userManager2;
        setSize(1600, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        createAndShowGUI();
        initializeBackend();
        setVisible(true);
        this.gradeDistribution = new GradeDistribution();
        this.failedComponents = new FailedComponents();
        this.courseEnrollment = new CourseEnrollment(this.failedComponents);
        this.fileHandling = new FileHandling(this.failedComponents);
        this.resitActionPlan = new ResitActionPlan();
    }

    public static void main(String[] args) {

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        SwingUtilities.invokeLater(new Runnable() {
            public User officeUSer;

            @Override
            public void run() {
                UserManager userManager = new UserManager();
                MainGUI gui = new MainGUI(officeUSer,userManager);
                gui.createAndShowGUI();
            }
        });
    }

    private void createAndShowGUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1600, 900);
        setLayout(null);

        panel1 = new JPanel();
        panel2 = new JPanel();
        panel3 = new JPanel();
        panel4 = new JPanel();

        panel1.setBackground(Color.decode("#90d5ff"));
        panel1.setBounds(0, 0, 1600, 900);
        panel1.setLayout(null);

        panel2.setBackground(Color.decode("#90d5ff"));
        panel2.setBounds(0, 0, 1600, 900);
        panel2.setLayout(null);

        panel3.setBackground(Color.decode("#90d5ff"));
        panel3.setBounds(0, 0, 1600, 900);
        panel3.setLayout(null);

        panel4.setBackground(Color.decode("#90d5ff"));
        panel4.setBounds(0, 0, 1600, 900);
        panel4.setLayout(null);

        createComponentsPanel1();
        createComponentsPanel2();
        createComponentsPanel3();
        createComponentsPanel4();

        add(panel1);
        add(panel2);
        add(panel3);
        add(panel4);

        panel1.setVisible(false);
        panel2.setVisible(false);
        panel3.setVisible(true);
        panel4.setVisible(false);

        initializeBackend();

        setVisible(true);
    }
    private void createComponentsPanel1() {
        JLabel lbl1 = new JLabel("COURSE");
        lbl1.setBounds(1225, 20, 200, 50);
        lbl1.setFont(new Font("baskerville old face", Font.BOLD, 40));

        JLabel lbl2 = new JLabel("RECOVERY");
        lbl2.setBounds(1250, 50, 500, 50);
        lbl2.setFont(new Font("baskerville old face", Font.BOLD, 40));

        JLabel lbl3 = new JLabel("PLAN");
        lbl3.setBounds(1362, 79, 200, 50);
        lbl3.setFont(new Font("baskerville old face", Font.BOLD, 40));

        // Failed Components ---------------------------------------------------------------------------------------
        JLabel lbl4 = new JLabel("FAILED COMPONENTS");
        lbl4.setBounds(50, 90, 500, 50);
        lbl4.setFont(new Font("SERIF", Font.ITALIC | Font.BOLD, 30));

        JLabel lbl5 = new JLabel("Enter Student ID:");
        lbl5.setBounds(50, 150, 700, 50);
        lbl5.setFont(new Font("Serif", Font.PLAIN, 20));

        StudentSearch = new JButton("Search");
        StudentSearch.setBounds(140, 200, 90, 30);
        StudentSearch.setFont(new Font("Serif", Font.BOLD, 16));
        StudentSearch.setBackground(Color.decode("#BDB3A3"));
        StudentSearch.setForeground(Color.decode("#632024"));

        StudentID = new JTextField(20);
        StudentID.setBounds(50, 200, 80, 30);
        StudentID.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str != null) {
                    super.insertString(offs, str.toUpperCase(), a);
                }
            }
        });

        ComponentGrades = new JTextPane();
        ComponentGrades.setEditable(false);
        ComponentGrades.setBounds(50, 260, 300, 490);

        // Course Recovery -----------------------------------------------------------------------------------------
        JLabel lbl6 = new JLabel("COURSE RECOVERY");
        lbl6.setBounds(450, 90, 500, 50);
        lbl6.setFont(new Font("SERIF", Font.ITALIC | Font.BOLD, 30));

        String[] options1 = {"Select an option"};
        Course2Enroll = new JComboBox<>(options1);
        Course2Enroll.setBounds(450, 740, 200, 30);
        Course2Enroll.setFont(new Font("Serif", Font.BOLD, 16));
        Course2Enroll.setBackground(Color.decode("#BDB3A3"));
        Course2Enroll.setForeground(Color.decode("#632024"));

        JLabel lbl13 = new JLabel("Recommended Code: ");
        lbl13.setBounds(450, 690, 500, 50);
        lbl13.setFont(new Font("Serif", Font.PLAIN, 20));

        lbl14 = new JLabel("");
        lbl14.setBounds(630, 690, 500, 50);
        lbl14.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, 20));

        JLabel lbl11 = new JLabel("Select A Resit Code for the Course: ");
        lbl11.setBounds(450, 130, 500, 50);
        lbl11.setFont(new Font("Serif", Font.PLAIN, 20));

        lbl12 = new JLabel("");
        lbl12.setBounds(450, 160, 500, 50);
        lbl12.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, 20));

        CourseOptions = new JTextPane();
        CourseOptions.setEditable(false);
        CourseOptions.setBounds(450, 210, 300, 480);

        nextButton = new JButton("Next Course");
        nextButton.setBounds(650, 740, 120, 30);
        nextButton.setEnabled(false);
        nextButton.setFont(new Font("Serif", Font.BOLD, 16));
        nextButton.setBackground(Color.decode("#BDB3A3"));
        nextButton.setForeground(Color.decode("#632024"));

        // Action Plan ------------------------------------------------------------------------------------------------
        JLabel lbl7 = new JLabel("ACTION PLAN");
        lbl7.setBounds(800, 260, 500, 50);
        lbl7.setFont(new Font("SERIF", Font.ITALIC | Font.BOLD, 30));

        String[] options = {"Select an option"};
        CourseSelection = new JComboBox<>(options);
        CourseSelection.setBounds(800, 320, 400, 30);
        CourseSelection.setFont(new Font("Serif", Font.BOLD, 16));
        CourseSelection.setBackground(Color.decode("#BDB3A3"));
        CourseSelection.setForeground(Color.decode("#632024"));
        CourseSelection.setEnabled(false);

        progressBar = new JProgressBar(0, 100);
        progressBar.setBounds(1325, 710, 180, 30);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(255, 255, 255));
        progressBar.setFont(new Font("Serif", Font.BOLD, 16));
        progressBar.setBackground(Color.decode("#BDB3A3"));
        progressBar.setForeground(Color.decode("#632024"));

        JLabel lbl8 = new JLabel("Due Date");
        lbl8.setBounds(840, 350, 500, 50);
        lbl8.setFont(new Font("SERIF", Font.ITALIC | Font.BOLD, 18));

        JLabel lbl9 = new JLabel("Task");
        lbl9.setBounds(1060, 350, 500, 50);
        lbl9.setFont(new Font("SERIF", Font.ITALIC | Font.BOLD, 18));

        JLabel lbl10 = new JLabel("Completion");
        lbl10.setBounds(1340, 350, 500, 50);
        lbl10.setFont(new Font("SERIF", Font.ITALIC | Font.BOLD, 18));

        String[] columnNames = {"Due Date", "Task", "Completion"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) {
                    return Boolean.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };

        actionPlanTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(actionPlanTable);
        tableScrollPane.setBounds(800, 390, 700, 300);
        actionPlanTable.setRowHeight(30);
        actionPlanTable.setFont(new Font("Times New Roman", Font.PLAIN, 14));

        // Other tasks-------------------------------------------------------------------------------------------------
        resetCodesButton = new JButton("Clear Codes");
        resetCodesButton.setBounds(1300, 170, 170, 30);
        resetCodesButton.setEnabled(false);
        resetCodesButton.setFont(new Font("Serif", Font.BOLD, 16));
        resetCodesButton.setBackground(Color.decode("#BDB3A3"));
        resetCodesButton.setForeground(Color.decode("#632024"));

        PDF = new JButton("Generate PDF");
        PDF.setBounds(1300, 210, 170, 30);
        PDF.setFont(new Font("Serif", Font.BOLD, 16));
        PDF.setBackground(Color.decode("#BDB3A3"));
        PDF.setForeground(Color.decode("#632024"));

        back = new JButton("Back To Menu");
        back.setBounds(1300, 250, 170, 30);
        back.setFont(new Font("Serif", Font.BOLD, 16));
        back.setBackground(Color.decode("#BDB3A3"));
        back.setForeground(Color.decode("#632024"));

        panel1.add(lbl1);
        panel1.add(resetCodesButton);
        panel1.add(back);
        panel1.add(lbl2);
        panel1.add(lbl3);
        panel1.add(StudentID);
        panel1.add(PDF);
        panel1.add(CourseOptions);
        panel1.add(CourseSelection);
        panel1.add(Course2Enroll);
        panel1.add(tableScrollPane);
        panel1.add(progressBar);
        panel1.add(lbl6);
        panel1.add(lbl11);
        panel1.add(lbl13);
        panel1.add(lbl14);
        panel1.add(lbl12);
        panel1.add(lbl8);
        panel1.add(lbl9);
        panel1.add(lbl10);
        panel1.add(lbl7);
        panel1.add(ComponentGrades);
        panel1.add(StudentSearch);
        panel1.add(lbl4);
        panel1.add(lbl5);
        panel1.add(nextButton);

        PDF.addActionListener(e -> {
            String filename = "";
            try {
                String studentId = StudentID.getText().trim();
                if (studentId.isEmpty()) {
                    JOptionPane.showMessageDialog(PDF.getParent(),
                            "Please search for a student first.",
                            "No Student",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Student student = new Student(studentId);
                filename = "Resit Action Plan " + studentId + ".pdf";
                ActionController controller = new ActionController(student);
                controller.generateResitActionPlan(filename);
                String filePath = new java.io.File(filename).getAbsolutePath();
                JOptionPane.showMessageDialog(PDF.getParent(),
                        "PDF Generated Successfully!\n\n" +
                                "File: " + filename ,
                        "PDF Generated",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                String errorMessage = ex.getMessage();

                if (errorMessage.contains("has no enrolled resits")) {
                    JOptionPane.showMessageDialog(PDF.getParent(),
                            "Please go to the Course Recovery section and enroll in resits.",
                            "No Enrolled Resits",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
            crs.service.EmailService.sendReportEmail(StudentID.getText(),filename);
            JOptionPane.showMessageDialog(null, "Action Plan Has Been Successfully Sent To Email");
        });
    }

    private void createComponentsPanel2() {
        JLabel lbll1 = new JLabel("VIEW ACTION PLANS");
        lbll1.setBounds(570, 80, 1000, 50);
        lbll1.setFont(new Font("baskerville old face", Font.BOLD, 40));

        JLabel lbll2 = new JLabel("Enter Student ID: ");
        lbll2.setBounds(560, 150, 300, 50);
        lbll2.setFont(new Font("Serif", Font.PLAIN, 20));

        JLabel lbll3 = new JLabel("Select Course: ");
        lbll3.setBounds(590, 200, 300, 50);
        lbll3.setFont(new Font("Serif", Font.PLAIN, 20));

        Search2 = new JButton("Load Courses");
        Search2.setBounds(900, 160, 120, 30);
        Search2.setFont(new Font("Serif", Font.BOLD, 14));
        Search2.setBackground(Color.decode("#BDB3A3"));
        Search2.setForeground(Color.decode("#632024"));

        String[] columnNames = {"Due Date", "Task", "Completion"};
        tableModel2 = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) {
                    return Boolean.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };

        actionPlanTable2 = new JTable(tableModel2);
        actionPlanTable2.setRowHeight(30);
        actionPlanTable2.setFont(new Font("Serif", Font.PLAIN, 14));
        actionPlanTable2.getTableHeader().setFont(new Font("Serif", Font.BOLD, 16));
        actionPlanTable2.setFillsViewportHeight(true);

        JScrollPane tableScrollPane2 = new JScrollPane(actionPlanTable2);
        tableScrollPane2.setBounds(500, 250, 600, 350);
        tableScrollPane2.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane2.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        actionPlanTable2.getColumnModel().getColumn(0).setPreferredWidth(100);
        actionPlanTable2.getColumnModel().getColumn(1).setPreferredWidth(350);
        actionPlanTable2.getColumnModel().getColumn(2).setPreferredWidth(80);

        progressBar2 = new JProgressBar(0, 100);
        progressBar2.setBounds(500, 620, 600, 30);
        progressBar2.setStringPainted(true);
        progressBar2.setForeground(new Color(255, 255, 255));
        progressBar2.setFont(new Font("Serif", Font.BOLD, 16));
        progressBar2.setBackground(Color.decode("#BDB3A3"));
        progressBar2.setForeground(Color.decode("#632024"));

        StudentID2 = new JTextField(20);
        StudentID2.setBounds(710, 160, 180, 30);
        StudentID2.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str != null) {
                    super.insertString(offs, str.toUpperCase(), a);
                }
            }
        });

        String[] options1 = {"Select an option"};
        Course2Enroll2 = new JComboBox<>(options1);
        Course2Enroll2.setBounds(720, 210, 300, 30);
        Course2Enroll2.setFont(new Font("Serif", Font.BOLD, 16));
        Course2Enroll2.setBackground(Color.decode("#BDB3A3"));
        Course2Enroll2.setForeground(Color.decode("#632024"));

        back2 = new JButton("Back To Menu");
        back2.setBounds(500, 710, 600, 30);
        back2.setFont(new Font("Serif", Font.BOLD, 14));
        back2.setBackground(Color.decode("#BDB3A3"));
        back2.setForeground(Color.decode("#632024"));

        PDF2 = new JButton("Generate PDF");
        PDF2.setBounds(500, 670, 600, 30);
        PDF2.setFont(new Font("Serif", Font.BOLD, 16));
        PDF2.setBackground(Color.decode("#BDB3A3"));
        PDF2.setForeground(Color.decode("#632024"));

        panel2.add(lbll1);
        panel2.add(lbll2);
        panel2.add(lbll3);
        panel2.add(Search2);
        panel2.add(PDF2);
        panel2.add(StudentID2);
        panel2.add(back2);
        panel2.add(Course2Enroll2);
        panel2.add(progressBar2);
        panel2.add(tableScrollPane2);

        PDF2.addActionListener(e -> {
            String filename= "";
            try {
                String studentId = StudentID2.getText().trim();
                if (studentId.isEmpty()) {
                    JOptionPane.showMessageDialog(PDF.getParent(),
                            "Please search for a student first.",
                            "No Student",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Student student = new Student(studentId);
                filename = "Resit Action Plan " + studentId + ".pdf";
                ActionController controller = new ActionController(student);
                controller.generateResitActionPlan(filename);
                String filePath = new java.io.File(filename).getAbsolutePath();
                JOptionPane.showMessageDialog(PDF.getParent(),
                        "PDF Generated Successfully!\n\n" +
                                "File: " + filename ,
                        "PDF Generated",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
            String errorMessage = ex.getMessage();

            if (errorMessage.contains("has no enrolled resits")) {
                JOptionPane.showMessageDialog(PDF.getParent(),
                        "Please go to the Course Recovery section and enroll in resits.",
                        "No Enrolled Resits",
                        JOptionPane.WARNING_MESSAGE);
            }
            }
            crs.service.EmailService.sendReportEmail(StudentID2.getText(),filename);
            JOptionPane.showMessageDialog(null, "Action Plan Has Been Successfully Sent To Email");
        });
    }

    private void createComponentsPanel3() {
        JLabel lbl1 = new JLabel("WELCOME TO THE COURSE RECOVERY SYSTEM");
        lbl1.setBounds(280, 130, 1000, 50);
        lbl1.setFont(new Font("baskerville old face", Font.BOLD, 40));

        Recovery = new JButton("COURSE RECOVERY");
        Recovery.setBounds(550, 270, 400, 60);
        Recovery.setFont(new Font("Serif", Font.BOLD, 20));
        Recovery.setBackground(Color.decode("#0E141C"));
        Recovery.setForeground(Color.decode("#BDB3A3"));

        ACTIONP = new JButton("VIEW ACTION PLAN");
        ACTIONP.setBounds(550, 340, 400, 60);
        ACTIONP.setFont(new Font("Serif", Font.BOLD, 20));
        ACTIONP.setBackground(Color.decode("#0E141C"));
        ACTIONP.setForeground(Color.decode("#BDB3A3"));

        GRADES = new JButton("INPUT NEW GRADES");
        GRADES.setBounds(550, 410, 400, 60);
        GRADES.setFont(new Font("Serif", Font.BOLD, 20));
        GRADES.setBackground(Color.decode("#0E141C"));
        GRADES.setForeground(Color.decode("#BDB3A3"));

        Menu = new JButton("BACK TO MENU");
        Menu.setBounds(550, 480, 400, 60);
        Menu.setFont(new Font("Serif", Font.BOLD, 20));
        Menu.setBackground(Color.decode("#BDB3A3"));
        Menu.setForeground(Color.decode("#0E141C"));



        panel3.add(lbl1);
        panel3.add(Recovery);
        panel3.add(GRADES);
        panel3.add(ACTIONP);
        panel3.add(Menu);
    }

    private void createComponentsPanel4() {
        JLabel lbl1 = new JLabel("GRADE ENTRY");
        lbl1.setBounds(630, 80, 1000, 50);
        lbl1.setFont(new Font("baskerville old face", Font.BOLD, 40));

        back3 = new JButton("Back To Menu");
        back3.setBounds(760, 450, 460, 30);
        back3.setFont(new Font("Serif", Font.BOLD, 14));
        back3.setBackground(Color.decode("#BDB3A3"));
        back3.setForeground(Color.decode("#632024"));

        String[] options1 = {"Select an option"};
        Module2Grade = new JComboBox<>(options1);
        Module2Grade.setBounds(920, 300, 300, 30);
        Module2Grade.setFont(new Font("Serif", Font.BOLD, 16));
        Module2Grade.setBackground(Color.decode("#BDB3A3"));
        Module2Grade.setForeground(Color.decode("#632024"));
        Module2Grade.setEnabled(false);

        Component2Grade = new JComboBox<>(options1);
        Component2Grade.setBounds(920, 340, 300, 30);
        Component2Grade.setFont(new Font("Serif", Font.BOLD, 16));
        Component2Grade.setBackground(Color.decode("#BDB3A3"));
        Component2Grade.setForeground(Color.decode("#632024"));
        Component2Grade.setEnabled(false);

        String[] options2 = {"Select an option"};
        NewGrade = new JComboBox<>(options2);
        NewGrade.setBounds(920, 380, 300, 30);
        NewGrade.setFont(new Font("Serif", Font.BOLD, 16));
        NewGrade.setBackground(Color.decode("#BDB3A3"));
        NewGrade.setForeground(Color.decode("#632024"));
        NewGrade.setEnabled(false);

        Search3 = new JButton("Load Courses");
        Search3.setBounds(1100, 260, 120, 30);
        Search3.setFont(new Font("Serif", Font.BOLD, 14));
        Search3.setBackground(Color.decode("#BDB3A3"));
        Search3.setForeground(Color.decode("#632024"));

        StudentID3 = new JTextField(20);
        StudentID3.setBounds(910, 260, 180, 30);
        StudentID3.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str != null) {
                    super.insertString(offs, str.toUpperCase(), a);
                }
            }
        });

        JLabel lbll2 = new JLabel("Enter Student ID: ");
        lbll2.setBounds(760, 250, 300, 50);
        lbll2.setFont(new Font("Serif", Font.PLAIN, 20));

        JLabel lbll3 = new JLabel("Select Course: ");
        lbll3.setBounds(760, 290, 300, 50);
        lbll3.setFont(new Font("Serif", Font.PLAIN, 20));

        JLabel lbll4 = new JLabel("Select Component: ");
        lbll4.setBounds(760, 330, 300, 50);
        lbll4.setFont(new Font("Serif", Font.PLAIN, 20));

        JLabel lbll5 = new JLabel("New Grade: ");
        lbll5.setBounds(760, 370, 300, 50);
        lbll5.setFont(new Font("Serif", Font.PLAIN, 20));

        JLabel lbll6 = new JLabel("Module & Component To Grade");
        lbll6.setBounds(230, 150, 700, 50);
        lbll6.setFont(new Font("baskerville old face", Font.BOLD, 20));

        ModulesView = new JTextPane();
        ModulesView.setEditable(false);
        ModulesView.setBounds(40, 200, 660, 480);

        panel4.add(lbl1);
        panel4.add(back3);
        panel4.add(Module2Grade);
        panel4.add(Component2Grade);
        panel4.add(Search3);
        panel4.add(StudentID3);
        panel4.add(lbll2);
        panel4.add(lbll3);
        panel4.add(lbll4);
        panel4.add(lbll5);
        panel4.add(lbll6);
        panel4.add(NewGrade);
        panel4.add(ModulesView);
    }

    private void initializeBackend() {
        setupActionListeners();
        setupActionListenerspanel2();
        setupActionListenerspanel4();

        tableModel.addTableModelListener(e -> {
            if (tableModel.getRowCount() == 0) {
                return;
            }
            if (e.getColumn() == 2) {
                String studentId = StudentID.getText().trim();
                String selectedCourse = (String) CourseSelection.getSelectedItem();
                String courseCode = selectedCourse.split(" → ")[0];
                if (studentId != null && !studentId.trim().isEmpty() &&
                        selectedCourse != null && !selectedCourse.equals("Select an option")) {
                    int row = e.getFirstRow();
                    Boolean isCompleted = (Boolean) actionPlanTable.getModel().getValueAt(row, 2);
                    String taskDescription = (String) actionPlanTable.getModel().getValueAt(row, 1);
                    resitActionPlan.updateTaskCompletion(studentId, courseCode, taskDescription, isCompleted);
                    resitActionPlan.updateProgressBar(progressBar,tableModel);
                }
            }

        });

        tableModel2.addTableModelListener(e -> {
            if (e.getColumn() == 2) {
                String studentId = StudentID2.getText().trim();
                String selectedCourse = (String) Course2Enroll2.getSelectedItem();
                if (studentId != null && !studentId.trim().isEmpty() &&
                        selectedCourse != null && !selectedCourse.equals("Select an option")) {
                    int row = e.getFirstRow();
                    Boolean isCompleted = (Boolean) actionPlanTable2.getModel().getValueAt(row, 2);
                    String taskDescription = (String) actionPlanTable2.getModel().getValueAt(row, 1);
                    resitActionPlan.updateTaskCompletion(studentId, selectedCourse, taskDescription, isCompleted);
                    resitActionPlan.updateProgressBar(progressBar2,tableModel2);
                }
            }
        });
    }

    private void setupActionListeners() {
        Recovery.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel3.setVisible(false);
                panel1.setVisible(true);
            }
        });

        ACTIONP.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel3.setVisible(false);
                panel2.setVisible(true);
            }
        });


        Menu.addActionListener(e -> {
            this.dispose();
            new crs.usermanagement.OfficerView(officeUSer,userManager2).setVisible(true);
        });

        GRADES.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel3.setVisible(false);
                panel4.setVisible(true);
            }
        });

        back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel3.setVisible(true);
                panel1.setVisible(false);
            }
        });

        StudentSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                index = 0;
                currentDisplayIndex = 0;
                CourseSelection.setEnabled(false);
                resetCodesButton.setEnabled(true);
                String studentId = StudentID.getText().trim();
                if (studentId == null || studentId.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter a Student ID");
                    return;
                }
                failedComponents.OutputFailedComponents(StudentID.getText(),ComponentGrades);
                studentService.checkResitAttempts(studentId);
                if (!failedComponents.getCourseCodes().isEmpty()) {
                    courseEnrollment.ResitCodesProcess(currentDisplayIndex, lbl12, CourseOptions, lbl14, Course2Enroll);
                    index = 1;
                    nextButton.setEnabled(true);
                } else {
                    JOptionPane.showMessageDialog(null, "No failed components found for this student");
                    CourseOptions.setText("No failed components found");
                }
            }
        });

        Course2Enroll.addActionListener(new ActionListener() {
            private String lastSelected = null;
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) Course2Enroll.getSelectedItem();
                if (selectedCourse == null || selectedCourse.equals(lastSelected) ||
                        selectedCourse.equals("Select an Option") || selectedCourse.trim().isEmpty()) {
                    return;
                }
                lastSelected = selectedCourse;
                if (currentDisplayIndex >= 0 && currentDisplayIndex < failedComponents.getCourseCodes().size()) {
                    fileHandling.addNewResitCode(selectedCourse, StudentID.getText(), currentDisplayIndex);
                    JOptionPane.showMessageDialog(null, "Successfully saved selection");
                } else {
                    System.out.println("ERROR: Invalid display index!");
                    JOptionPane.showMessageDialog(null,
                            "Error saving selection. Please restart the process.",
                            "Save Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        resetCodesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fileHandling.clear(StudentID.getText());
                JOptionPane.showMessageDialog(null, "All chosen codes and action plans have been cleared!");
            }
        });

        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (failedComponents.getCourseCodes().size() > index) {
                    currentDisplayIndex = index;
                    courseEnrollment.ResitCodesProcess(currentDisplayIndex, lbl12, CourseOptions, lbl14, Course2Enroll);
                    index++;
                } else {
                    System.out.println("No more courses to process");
                    CourseOptions.setText("");
                    lbl12.setText("All courses processed");
                    nextButton.setEnabled(false);
                    resitActionPlan.populateCourseSelection(StudentID.getText(),CourseSelection);
                    CourseSelection.setEnabled(true);
                }
            }
        });

        CourseSelection.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) CourseSelection.getSelectedItem();
                if (selectedCourse == null || selectedCourse.equals("Select an option") ||
                        selectedCourse.trim().isEmpty()) {
                    return;
                }
                tableModel.setRowCount(0);
                resitActionPlan.APGeneration(StudentID.getText(),tableModel,selectedCourse,actionPlanTable,panel1,progressBar);
                actionPlanTable.revalidate();
                actionPlanTable.repaint();
                resitActionPlan.updateProgressBar(progressBar,tableModel);
            }
        });

    }

    private void setupActionListenerspanel2() {
        back2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel3.setVisible(true);
                panel2.setVisible(false);
            }
        });

        Search2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String studentId = StudentID2.getText().trim();
                if (studentId == null || studentId.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter a valid Student ID");
                    return;
                }
                resitActionPlan.loadCoursesWithActionPlans(studentId,Course2Enroll2);
                tableModel2.setRowCount(0);
                progressBar2.setValue(0);
            }
        });

        Course2Enroll2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedCourse = (String) Course2Enroll2.getSelectedItem();
                if (selectedCourse != null && !selectedCourse.equals("Select an option")) {
                    String studentId = StudentID2.getText().trim();
                    resitActionPlan.loadExistingActionPlan(studentId, selectedCourse,tableModel2,actionPlanTable2,panel2,progressBar2);
                } else {
                    tableModel2.setRowCount(0);
                    progressBar2.setValue(0);
                }
                panel2.revalidate();
                panel2.repaint();
            }
        });
    }

    private void setupActionListenerspanel4() {
        back3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel3.setVisible(true);
                panel4.setVisible(false);
            }
        });

        Search3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gradeDistribution.resetAllComboboxes(Module2Grade,Component2Grade,NewGrade);
                gradeDistribution.DisplayModules(StudentID3.getText(), ModulesView);
                gradeDistribution.addModules(Module2Grade);
                Module2Grade.setEnabled(true);
            }
        });

        Module2Grade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedCode = (String) Module2Grade.getSelectedItem();
                gradeDistribution.addComponent(selectedCode,Component2Grade);
                Component2Grade.setEnabled(true);
            }
        });

        Component2Grade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedComponent = (String) Component2Grade.getSelectedItem();
                NewGrade.setEnabled(true);
                gradeDistribution.addG(NewGrade);
            }
        });

        NewGrade.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (NewGrade.getSelectedItem() == null || !NewGrade.isPopupVisible()) {
                    return;
                }
                String selectedGrade = (String) NewGrade.getSelectedItem();
                String selectedCode = (String) Module2Grade.getSelectedItem();
                String selectedComponent = (String) Component2Grade.getSelectedItem();
                String studentID3 = StudentID3.getText();
                gradeDistribution.updateGrades(selectedCode, selectedComponent, selectedGrade, studentID3);
                crs.service.EmailService.sendCustomEmail(studentID3, "NEW GRADES UPDATED", "Dear Student,\nWe hope you are doing well.\nThis is to inform you that your academic results have now been released and are available for viewing. Please log in to the student portal using your student credentials to check your grades.\nIf you have any concerns or believe there may be an error in your results, kindly contact the academic office or your course lecturer within the designated review period.\nThank you, and we wish you continued success in your studies!\nBest regards,\nStudents Portal");
            }
        });
    }
}