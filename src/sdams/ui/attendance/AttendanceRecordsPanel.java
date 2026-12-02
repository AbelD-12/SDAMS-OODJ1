package sdams.ui.attendance;

import sdams.model.Attendance;
import sdams.model.ClassSession;
import sdams.service.AttendanceService;
import sdams.service.ClassService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AttendanceRecordsPanel extends JPanel {

    private final AttendanceService attendanceService;
    private final ClassService classService;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField searchField;
    private final JTextField instructorField;
    private final JTextField disciplineField;
    private final JComboBox<String> statusComboBox;
    private final JTextField dateField;

    public AttendanceRecordsPanel() {

        attendanceService = new AttendanceService();
        classService = new ClassService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = UITheme.createTitle("Attendance Records");

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(title, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        searchField = new JTextField(12);
        instructorField = new JTextField(12);
        disciplineField = new JTextField(12);
        dateField = new JTextField(10);

        statusComboBox = new JComboBox<>();

        statusComboBox.addItem("All");
        statusComboBox.addItem("PRESENT");
        statusComboBox.addItem("ABSENT");
        statusComboBox.addItem("LATE");

        gbc.gridx = 0;
        gbc.gridy = 0;
        filterPanel.add(new JLabel("Search:"), gbc);

        gbc.gridx = 1;
        filterPanel.add(searchField, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Instructor:"), gbc);

        gbc.gridx = 3;
        filterPanel.add(instructorField, gbc);

        gbc.gridx = 4;
        filterPanel.add(new JLabel("Discipline:"), gbc);

        gbc.gridx = 5;
        filterPanel.add(disciplineField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        filterPanel.add(new JLabel("Status:"), gbc);

        gbc.gridx = 1;
        filterPanel.add(statusComboBox, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Date:"), gbc);

        gbc.gridx = 3;
        filterPanel.add(dateField, gbc);

        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");

        gbc.gridx = 4;
        filterPanel.add(searchButton, gbc);

        gbc.gridx = 5;
        filterPanel.add(clearButton, gbc);

        topPanel.add(filterPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{
                        "Attendance ID",
                        "Student ID",
                        "Class ID",
                        "Instructor",
                        "Discipline",
                        "Status",
                        "Date"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setAutoCreateRowSorter(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        searchButton.addActionListener(event -> loadRecords());

        clearButton.addActionListener(event -> {
            searchField.setText("");
            instructorField.setText("");
            disciplineField.setText("");
            statusComboBox.setSelectedItem("All");
            dateField.setText("");
            loadRecords();
        });

        loadRecords();
    }

    private void loadRecords() {

        tableModel.setRowCount(0);

        String search = searchField.getText().trim().toLowerCase();
        String instructorSearch =
                instructorField.getText().trim().toLowerCase();
        String disciplineSearch =
                disciplineField.getText().trim().toLowerCase();
        String selectedStatus =
                String.valueOf(statusComboBox.getSelectedItem());
        String dateSearch =
                dateField.getText().trim().toLowerCase();

        List<Attendance> records = attendanceService.getAll();

        for (Attendance attendance : records) {

            String attendanceId = safeLower(attendance.getAttendanceId());
            String studentId = safeLower(attendance.getStudentId());
            String classId = safeLower(attendance.getClassId());
            String status = safeLower(String.valueOf(attendance.getStatus()));
            String attendanceDate =
                    safeLower(String.valueOf(attendance.getDate()));

            String instructorId = "";
            String disciplineName = "";

            ClassSession classSession =
                    classService.getById(attendance.getClassId());

            if (classSession != null) {

                if (classSession.getInstructorId() != null) {
                    instructorId =
                            safeLower(classSession.getInstructorId());
                }

                if (classSession.getDiscipline() != null) {
                    disciplineName =
                            safeLower(
                                    classSession.getDiscipline().toString()
                            );
                }
            }

            boolean matchesSearch =
                    search.isEmpty()
                            || attendanceId.contains(search)
                            || studentId.contains(search)
                            || classId.contains(search);

            boolean matchesInstructor =
                    instructorSearch.isEmpty()
                            || instructorId.contains(instructorSearch);

            boolean matchesDiscipline =
                    disciplineSearch.isEmpty()
                            || disciplineName.contains(disciplineSearch);

            boolean matchesStatus =
                    selectedStatus.equals("All")
                            || status.equalsIgnoreCase(selectedStatus);

            boolean matchesDate =
                    dateSearch.isEmpty()
                            || attendanceDate.contains(dateSearch);

            if (matchesSearch
                    && matchesInstructor
                    && matchesDiscipline
                    && matchesStatus
                    && matchesDate) {

                tableModel.addRow(new Object[]{
                        attendance.getAttendanceId(),
                        attendance.getStudentId(),
                        attendance.getClassId(),
                        classSession != null
                                ? classSession.getInstructorId()
                                : "",
                        classSession != null
                                ? classSession.getDiscipline()
                                : "",
                        attendance.getStatus(),
                        attendance.getDate()
                });
            }
        }
    }

    private String safeLower(String value) {
        return value == null ? "" : value.toLowerCase();
    }
}