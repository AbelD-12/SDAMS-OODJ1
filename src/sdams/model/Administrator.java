package sdams.model;

import sdams.enums.Role;
import sdams.ui.administrator.AdministratorDashboard;

public class Administrator extends User {

    public Administrator(String id, String name, String username,
                         String password, String email, String phone) {

        super(id, name, username, password, email, phone);
    }

    @Override
    public Role getRole() {
        return Role.ADMINISTRATOR;
    }

    @Override
    public void showDashboard() {
        AdministratorDashboard dashboard = new AdministratorDashboard();
        dashboard.setVisible(true);
    }
}