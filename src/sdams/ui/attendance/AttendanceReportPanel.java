package sdams.ui.attendance;

import sdams.ui.common.UITheme;

import javax.swing.*;
import java.awt.*;

public class AttendanceReportPanel extends JPanel {

    public AttendanceReportPanel() {
        setLayout(new BorderLayout(10, 10));

        add(UITheme.createTitle("Attendance Report"), BorderLayout.NORTH);

        JPanel reportPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        reportPanel.add(new JLabel("Present:"));
        reportPanel.add(new JLabel("0"));

        reportPanel.add(new JLabel("Absent:"));
        reportPanel.add(new JLabel("0"));

        reportPanel.add(new JLabel("Late:"));
        reportPanel.add(new JLabel("0"));

        add(reportPanel, BorderLayout.CENTER);
    }
}
