package sdams.ui.attendance;

import sdams.ui.common.UITheme;

import javax.swing.*;
import java.awt.*;

public class AttendanceRecordsPanel extends JPanel {

    public AttendanceRecordsPanel() {
        setLayout(new BorderLayout(10, 10));

        add(UITheme.createTitle("Attendance Records"), BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel();

        JTextField txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnClear = new JButton("Clear");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        mainPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {
                "Attendance ID",
                "Class ID",
                "Student ID",
                "Status",
                "Date"
        };

        JTable table = new JTable(
                new Object[][]{},
                columns
        );

        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }
}