package sdams.ui.attendance;

import sdams.model.Attendance;
import sdams.service.AttendanceService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AttendanceRecordsPanel extends JPanel {

    private final AttendanceService attendanceService;

    private final JTextField txtSearch;
    private final JButton btnSearch;
    private final JButton btnClear;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AttendanceRecordsPanel() {

        attendanceService = new AttendanceService();

        setLayout(new BorderLayout(10, 10));

        add(
                UITheme.createTitle("Attendance Records"),
                BorderLayout.NORTH
        );

        JPanel mainPanel =
                new JPanel(new BorderLayout(10, 10));

        // =========================
        // SEARCH PANEL
        // =========================

        JPanel searchPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtSearch = new JTextField(20);

        btnSearch = new JButton("Search");

        btnClear = new JButton("Clear");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        mainPanel.add(
                searchPanel,
                BorderLayout.NORTH
        );

        // =========================
        // TABLE
        // =========================

        String[] columns = {
                "Attendance ID",
                "Class ID",
                "Student ID",
                "Status",
                "Date"
        };

        tableModel =
                new DefaultTableModel(columns, 0) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column) {

                        return false;
                    }
                };

        table = new JTable(tableModel);

        table.setRowHeight(28);

        JScrollPane scrollPane =
                new JScrollPane(table);

        mainPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        add(
                mainPanel,
                BorderLayout.CENTER
        );



        btnSearch.addActionListener(
                e -> searchRecords()
        );

        btnClear.addActionListener(
                e -> clearSearch()
        );

        txtSearch.addActionListener(
                e -> searchRecords()
        );

        // Load records when panel opens
        loadRecords();
    }



    private void loadRecords() {

        tableModel.setRowCount(0);

        List<Attendance> records =
                attendanceService.getAll();

        for (Attendance attendance : records) {

            addAttendanceToTable(attendance);
        }
    }

    // =========================
    // SEARCH RECORDS
    // =========================

    private void searchRecords() {

        String keyword =
                txtSearch.getText()
                        .trim()
                        .toLowerCase();

        if (keyword.isEmpty()) {

            loadRecords();
            return;
        }

        tableModel.setRowCount(0);

        List<Attendance> records =
                attendanceService.getAll();

        for (Attendance attendance : records) {

            boolean matches =
                    attendance.getAttendanceId()
                            .toLowerCase()
                            .contains(keyword)
                            || attendance.getClassId()
                            .toLowerCase()
                            .contains(keyword)
                            || attendance.getStudentId()
                            .toLowerCase()
                            .contains(keyword)
                            || attendance.getStatus()
                            .toString()
                            .toLowerCase()
                            .contains(keyword)
                            || attendance.getDate()
                            .toString()
                            .contains(keyword);

            if (matches) {

                addAttendanceToTable(attendance);
            }
        }
    }

    // =========================
    // CLEAR SEARCH
    // =========================

    private void clearSearch() {

        txtSearch.setText("");

        loadRecords();
    }



    private void addAttendanceToTable(
            Attendance attendance) {

        tableModel.addRow(
                new Object[]{
                        attendance.getAttendanceId(),
                        attendance.getClassId(),
                        attendance.getStudentId(),
                        attendance.getStatus(),
                        attendance.getDate()
                }
        );
    }
}