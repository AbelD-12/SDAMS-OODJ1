package sdams.ui.attendance;

import sdams.enums.AttendanceStatus;
import sdams.model.Attendance;
import sdams.service.AttendanceService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AttendanceReportPanel extends JPanel {

    private final AttendanceService attendanceService;

    private final JLabel presentValue;
    private final JLabel absentValue;
    private final JLabel lateValue;

    public AttendanceReportPanel() {

        attendanceService = new AttendanceService();

        setLayout(new BorderLayout(10, 10));

        add(
                UITheme.createTitle("Attendance Report"),
                BorderLayout.NORTH
        );

        // =========================
        // REPORT PANEL
        // =========================

        JPanel reportPanel =
                new JPanel(new GridLayout(3, 2, 10, 10));

        reportPanel.add(
                new JLabel("Present:")
        );

        presentValue = new JLabel("0");
        reportPanel.add(presentValue);

        reportPanel.add(
                new JLabel("Absent:")
        );

        absentValue = new JLabel("0");
        reportPanel.add(absentValue);

        reportPanel.add(
                new JLabel("Late:")
        );

        lateValue = new JLabel("0");
        reportPanel.add(lateValue);

        add(
                reportPanel,
                BorderLayout.CENTER
        );

        // =========================
        // REFRESH BUTTON
        // =========================

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(FlowLayout.RIGHT)
                );

        JButton refreshButton =
                new JButton("Refresh");

        refreshButton.addActionListener(
                e -> loadReport()
        );

        buttonPanel.add(refreshButton);

        add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        // Load report when panel opens
        loadReport();
    }

    // =========================
    // LOAD REPORT
    // =========================

    private void loadReport() {

        int present = 0;
        int absent = 0;
        int late = 0;

        List<Attendance> records =
                attendanceService.getAll();

        for (Attendance attendance : records) {

            AttendanceStatus status =
                    attendance.getStatus();

            if (status == AttendanceStatus.PRESENT) {

                present++;

            } else if (status == AttendanceStatus.ABSENT) {

                absent++;

            } else if (status == AttendanceStatus.LATE) {

                late++;
            }
        }

        presentValue.setText(
                String.valueOf(present)
        );

        absentValue.setText(
                String.valueOf(absent)
        );

        lateValue.setText(
                String.valueOf(late)
        );
    }
}