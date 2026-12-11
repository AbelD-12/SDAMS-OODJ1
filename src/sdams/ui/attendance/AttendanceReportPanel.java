package sdams.ui.attendance;

import sdams.enums.AttendanceStatus;
import sdams.model.Attendance;
import sdams.service.AttendanceService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AttendanceReportPanel extends JPanel {

    private final AttendanceService attendanceService;

    private final JLabel totalLabel;
    private final JLabel presentLabel;
    private final JLabel absentLabel;
    private final JLabel lateLabel;
    private final JLabel warningLabel;

    private final JTextField studentFilterField;
    private final JTextField classFilterField;

    private final DefaultTableModel studentModel;
    private final DefaultTableModel classModel;

    public AttendanceReportPanel() {

        attendanceService = new AttendanceService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = UITheme.createTitle("Attendance Report");

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);

        // Filter panel
        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        filterPanel.add(new JLabel("Student:"));

        studentFilterField = new JTextField(12);
        filterPanel.add(studentFilterField);

        filterPanel.add(new JLabel("Class ID:"));

        classFilterField = new JTextField(12);
        filterPanel.add(classFilterField);

        JButton applyFilterButton = new JButton("Apply Filter");
        JButton clearFilterButton = new JButton("Clear");

        filterPanel.add(applyFilterButton);
        filterPanel.add(clearFilterButton);

        topPanel.add(filterPanel, BorderLayout.CENTER);

        // Summary panel
        JPanel summaryPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 20, 10)
        );

        totalLabel = new JLabel("Total: 0");
        presentLabel = new JLabel("Present: 0");
        absentLabel = new JLabel("Absent: 0");
        lateLabel = new JLabel("Late: 0");
        warningLabel = new JLabel("Low Attendance: 0");

        summaryPanel.add(totalLabel);
        summaryPanel.add(presentLabel);
        summaryPanel.add(absentLabel);
        summaryPanel.add(lateLabel);
        summaryPanel.add(warningLabel);

        topPanel.add(summaryPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Tables
        studentModel = createTableModel();
        classModel = createTableModel();

        JTable studentTable = new JTable(studentModel);
        JTable classTable = new JTable(classModel);

        studentTable.setAutoCreateRowSorter(true);
        classTable.setAutoCreateRowSorter(true);

        JPanel studentPanel = new JPanel(new BorderLayout(5, 5));

        studentPanel.add(
                new JLabel("Summary by Student"),
                BorderLayout.NORTH
        );

        studentPanel.add(
                new JScrollPane(studentTable),
                BorderLayout.CENTER
        );

        JPanel classPanel = new JPanel(new BorderLayout(5, 5));

        classPanel.add(
                new JLabel("Summary by Class"),
                BorderLayout.NORTH
        );

        classPanel.add(
                new JScrollPane(classTable),
                BorderLayout.CENTER
        );

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                studentPanel,
                classPanel
        );

        splitPane.setResizeWeight(0.5);

        add(splitPane, BorderLayout.CENTER);

        // Buttons
        JButton refreshButton = new JButton("Refresh Report");

        refreshButton.addActionListener(e -> loadReport());

        applyFilterButton.addActionListener(e -> loadFilteredReport());

        clearFilterButton.addActionListener(e -> {
            studentFilterField.setText("");
            classFilterField.setText("");
            loadReport();
        });

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);

        loadReport();
    }

    private DefaultTableModel createTableModel() {

        return new DefaultTableModel(
                new Object[]{
                        "ID",
                        "Present",
                        "Absent",
                        "Late",
                        "Total",
                        "Attendance %"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void loadReport() {

        loadOverallSummary();
        loadStudentSummary();
        loadClassSummary();
    }

    private void loadFilteredReport() {

        String studentFilter = studentFilterField.getText().trim();
        String classFilter = classFilterField.getText().trim();

        List<Attendance> records = attendanceService.search(
                studentFilter,
                classFilter,
                "",
                null,
                null
        );

        loadFilteredOverallSummary(records);
        loadFilteredStudentSummary(records);
        loadFilteredClassSummary(records);
    }

    private void loadOverallSummary() {

        int total = 0;
        int present = 0;
        int absent = 0;
        int late = 0;

        List<Attendance> records = attendanceService.getAll();

        for (Attendance attendance : records) {

            total++;

            AttendanceStatus status = attendance.getStatus();

            if (status == AttendanceStatus.PRESENT) {
                present++;
            } else if (status == AttendanceStatus.ABSENT) {
                absent++;
            } else if (status == AttendanceStatus.LATE) {
                late++;
            }
        }

        updateSummaryLabels(total, present, absent, late);
    }

    private void loadFilteredOverallSummary(
            List<Attendance> records) {

        int total = 0;
        int present = 0;
        int absent = 0;
        int late = 0;

        for (Attendance attendance : records) {

            total++;

            AttendanceStatus status = attendance.getStatus();

            if (status == AttendanceStatus.PRESENT) {
                present++;
            } else if (status == AttendanceStatus.ABSENT) {
                absent++;
            } else if (status == AttendanceStatus.LATE) {
                late++;
            }
        }

        updateSummaryLabels(total, present, absent, late);
    }

    private void updateSummaryLabels(
            int total,
            int present,
            int absent,
            int late) {

        totalLabel.setText("Total: " + total);
        presentLabel.setText("Present: " + present);
        absentLabel.setText("Absent: " + absent);
        lateLabel.setText("Late: " + late);
    }

    private void loadStudentSummary() {

        studentModel.setRowCount(0);

        Map<String, int[]> summaries =
                attendanceService.summaryByStudent();

        updateLowAttendanceWarning(summaries);

        addSummaryRows(studentModel, summaries);
    }

    private void loadFilteredStudentSummary(
            List<Attendance> records) {

        studentModel.setRowCount(0);

        Map<String, int[]> summaries =
                createStudentSummary(records);

        updateLowAttendanceWarning(summaries);

        addSummaryRows(studentModel, summaries);
    }

    private void loadClassSummary() {

        classModel.setRowCount(0);

        Map<String, int[]> summaries =
                attendanceService.summaryByClass();

        addSummaryRows(classModel, summaries);
    }

    private void loadFilteredClassSummary(
            List<Attendance> records) {

        classModel.setRowCount(0);

        Map<String, int[]> summaries =
                createClassSummary(records);

        addSummaryRows(classModel, summaries);
    }

    private Map<String, int[]> createStudentSummary(
            List<Attendance> records) {

        Map<String, int[]> summary = new LinkedHashMap<>();

        for (Attendance attendance : records) {

            int[] counts = summary.computeIfAbsent(
                    attendance.getStudentId(),
                    key -> new int[3]
            );

            addStatusCount(
                    counts,
                    attendance.getStatus()
            );
        }

        return summary;
    }

    private Map<String, int[]> createClassSummary(
            List<Attendance> records) {

        Map<String, int[]> summary = new LinkedHashMap<>();

        for (Attendance attendance : records) {

            int[] counts = summary.computeIfAbsent(
                    attendance.getClassId(),
                    key -> new int[3]
            );

            addStatusCount(
                    counts,
                    attendance.getStatus()
            );
        }

        return summary;
    }

    private void updateLowAttendanceWarning(
            Map<String, int[]> summaries) {

        int lowAttendanceCount = 0;

        for (int[] counts : summaries.values()) {

            int present = counts.length > 0 ? counts[0] : 0;
            int absent = counts.length > 1 ? counts[1] : 0;
            int late = counts.length > 2 ? counts[2] : 0;

            int total = present + absent + late;

            double percentage = 0.0;

            if (total > 0) {
                percentage =
                        ((double) (present + late) / total) * 100;
            }

            if (percentage < 75.0) {
                lowAttendanceCount++;
            }
        }

        warningLabel.setText(
                "Low Attendance: " + lowAttendanceCount
        );
    }

    private void addSummaryRows(
            DefaultTableModel model,
            Map<String, int[]> summaries) {

        for (Map.Entry<String, int[]> entry : summaries.entrySet()) {

            String id = entry.getKey();
            int[] counts = entry.getValue();

            int present = counts.length > 0 ? counts[0] : 0;
            int absent = counts.length > 1 ? counts[1] : 0;
            int late = counts.length > 2 ? counts[2] : 0;

            int total = present + absent + late;

            double attendancePercentage = 0.0;

            if (total > 0) {
                attendancePercentage =
                        ((double) (present + late) / total) * 100;
            }

            model.addRow(new Object[]{
                    id,
                    present,
                    absent,
                    late,
                    total,
                    String.format(
                            "%.2f%%",
                            attendancePercentage
                    )
            });
        }
    }

    private void addStatusCount(
            int[] counts,
            AttendanceStatus status) {

        if (status == AttendanceStatus.PRESENT) {
            counts[0]++;
        } else if (status == AttendanceStatus.ABSENT) {
            counts[1]++;
        } else if (status == AttendanceStatus.LATE) {
            counts[2]++;
        }
    }
}
