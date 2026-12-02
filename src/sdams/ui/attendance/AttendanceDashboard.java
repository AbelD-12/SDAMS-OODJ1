package sdams.ui.attendance;

import sdams.ui.common.BaseDashboard;

public class AttendanceDashboard extends BaseDashboard {

    public static final String MANAGE_ATTENDANCE = "Manage Attendance";
    public static final String ATTENDANCE_RECORDS = "Attendance Records";
    public static final String ATTENDANCE_REPORT = "Attendance Report";

    public AttendanceDashboard() {
        super();

        addMenuItem(
                MANAGE_ATTENDANCE,
                new ManageAttendancePanel()
        );

        addMenuItem(
                ATTENDANCE_RECORDS,
                new AttendanceRecordsPanel()
        );

        addMenuItem(
                ATTENDANCE_REPORT,
                new AttendanceReportPanel()
        );

        addLogoutButton();

        showPanel(MANAGE_ATTENDANCE);
    }
}