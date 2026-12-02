package sdams.ui.administrator;

import sdams.enums.Role;
import sdams.model.AttendanceOfficer;
import sdams.model.FacilitiesOfficer;
import sdams.model.Instructor;
import sdams.model.User;
import sdams.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageStaffPanel extends JPanel {

    private final UserService userService;

    private JTable staffTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public ManageStaffPanel(UserService userService) {

        this.userService = userService;

        setLayout(new BorderLayout(10, 10));

        setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        createTopPanel();
        createTable();
        createButtonPanel();

        loadStaff();
    }

    // =========================
    // TOP PANEL
    // =========================

    private void createTopPanel() {

        JPanel topPanel =
                new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel =
                new JLabel("Manage Staff");

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        JPanel searchPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JLabel searchLabel =
                new JLabel("Search:");

        searchField =
                new JTextField(20);

        JButton searchButton =
                new JButton("Search");

        searchButton.addActionListener(
                e -> searchStaff()
        );

        searchField.addActionListener(
                e -> searchStaff()
        );

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        topPanel.add(
                titleLabel,
                BorderLayout.WEST
        );

        topPanel.add(
                searchPanel,
                BorderLayout.EAST
        );

        add(
                topPanel,
                BorderLayout.NORTH
        );
    }

    // =========================
    // TABLE
    // =========================

    private void createTable() {

        String[] columns = {
                "ID",
                "Name",
                "Username",
                "Email",
                "Phone",
                "Role"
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

        staffTable =
                new JTable(tableModel);

        staffTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        staffTable.setRowHeight(25);

        JScrollPane scrollPane =
                new JScrollPane(staffTable);

        add(
                scrollPane,
                BorderLayout.CENTER
        );
    }

    // =========================
    // BUTTONS
    // =========================

    private void createButtonPanel() {

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(FlowLayout.RIGHT)
                );

        JButton addButton =
                new JButton("Add Staff");

        JButton updateButton =
                new JButton("Update");

        JButton deleteButton =
                new JButton("Delete");

        JButton refreshButton =
                new JButton("Refresh");

        addButton.addActionListener(
                e -> addStaff()
        );

        updateButton.addActionListener(
                e -> updateStaff()
        );

        deleteButton.addActionListener(
                e -> deleteStaff()
        );

        refreshButton.addActionListener(
                e -> loadStaff()
        );

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(
                buttonPanel,
                BorderLayout.SOUTH
        );
    }

    // =========================
    // LOAD STAFF
    // =========================

    private void loadStaff() {

        tableModel.setRowCount(0);

        List<User> allUsers =
                userService.getAll();

        for (User user : allUsers) {

            if (isManagedStaffRole(user.getRole())) {
                addUserToTable(user);
            }
        }
    }

    // =========================
    // CHECK STAFF ROLE
    // =========================

    private boolean isManagedStaffRole(Role role) {

        return role == Role.INSTRUCTOR
                || role == Role.FACILITIES_OFFICER
                || role == Role.ATTENDANCE_OFFICER;
    }

    // =========================
    // ADD USER TO TABLE
    // =========================

    private void addUserToTable(User user) {

        tableModel.addRow(
                new Object[]{
                        user.getId(),
                        user.getName(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getRole()
                }
        );
    }

    // =========================
    // SEARCH
    // =========================

    private void searchStaff() {

        String keyword =
                searchField.getText()
                        .trim()
                        .toLowerCase();

        tableModel.setRowCount(0);

        List<User> results =
                userService.search(keyword);

        for (User user : results) {

            if (isManagedStaffRole(user.getRole())) {
                addUserToTable(user);
            }
        }
    }

    // =========================
    // ADD STAFF
    // =========================

    private void addStaff() {

        JTextField idField =
                new JTextField();

        JTextField nameField =
                new JTextField();

        JTextField usernameField =
                new JTextField();

        JPasswordField passwordField =
                new JPasswordField();

        JTextField emailField =
                new JTextField();

        JTextField phoneField =
                new JTextField();

        JComboBox<Role> roleComboBox =
                new JComboBox<>(
                        new Role[]{
                                Role.INSTRUCTOR,
                                Role.FACILITIES_OFFICER,
                                Role.ATTENDANCE_OFFICER
                        }
                );

        JPanel panel =
                new JPanel(
                        new GridLayout(0, 2, 8, 8)
                );

        panel.add(new JLabel("ID:"));
        panel.add(idField);

        panel.add(new JLabel("Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        panel.add(new JLabel("Role:"));
        panel.add(roleComboBox);

        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Add Staff",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String id =
                idField.getText().trim();

        String name =
                nameField.getText().trim();

        String username =
                usernameField.getText().trim();

        String password =
                new String(
                        passwordField.getPassword()
                );

        String email =
                emailField.getText().trim();

        String phone =
                phoneField.getText().trim();

        Role role =
                (Role) roleComboBox.getSelectedItem();

        try {

            User newUser =
                    createStaffUser(
                            role,
                            id,
                            name,
                            username,
                            password,
                            email,
                            phone
                    );

            userService.add(newUser);

            JOptionPane.showMessageDialog(
                    this,
                    "Staff member added successfully."
            );

            loadStaff();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Unable to Add Staff",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================
    // CREATE STAFF USER
    // =========================

    private User createStaffUser(
            Role role,
            String id,
            String name,
            String username,
            String password,
            String email,
            String phone) {

        if (role == Role.INSTRUCTOR) {

            return new Instructor(
                    id,
                    name,
                    username,
                    password,
                    email,
                    phone
            );
        }

        if (role == Role.FACILITIES_OFFICER) {

            return new FacilitiesOfficer(
                    id,
                    name,
                    username,
                    password,
                    email,
                    phone
            );
        }

        if (role == Role.ATTENDANCE_OFFICER) {

            return new AttendanceOfficer(
                    id,
                    name,
                    username,
                    password,
                    email,
                    phone
            );
        }

        throw new IllegalArgumentException(
                "Invalid staff role."
        );
    }

    // =========================
    // UPDATE STAFF
    // =========================

    private void updateStaff() {

        int selectedRow =
                staffTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a staff member first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String id =
                tableModel
                        .getValueAt(selectedRow, 0)
                        .toString();

        User existing =
                userService.getById(id);

        if (existing == null
                || !isManagedStaffRole(existing.getRole())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Staff member not found."
            );

            return;
        }

        JTextField nameField =
                new JTextField(
                        existing.getName()
                );

        JTextField usernameField =
                new JTextField(
                        existing.getUsername()
                );

        JTextField passwordField =
                new JTextField(
                        existing.getPassword()
                );

        JTextField emailField =
                new JTextField(
                        existing.getEmail()
                );

        JTextField phoneField =
                new JTextField(
                        existing.getPhone()
                );

        JComboBox<Role> roleComboBox =
                new JComboBox<>(
                        new Role[]{
                                Role.INSTRUCTOR,
                                Role.FACILITIES_OFFICER,
                                Role.ATTENDANCE_OFFICER
                        }
                );

        roleComboBox.setSelectedItem(
                existing.getRole()
        );

        JPanel panel =
                new JPanel(
                        new GridLayout(0, 2, 8, 8)
                );

        panel.add(new JLabel("ID:"));
        panel.add(new JLabel(id));

        panel.add(new JLabel("Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        panel.add(new JLabel("Role:"));
        panel.add(roleComboBox);

        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Update Staff",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            Role role =
                    (Role) roleComboBox.getSelectedItem();

            User updated =
                    createStaffUser(
                            role,
                            id,
                            nameField.getText().trim(),
                            usernameField.getText().trim(),
                            passwordField.getText(),
                            emailField.getText().trim(),
                            phoneField.getText().trim()
                    );

            userService.update(updated);

            JOptionPane.showMessageDialog(
                    this,
                    "Staff member updated successfully."
            );

            loadStaff();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Unable to Update Staff",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================
    // DELETE STAFF
    // =========================

    private void deleteStaff() {

        int selectedRow =
                staffTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a staff member first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String id =
                tableModel
                        .getValueAt(selectedRow, 0)
                        .toString();

        String name =
                tableModel
                        .getValueAt(selectedRow, 1)
                        .toString();

        String role =
                tableModel
                        .getValueAt(selectedRow, 5)
                        .toString();

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete " + role + " "
                                + name
                                + " (" + id + ")?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (confirmation !=
                JOptionPane.YES_OPTION) {

            return;
        }

        try {

            userService.delete(id);

            JOptionPane.showMessageDialog(
                    this,
                    "Staff member deleted successfully."
            );

            loadStaff();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Unable to Delete Staff",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}