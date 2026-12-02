package sdams.ui.attendance;

import sdams.enums.AttendanceStatus;
import sdams.enums.ClassStatus;
import sdams.model.Attendance;
import sdams.model.ClassSession;
import sdams.model.User;
import sdams.service.AttendanceService;
import sdams.service.BookingService;
import sdams.service.ClassService;
import sdams.service.UserService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ManageAttendancePanel extends JPanel {

    private final AttendanceService attendanceService;
    private final BookingService bookingService;
    private final ClassService classService;
    private final UserService userService;

    private JComboBox<ClassSession> classComboBox;
    private JTable attendanceTable;
    private DefaultTableModel tableModel;
    private JButton btnSave;

    private final List<String> studentIds = new ArrayList<>();

    public ManageAttendancePanel() {

        attendanceService = new AttendanceService();
        bookingService = new BookingService();
        classService = new ClassService();
        userService = new UserService();

        setLayout(new BorderLayout(10, 10));

        add(
                UITheme.createTitle("Manage Attendance"),
                BorderLayout.NORTH
        );

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        // =========================
        // CLASS SELECTOR
        // =========================

        JPanel classPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        JLabel lblClass = new JLabel("Select Class:");

        classComboBox = new JComboBox<>();

        classPanel.add(lblClass);
        classPanel.add(classComboBox);

        centerPanel.add(classPanel, BorderLayout.NORTH);

        // =========================
        // ATTENDANCE TABLE
        // =========================

        String[] columns = {
                "Student ID",
                "Student Name",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 2) {
                    return AttendanceStatus.class;
                }

                return String.class;
            }
        };

        attendanceTable = new JTable(tableModel);

        attendanceTable.setRowHeight(30);

        // Status dropdown
        JComboBox<AttendanceStatus> statusComboBox =
                new JComboBox<>(AttendanceStatus.values());

        attendanceTable.getColumnModel()
                .getColumn(2)
                .setCellEditor(
                        new DefaultCellEditor(statusComboBox)
                );

        // Center Student ID
        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        attendanceTable.getColumnModel()
                .getColumn(0)
                .setCellRenderer(centerRenderer);

        JScrollPane scrollPane =
                new JScrollPane(attendanceTable);

        centerPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        // =========================
        // SAVE BUTTON
        // =========================

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        btnSave = new JButton("Save Attendance");

        buttonPanel.add(btnSave);

        centerPanel.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        add(
                centerPanel,
                BorderLayout.CENTER
        );

        // =========================
        // EVENTS
        // =========================

        classComboBox.addActionListener(
                e -> loadStudents()
        );

        btnSave.addActionListener(
                e -> saveAttendance()
        );

        // Load classes when panel opens
        loadClasses();
    }

    // ============================================================
    // LOAD CLASSES
    // ============================================================

    private void loadClasses() {

        classComboBox.removeAllItems();

        for (ClassSession classSession :
                classService.getAll()) {


            if (classSession.getStatus()
                    == ClassStatus.CANCELLED) {
                continue;
            }


            if (classSession.getDate()
                    .isAfter(LocalDate.now())) {
                continue;
            }

            classComboBox.addItem(classSession);
        }

        if (classComboBox.getItemCount() > 0) {

            classComboBox.setSelectedIndex(0);

        } else {

            tableModel.setRowCount(0);
            studentIds.clear();
        }
    }

    // ============================================================
    // LOAD REGISTERED STUDENTS
    // ============================================================

    private void loadStudents() {

        tableModel.setRowCount(0);
        studentIds.clear();

        ClassSession selectedClass =
                (ClassSession) classComboBox.getSelectedItem();

        if (selectedClass == null) {
            return;
        }

        List<String> registeredStudents =
                bookingService.getRegisteredStudentIds(
                        selectedClass.getId()
                );

        for (String studentId :
                registeredStudents) {

            User student =
                    userService.getById(studentId);

            if (student == null) {
                continue;
            }

            studentIds.add(studentId);

            AttendanceStatus status =
                    getExistingStatus(
                            selectedClass.getId(),
                            studentId
                    );

            tableModel.addRow(
                    new Object[]{
                            studentId,
                            student.getName(),
                            status
                    }
            );
        }
    }

    // ============================================================
    // GET EXISTING ATTENDANCE
    // ============================================================

    private AttendanceStatus getExistingStatus(
            String classId,
            String studentId) {

        for (Attendance attendance :
                attendanceService.getByClass(classId)) {

            if (attendance.getStudentId()
                    .equals(studentId)) {

                return attendance.getStatus();
            }
        }

        /*
         * If attendance has not been recorded yet,
         * default to ABSENT.
         */
        return AttendanceStatus.ABSENT;
    }

    // ============================================================
    // SAVE ATTENDANCE
    // ============================================================

    private void saveAttendance() {

        ClassSession selectedClass =
                (ClassSession) classComboBox.getSelectedItem();

        if (selectedClass == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a class.",
                    "Attendance",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (studentIds.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are no registered and paid students for this class.",
                    "Attendance",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        try {

            // Finish editing the current dropdown
            if (attendanceTable.isEditing()) {

                attendanceTable
                        .getCellEditor()
                        .stopCellEditing();
            }

            for (int row = 0;
                 row < attendanceTable.getRowCount();
                 row++) {

                String studentId =
                        studentIds.get(row);

                AttendanceStatus status =
                        (AttendanceStatus)
                                tableModel.getValueAt(
                                        row,
                                        2
                                );

                if (status == null) {
                    status = AttendanceStatus.ABSENT;
                }

                attendanceService.record(
                        selectedClass.getId(),
                        studentId,
                        status
                );
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Attendance saved successfully.",
                    "Attendance",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Reload the table after saving
            loadStudents();

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Unable to Save Attendance",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
