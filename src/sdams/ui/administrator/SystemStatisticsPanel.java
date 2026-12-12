package sdams.ui.administrator;

import sdams.enums.Role;
import sdams.model.Attendance;
import sdams.model.ClassSession;
import sdams.model.User;
import sdams.service.AttendanceService;
import sdams.service.ClassService;
import sdams.service.UserService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SystemStatisticsPanel extends JPanel {

    private final UserService userService;
    private final ClassService classService;
    private final AttendanceService attendanceService;

    private JLabel studentsValue;
    private JLabel instructorsValue;
    private JLabel facilitiesValue;
    private JLabel attendanceOfficersValue;
    private JLabel classesValue;
    private JLabel attendanceRecordsValue;

    public SystemStatisticsPanel() {

        userService = new UserService();
        classService = new ClassService();
        attendanceService = new AttendanceService();

        setLayout(new BorderLayout(10, 10));

        add(
                UITheme.createTitle("System Statistics"),
                BorderLayout.NORTH
        );

        JPanel statisticsPanel =
                new JPanel(new GridLayout(2, 3, 15, 15));

        studentsValue = createStatisticCard(
                statisticsPanel,
                "Total Students"
        );

        instructorsValue = createStatisticCard(
                statisticsPanel,
                "Total Instructors"
        );

        facilitiesValue = createStatisticCard(
                statisticsPanel,
                "Facilities Officers"
        );

        attendanceOfficersValue = createStatisticCard(
                statisticsPanel,
                "Attendance Officers"
        );

        classesValue = createStatisticCard(
                statisticsPanel,
                "Total Classes"
        );

        attendanceRecordsValue = createStatisticCard(
                statisticsPanel,
                "Attendance Records"
        );

        add(
                statisticsPanel,
                BorderLayout.CENTER
        );

        JButton refreshButton =
                new JButton("Refresh Statistics");

        refreshButton.addActionListener(
                e -> loadStatistics()
        );

        JPanel bottomPanel =
                new JPanel(
                        new FlowLayout(FlowLayout.RIGHT)
                );

        bottomPanel.add(refreshButton);

        add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        loadStatistics();
    }

    private JLabel createStatisticCard(
            JPanel parent,
            String title) {

        JPanel card =
                new JPanel(
                        new BorderLayout(5, 5)
                );

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.GRAY),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        JLabel titleLabel =
                new JLabel(
                        title,
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        16
                )
        );

        JLabel valueLabel =
                new JLabel(
                        "0",
                        SwingConstants.CENTER
                );

        valueLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        28
                )
        );

        card.add(
                titleLabel,
                BorderLayout.NORTH
        );

        card.add(
                valueLabel,
                BorderLayout.CENTER
        );

        parent.add(card);

        return valueLabel;
    }

    private void loadStatistics() {

        List<User> users =
                userService.getAll();

        int students = 0;
        int instructors = 0;
        int facilities = 0;
        int attendanceOfficers = 0;

        for (User user : users) {

            if (user.getRole() == Role.STUDENT) {
                students++;
            }

            else if (user.getRole() == Role.INSTRUCTOR) {
                instructors++;
            }

            else if (user.getRole() ==
                    Role.FACILITIES_OFFICER) {

                facilities++;
            }

            else if (user.getRole() ==
                    Role.ATTENDANCE_OFFICER) {

                attendanceOfficers++;
            }
        }

        List<ClassSession> classes =
                classService.getAll();

        List<Attendance> attendanceRecords =
                attendanceService.getAll();

        studentsValue.setText(
                String.valueOf(students)
        );

        instructorsValue.setText(
                String.valueOf(instructors)
        );

        facilitiesValue.setText(
                String.valueOf(facilities)
        );

        attendanceOfficersValue.setText(
                String.valueOf(attendanceOfficers)
        );

        classesValue.setText(
                String.valueOf(classes.size())
        );

        attendanceRecordsValue.setText(
                String.valueOf(attendanceRecords.size())
        );
    }
}
package sdams.ui.administrator;

import sdams.enums.Role;
import sdams.model.Attendance;
import sdams.model.ClassSession;
import sdams.model.User;
import sdams.service.AttendanceService;
import sdams.service.ClassService;
import sdams.service.UserService;
import sdams.ui.common.UITheme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

