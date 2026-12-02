package sdams.ui.administrator;

import sdams.enums.Role;
import sdams.model.Student;
import sdams.model.User;
import sdams.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageStudentPanel extends JPanel {

    private final UserService userService;

    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public ManageStudentPanel(UserService userService) {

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

        loadStudents();
    }

    // =========================
    // TOP PANEL
    // =========================

    private void createTopPanel() {

        JPanel topPanel =
                new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel =
                new JLabel("Manage Students");

        titleLabel.setFont(
                new Font(
                        "Arial",
                        Font.BOLD,
                        22
                )
        );

        JPanel searchPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT
                        )
                );

        JLabel searchLabel =
                new JLabel("Search:");

        searchField =
                new JTextField(20);

        JButton searchButton =
                new JButton("Search");

        searchButton.addActionListener(
                e -> searchStudents()
        );

        searchField.addActionListener(
                e -> searchStudents()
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
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {
                        return false;
                    }
                };

        studentTable =
                new JTable(tableModel);

        studentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        studentTable.setRowHeight(25);

        JScrollPane scrollPane =
                new JScrollPane(studentTable);

        add(
                scrollPane,
                BorderLayout.CENTER
        );
    }

    // =========================
    // BUTTON PANEL
    // =========================

    private void createButtonPanel() {

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT
                        )
                );

        JButton addButton =
                new JButton("Add Student");

        JButton updateButton =
                new JButton("Update");

        JButton deleteButton =
                new JButton("Delete");

        JButton refreshButton =
                new JButton("Refresh");

        addButton.addActionListener(
                e -> addStudent()
        );

        updateButton.addActionListener(
                e -> updateStudent()
        );

        deleteButton.addActionListener(
                e -> deleteStudent()
        );

        refreshButton.addActionListener(
                e -> loadStudents()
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
    // LOAD STUDENTS
    // =========================

    private void loadStudents() {

        tableModel.setRowCount(0);

        List<User> students =
                userService.getByRole(
                        Role.STUDENT
                );

        for (User user : students) {

            addStudentToTable(user);
        }
    }

    // =========================
    // ADD TO TABLE
    // =========================

    private void addStudentToTable(User user) {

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

    private void searchStudents() {

        String keyword =
                searchField.getText().trim();

        tableModel.setRowCount(0);

        List<User> results =
                userService.search(keyword);

        for (User user : results) {

            if (user.getRole() ==
                    Role.STUDENT) {

                addStudentToTable(user);
            }
        }
    }

    // =========================
    // ADD STUDENT
    // =========================

    private void addStudent() {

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

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                0,
                                2,
                                8,
                                8
                        )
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

        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Add Student",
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

        try {

            Student student =
                    new Student(
                            id,
                            name,
                            username,
                            password,
                            email,
                            phone
                    );

            userService.add(student);

            JOptionPane.showMessageDialog(
                    this,
                    "Student added successfully."
            );

            loadStudents();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Unable to Add Student",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================
    // UPDATE STUDENT
    // =========================

    private void updateStudent() {

        int selectedRow =
                studentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String id =
                tableModel
                        .getValueAt(
                                selectedRow,
                                0
                        )
                        .toString();

        User existing =
                userService.getById(id);

        if (existing == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Student not found."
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

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                0,
                                2,
                                8,
                                8
                        )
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

        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Update Student",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            Student updated =
                    new Student(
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
                    "Student updated successfully."
            );

            loadStudents();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Unable to Update Student",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================
    // DELETE STUDENT
    // =========================

    private void deleteStudent() {

        int selectedRow =
                studentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String id =
                tableModel
                        .getValueAt(
                                selectedRow,
                                0
                        )
                        .toString();

        String name =
                tableModel
                        .getValueAt(
                                selectedRow,
                                1
                        )
                        .toString();

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete student "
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
                    "Student deleted successfully."
            );

            loadStudents();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Unable to Delete Student",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}