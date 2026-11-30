package sdams.ui.facilities;

import sdams.enums.Role;
import sdams.ui.common.BaseDashboard;
import sdams.util.Session;

public class FacilitiesDashboard extends BaseDashboard {

    public FacilitiesDashboard() {
        if (Session.getCurrentUser().getRole() != Role.FACILITIES_OFFICER) {
            dispose();
            throw new IllegalStateException("Only Facilities Officers can open this dashboard.");
        }

        addMenuItem("Equipment Inventory", new EquipmentPanel());
        addMenuItem("Facility Problems", new FacilityProblemsPanel());
        addMenuItem("Stock Report", new StockReportPanel());
        addLogoutButton();
        showPanel("Equipment Inventory");
    }
}
