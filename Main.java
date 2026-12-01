import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class Main extends JFrame {

    // STUDENT DETAILS
    static class Student implements Serializable {
        String id, name, department;
        int year;

        Student(String id, String name, String department, int year) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.year = year;
        }
    }

    // SUBJECT DETAILS
    static class Subject implements Serializable {
        String name;

        Subject(String name) {
            this.name = name;
        }
    }

    // MARK DETAILS
    static class Mark implements Serializable {
        String studentId, subject;
        double marks;

        Mark(String studentId, String subject, double marks) {
            this.studentId = studentId;
            this.subject = subject;
            this.marks = marks;
        }
    }

    // ATTENDANCE DETAILS
    static class Attendance implements Serializable {
        String studentId;
        int present = 0;
        int total = 0;

        Attendance(String id) {
            studentId = id;
        }
    }

    // DATABASE
    static class DataStore implements Serializable {
        ArrayList<Student> students = new ArrayList<>();
        ArrayList<Subject> subjects =
        new ArrayList<>();
        ArrayList<Mark> marks = new ArrayList<>();
        ArrayList<Attendance> attendance = new ArrayList<>();
    }

    static DataStore data = loadData();

    DefaultTableModel studentModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Department", "Year"}, 0);

    DefaultTableModel subjectModel = new DefaultTableModel(
            new String[]{"Subject"}, 0);

    DefaultTableModel markModel = new DefaultTableModel(
            new String[]{"Student ID", "Subject", "Marks", "Grade"}, 0);

    DefaultTableModel attendanceModel = new DefaultTableModel(
            new String[]{"Student ID", "Present", "Total", "Percentage"}, 0);

    JLabel totalLabel = new JLabel();
    JLabel averageLabel = new JLabel();
    JLabel highestLabel = new JLabel();
    JLabel lowestLabel = new JLabel();

    JTextArea reportArea = new JTextArea();
    // DASHBOARD SUMMARY VALUES
JLabel dashboardStudentsValue = new JLabel("0");
JLabel dashboardSubjectsValue = new JLabel("0");
JLabel dashboardMarksValue = new JLabel("0");
JLabel dashboardAttendanceValue = new JLabel("0");
DefaultTableModel recentStudentModel = new DefaultTableModel(
        new String[]{"Student ID", "Student Name", "Department", "Year"}, 0) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
};

    public Main() {
    setTitle("GradeSphere - Student Grade Management System");
    setSize(1200, 750);
    setMinimumSize(new Dimension(1000, 650));
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);

    // MAIN LAYOUT
    setLayout(new BorderLayout());

    // SIDEBAR
    JPanel sidebar = new JPanel();
    sidebar.setPreferredSize(new Dimension(230, 0));
    sidebar.setBackground(new Color(75, 20, 38));
    sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
    sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

    // LOGO / TITLE
    JLabel logo = new JLabel("GradeSphere");
    logo.setFont(new Font("Arial", Font.BOLD, 25));
    logo.setForeground(Color.WHITE);
    logo.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel tagline = new JLabel("STUDENT MANAGEMENT");
    tagline.setFont(new Font("Arial", Font.PLAIN, 10));
    tagline.setForeground(new Color(230, 190, 200));
    tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

    sidebar.add(logo);
    sidebar.add(Box.createVerticalStrut(5));
    sidebar.add(tagline);
    sidebar.add(Box.createVerticalStrut(40));

    // CONTENT AREA
    CardLayout cardLayout = new CardLayout();
    JPanel content = new JPanel(cardLayout);
    content.setBackground(new Color(250, 246, 240));

    content.add(dashboard(), "Dashboard");
    content.add(studentsPanel(), "Students");
    content.add(subjectsPanel(), "Subjects");
    content.add(marksPanel(), "Marks");
    content.add(attendancePanel(), "Attendance");
    content.add(analysisPanel(), "Analysis");
    content.add(reportsPanel(), "Reports");

    // SIDEBAR NAVIGATION
    String[] menuItems = {
        "Dashboard",
        "Students",
        "Subjects",
        "Marks",
        "Attendance",
        "Analysis",
        "Reports"
    };

    for (String item : menuItems) {

        JButton button = new JButton(item);

        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(75, 20, 38));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            cardLayout.show(content, item);
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    // ADD SIDEBAR AND CONTENT
    add(sidebar, BorderLayout.WEST);
    add(content, BorderLayout.CENTER);

    refreshAll();
}
    // DASHBOARD

    
JPanel dashboard() {

    JPanel panel = new JPanel(new BorderLayout(20, 20));
    panel.setBackground(new Color(250, 246, 240));
    panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

    // WELCOME BANNER
    JPanel banner = new JPanel(new GridLayout(2, 1, 0, 5));
    banner.setBackground(new Color(91, 25, 45));
    banner.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

    JLabel title = new JLabel("Welcome to GradeSphere");
    title.setFont(new Font("Arial", Font.BOLD, 28));
    title.setForeground(Color.WHITE);

    JLabel subtitle = new JLabel(
            "Your Student Grade Management Dashboard"
    );
    subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
    subtitle.setForeground(new Color(250, 220, 225));

    banner.add(title);
    banner.add(subtitle);

    // SUMMARY CARDS
    JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
    cards.setBackground(new Color(250, 246, 240));

    cards.add(createDashboardCard(
            "TOTAL STUDENTS", dashboardStudentsValue));

    cards.add(createDashboardCard(
            "TOTAL SUBJECTS", dashboardSubjectsValue));

    cards.add(createDashboardCard(
            "MARKS RECORDED", dashboardMarksValue));

    cards.add(createDashboardCard(
            "ATTENDANCE RECORDS", dashboardAttendanceValue));

    // RECENT STUDENTS SECTION
    JPanel recordsPanel = new JPanel(new BorderLayout(0, 12));
    recordsPanel.setBackground(new Color(255, 253, 250));
    recordsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 215, 215)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
    ));

    JLabel recentTitle = new JLabel("Recent Student Records");
    recentTitle.setFont(new Font("Arial", Font.BOLD, 19));
    recentTitle.setForeground(new Color(91, 25, 45));

    JTable recentTable = new JTable(recentStudentModel);
    recentTable.setRowHeight(28);
    recentTable.setFont(new Font("Arial", Font.PLAIN, 13));
    recentTable.setFillsViewportHeight(true);

    recentTable.getTableHeader().setBackground(new Color(91, 25, 45));
    recentTable.getTableHeader().setForeground(Color.WHITE);
    recentTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));

    JScrollPane scrollPane = new JScrollPane(recentTable);
    scrollPane.setPreferredSize(new Dimension(700, 230));

    recordsPanel.add(recentTitle, BorderLayout.NORTH);
    recordsPanel.add(scrollPane, BorderLayout.CENTER);

    // MAIN CONTENT
    JPanel body = new JPanel(new BorderLayout(20, 20));
    body.setBackground(new Color(250, 246, 240));

    body.add(cards, BorderLayout.NORTH);
    body.add(recordsPanel, BorderLayout.CENTER);

    // FOOTER
    JLabel footer = new JLabel(
            "Manage  •  Monitor  •  Improve",
            JLabel.CENTER
    );
    footer.setFont(new Font("Arial", Font.ITALIC, 14));
    footer.setForeground(new Color(174, 103, 120));

    panel.add(banner, BorderLayout.NORTH);
    panel.add(body, BorderLayout.CENTER);
    panel.add(footer, BorderLayout.SOUTH);

    return panel;
}
    
    


// DASHBOARD SUMMARY CARD
JPanel createDashboardCard(String heading, JLabel valueLabel) {
    JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
    card.setBackground(new Color(255, 253, 250));

    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(174, 103, 120), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
    ));

    JLabel headingLabel = new JLabel(heading);
    headingLabel.setFont(new Font("Arial", Font.BOLD, 14));
    headingLabel.setForeground(new Color(91, 25, 45));


    valueLabel.setFont(new Font("Arial", Font.BOLD, 30));
    valueLabel.setForeground(new Color(75, 20, 38));

    card.add(headingLabel);
    card.add(valueLabel);

    return card;
}
    // STUDENT MANAGEMENT
JPanel studentsPanel() {
    JPanel panel = new JPanel(new BorderLayout());

    JTextField id = new JTextField(7);
    JTextField name = new JTextField(10);
    JTextField dept = new JTextField(8);
    JTextField year = new JTextField(4);

    JPanel form = new JPanel();

    form.add(new JLabel("ID:"));
    form.add(id);
    form.add(new JLabel("Name:"));
    form.add(name);
    form.add(new JLabel("Department:"));
    form.add(dept);
    form.add(new JLabel("Year:"));
    form.add(year);

    JButton add = new JButton("Add");
    JButton update = new JButton("Update");
    JButton delete = new JButton("Delete");
    JButton search = new JButton("Search");
    JButton clear = new JButton("Clear");

    form.add(add);
    form.add(update);
    form.add(delete);
    form.add(search);
    form.add(clear);

    JTable table = new JTable(studentModel);

    // ADD STUDENT
    add.addActionListener(e -> {
        try {
            String studentId = id.getText().trim();

            if (studentId.isEmpty()
                    || name.getText().trim().isEmpty()
                    || dept.getText().trim().isEmpty()
                    || year.getText().trim().isEmpty()) {
                throw new Exception("Fill all details.");
            }

            if (findStudent(studentId) != null) {
                throw new Exception("Student ID already exists.");
            }

            int y = Integer.parseInt(year.getText());

            if (y < 1 || y > 5) {
                throw new Exception("Enter a valid year.");
            }

            data.students.add(new Student(
                    studentId,
                    name.getText().trim(),
                    dept.getText().trim(),
                    y
            ));

            saveData();
            refreshAll();
            clearFields(id, name, dept, year);

            JOptionPane.showMessageDialog(this,
                    "Student added successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    });

    // UPDATE STUDENT
    update.addActionListener(e -> {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a student to update.");
            return;
        }

        try {
            String studentId =
                    studentModel.getValueAt(row, 0).toString();

            Student s = findStudent(studentId);

            if (s == null) return;

            if (name.getText().trim().isEmpty()
                    || dept.getText().trim().isEmpty()
                    || year.getText().trim().isEmpty()) {
                throw new Exception("Fill all details.");
            }

            int y = Integer.parseInt(year.getText());

            if (y < 1 || y > 5) {
                throw new Exception("Enter a valid year.");
            }

            s.name = name.getText().trim();
            s.department = dept.getText().trim();
            s.year = y;

            saveData();
            refreshAll();
            clearFields(id, name, dept, year);

            JOptionPane.showMessageDialog(this,
                    "Student updated successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter valid details.");
        }
    });

    // DELETE STUDENT
    delete.addActionListener(e -> {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Select a student.");
            return;
        }

        String studentId =
                studentModel.getValueAt(row, 0).toString();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this student?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            data.students.removeIf(s -> s.id.equals(studentId));
            data.marks.removeIf(m -> m.studentId.equals(studentId));
            data.attendance.removeIf(a -> a.studentId.equals(studentId));

            saveData();
            refreshAll();
            clearFields(id, name, dept, year);
        }
    });

    // SEARCH STUDENT
    search.addActionListener(e -> {
        String studentId = id.getText().trim();
        Student s = findStudent(studentId);

        if (s == null) {
            JOptionPane.showMessageDialog(this,
                    "Student not found.");
            return;
        }

        name.setText(s.name);
        dept.setText(s.department);
        year.setText(String.valueOf(s.year));
    });

    // CLEAR FIELDS
    clear.addActionListener(e ->
            clearFields(id, name, dept, year));

    // SELECT STUDENT FROM TABLE
    table.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()
                && table.getSelectedRow() != -1) {

            int row = table.getSelectedRow();

            id.setText(studentModel.getValueAt(row, 0).toString());
            name.setText(studentModel.getValueAt(row, 1).toString());
            dept.setText(studentModel.getValueAt(row, 2).toString());
            year.setText(studentModel.getValueAt(row, 3).toString());
        }
    });

    panel.add(form, BorderLayout.NORTH);
    panel.add(new JScrollPane(table), BorderLayout.CENTER);

    return panel;
}
    // SUBJECT MANAGEMENT
    JPanel subjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextField subject = new JTextField(15);
        JButton add = new JButton("Add Subject");
        JButton delete = new JButton("Delete Subject");

        JPanel top = new JPanel();
        top.add(new JLabel("Subject:"));
        top.add(subject);
        top.add(add);
        top.add(delete);

        JTable table = new JTable(subjectModel);

        add.addActionListener(e -> {
            String value = subject.getText().trim();

            if (value.isEmpty()) return;

            for (Subject s : data.subjects) {
                if (s.name.equalsIgnoreCase(value)) {
                    JOptionPane.showMessageDialog(this,
                            "Subject already exists.");
                    return;
                }
            }

            data.subjects.add(new Subject(value));
            subject.setText("");

            saveData();
            refreshAll();
        });

        delete.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row == -1) return;

            String value = subjectModel.getValueAt(row, 0).toString();

            data.subjects.removeIf(s -> s.name.equals(value));
            data.marks.removeIf(m -> m.subject.equals(value));

            saveData();
            refreshAll();
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // MARKS MANAGEMENT
    JPanel marksPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextField id = new JTextField(8);
        JTextField subject = new JTextField(10);
        JTextField marks = new JTextField(6);

        JButton add = new JButton("Save Marks");

        JPanel top = new JPanel();

        top.add(new JLabel("Student ID:"));
        top.add(id);
        top.add(new JLabel("Subject:"));
        top.add(subject);
        top.add(new JLabel("Marks:"));
        top.add(marks);
        top.add(add);

        JTable table = new JTable(markModel);

        add.addActionListener(e -> {
            try {
                String studentId = id.getText().trim();
                String subjectName = subject.getText().trim();

                if (findStudent(studentId) == null)
                    throw new Exception("Student not found.");

                boolean found = false;

                for (Subject s : data.subjects) {
                    if (s.name.equalsIgnoreCase(subjectName)) {
                        subjectName = s.name;
                        found = true;
                        break;
                    }
                }

                if (!found)
                    throw new Exception("Add the subject first.");

                double score = Double.parseDouble(marks.getText());

                if (score < 0 || score > 100)
                    throw new Exception("Marks must be between 0 and 100.");

                String finalSubject = subjectName;

                data.marks.removeIf(m ->
                        m.studentId.equals(studentId)
                                && m.subject.equals(finalSubject));

                data.marks.add(new Mark(studentId, subjectName, score));

                saveData();
                refreshAll();

                JOptionPane.showMessageDialog(this, "Marks saved!");

                id.setText("");
                subject.setText("");
                marks.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // ATTENDANCE
    JPanel attendancePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextField id = new JTextField(10);

        JComboBox<String> status = new JComboBox<>(
                new String[]{"Present", "Absent"});

        JButton record = new JButton("Record Attendance");

        JPanel top = new JPanel();

        top.add(new JLabel("Student ID:"));
        top.add(id);
        top.add(status);
        top.add(record);

        JTable table = new JTable(attendanceModel);

        record.addActionListener(e -> {
            String studentId = id.getText().trim();

            if (findStudent(studentId) == null) {
                JOptionPane.showMessageDialog(this, "Student not found.");
                return;
            }

            Attendance a = findAttendance(studentId);

            if (a == null) {
                a = new Attendance(studentId);
                data.attendance.add(a);
            }

            a.total++;

            if (status.getSelectedItem().equals("Present"))
                a.present++;

            saveData();
            refreshAll();
            id.setText("");
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // PERFORMANCE ANALYSIS
    JPanel analysisPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));

        totalLabel.setHorizontalAlignment(JLabel.CENTER);
        averageLabel.setHorizontalAlignment(JLabel.CENTER);
        highestLabel.setHorizontalAlignment(JLabel.CENTER);
        lowestLabel.setHorizontalAlignment(JLabel.CENTER);

        panel.add(totalLabel);
        panel.add(averageLabel);
        panel.add(highestLabel);
        panel.add(lowestLabel);

        return panel;
    }

    // REPORTS
    JPanel reportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JButton generate = new JButton("Generate Report");
        JButton save = new JButton("Export Report");

        JPanel top = new JPanel();
        top.add(generate);
        top.add(save);

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        generate.addActionListener(e -> generateReport());

        save.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("GradeSphere_Report.txt"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try (PrintWriter writer =
                             new PrintWriter(chooser.getSelectedFile())) {
                    writer.print(reportArea.getText());
                    JOptionPane.showMessageDialog(this, "Report exported!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Export failed.");
                }
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        return panel;
    }

    // REFRESH TABLES
    void refreshAll() {
        studentModel.setRowCount(0);

        for (Student s : data.students)
            studentModel.addRow(new Object[]{
                    s.id, s.name, s.department, s.year
            });

        subjectModel.setRowCount(0);

        for (Subject s : data.subjects)
            subjectModel.addRow(new Object[]{s.name});

        markModel.setRowCount(0);

        for (Mark m : data.marks)
            markModel.addRow(new Object[]{
                    m.studentId, m.subject, m.marks, grade(m.marks)
            });

        attendanceModel.setRowCount(0);

        for (Attendance a : data.attendance) {
            double percentage = 100.0 * a.present / a.total;

            attendanceModel.addRow(new Object[]{
                    a.studentId, a.present, a.total,
                    String.format("%.2f%%", percentage)
            });
        }
// UPDATE DASHBOARD SUMMARY CARDS
dashboardStudentsValue.setText(
        String.valueOf(data.students.size()));

dashboardSubjectsValue.setText(
        String.valueOf(data.subjects.size()));

dashboardMarksValue.setText(
        String.valueOf(data.marks.size()));

dashboardAttendanceValue.setText(
        String.valueOf(data.attendance.size()));

// UPDATE RECENT STUDENT RECORDS
recentStudentModel.setRowCount(0);

int start = Math.max(0, data.students.size() - 5);

for (int i = data.students.size() - 1; i >= start; i--) {

    Student s = data.students.get(i);

    recentStudentModel.addRow(new Object[]{
            s.id,
            s.name,
            s.department,
            s.year
    });
}

        refreshAnalysis();
    }

    // GRADE CALCULATION
    static String grade(double marks) {
        if (marks >= 90) return "O";
        if (marks >= 80) return "A+";
        if (marks >= 70) return "A";
        if (marks >= 60) return "B+";
        if (marks >= 50) return "B";
        return "F";
    }

    // ANALYSIS
    void refreshAnalysis() {
        double sum = 0;
        double high = -1;
        double low = 101;

        for (Mark m : data.marks) {
            sum += m.marks;
            high = Math.max(high, m.marks);
            low = Math.min(low, m.marks);
        }

        int count = data.marks.size();

        totalLabel.setText("Total Students: " + data.students.size());

        averageLabel.setText("Average Marks: " +
                (count == 0 ? "N/A" :
                        String.format("%.2f", sum / count)));

        highestLabel.setText("Highest Marks: " +
                (count == 0 ? "N/A" : String.valueOf(high)));

        lowestLabel.setText("Lowest Marks: " +
                (count == 0 ? "N/A" : String.valueOf(low)));
    }

    // REPORT GENERATION
    void generateReport() {
        StringBuilder report = new StringBuilder();

        report.append("         GRADESPHERE REPORT\n");
        report.append("====================================\n\n");

        report.append("Total Students: ")
                .append(data.students.size()).append("\n");

        report.append("Total Subjects: ")
                .append(data.subjects.size()).append("\n\n");

        for (Student s : data.students) {
            double sum = 0;
            int count = 0;

            report.append("Student: ").append(s.name)
                    .append(" (").append(s.id).append(")\n");

            for (Mark m : data.marks) {
                if (m.studentId.equals(s.id)) {
                    report.append(m.subject)
                            .append(": ").append(m.marks)
                            .append(" - ").append(grade(m.marks))
                            .append("\n");

                    sum += m.marks;
                    count++;
                }
            }

            report.append("Average: ")
                    .append(count == 0 ? "N/A" :
                            String.format("%.2f", sum / count))
                    .append("\n\n");
        }

        reportArea.setText(report.toString());
    }

    // FIND STUDENT
    Student findStudent(String id) {
        for (Student s : data.students) {
            if (s.id.equalsIgnoreCase(id))
                return s;
        }

        return null;
    }

    // FIND ATTENDANCE
    Attendance findAttendance(String id) {
        for (Attendance a : data.attendance) {
            if (a.studentId.equalsIgnoreCase(id))
                return a;
        }

        return null;
    }

    // CLEAR FIELDS
    void clearFields(JTextField... fields) {
        for (JTextField field : fields)
            field.setText("");
    }

    // LOAD DATA
    static DataStore loadData() {
        try (ObjectInputStream input =
                     new ObjectInputStream(
                             new FileInputStream("gradesphere.dat"))) {
            return (DataStore) input.readObject();

        } catch (Exception e) {
            return new DataStore();
        }
    }

    // SAVE DATA
    static void saveData() {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(
                             new FileOutputStream("gradesphere.dat"))) {
            output.writeObject(data);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Unable to save data.");
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
