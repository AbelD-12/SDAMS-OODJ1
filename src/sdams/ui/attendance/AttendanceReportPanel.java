package sdams.ui.attendance;

import sdams.enums.AttendanceStatus;
import sdams.model.Attendance;
import sdams.service.AttendanceService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AttendanceReportPanel extends JPanel {

    private final AttendanceService attendanceService;

    private final JLabel totalLabel;
    private final JLabel presentLabel;
    private final JLabel absentLabel;
    private final JLabel lateLabel;

    private final DefaultTableModel studentModel;
    private final DefaultTableModel classModel;

    public AttendanceReportPanel() {

        attendanceService = new AttendanceService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = UITheme.createTitle("Attendance Report");

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 20, 10)
        );

        totalLabel = new JLabel("Total: 0");
        presentLabel = new JLabel("Present: 0");
        absentLabel = new JLabel("Absent: 0");
        lateLabel = new JLabel("Late: 0");

        summaryPanel.add(totalLabel);
        summaryPanel.add(presentLabel);
        summaryPanel.add(absentLabel);
        summaryPanel.add(lateLabel);

        topPanel.add(summaryPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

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

        JButton refreshButton = new JButton("Refresh Report");
        refreshButton.addActionListener(e -> loadReport());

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
                        "Total"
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

        totalLabel.setText("Total: " + total);
        presentLabel.setText("Present: " + present);
        absentLabel.setText("Absent: " + absent);
        lateLabel.setText("Late: " + late);
    }

    private void loadStudentSummary() {

        studentModel.setRowCount(0);

        Map<String, int[]> summaries =
                attendanceService.summaryByStudent();

        addSummaryRows(studentModel, summaries);
    }

    private void loadClassSummary() {

        classModel.setRowCount(0);

        Map<String, int[]> summaries =
                attendanceService.summaryByClass();

        addSummaryRows(classModel, summaries);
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

            model.addRow(new Object[]{
                    id,
                    present,
                    absent,
                    late,
                    total
            });
        }
    }
}