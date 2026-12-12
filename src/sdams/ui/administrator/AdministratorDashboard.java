package sdams.ui.administrator;

import sdams.service.PaymentService;
import sdams.service.UserService;
import sdams.ui.common.BaseDashboard;

public class AdministratorDashboard extends BaseDashboard {

    private static final String MANAGE_STAFF =
            "Manage Staff";

    private static final String MANAGE_STUDENTS =
            "Manage Students";

    private static final String PAYMENT_RECORDS =
            "Payment Records";

    public AdministratorDashboard() {

        super();

        UserService userService =
                new UserService();

        PaymentService paymentService =
                new PaymentService();

        addMenuItem(
                MANAGE_STAFF,
                new ManageStaffPanel(userService)
        );

        addMenuItem(
                MANAGE_STUDENTS,
                new ManageStudentPanel(userService)
        );
        addMenuItem(
                "System Statistics",
                new SystemStatisticsPanel()
        );

        addMenuItem(
                PAYMENT_RECORDS,
                new PaymentRecordsPanel(paymentService)
        );

        addLogoutButton();

        showPanel(MANAGE_STAFF);
    }
}
