package sdams.ui.facilities;

import sdams.enums.ProblemStatus;
import sdams.model.FacilityProblem;
import sdams.model.User;
import sdams.service.FacilityProblemService;
import sdams.service.UserService;
import sdams.util.DataAccessException;
import sdams.util.InvalidInputException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class FacilityProblemsPanel extends JPanel {

    private final FacilityProblemService service = new FacilityProblemService();
    private final UserService users = new UserService();
    private final JTextField searchField = new JTextField(20);
    private final JTextField remarksField = new JTextField(24);
    private final JComboBox<ProblemStatus> statusBox = new JComboBox<>();
    private final JButton saveButton = new JButton("Save Changes");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Problem ID", "Instructor", "Facility", "Description", "Date", "Status", "Remarks"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public FacilityProblemsPanel() {
        setLayout(new BorderLayout(10, 10));
        JButton searchButton = new JButton("Search");
        JButton viewAllButton = new JButton("View All");
        JPanel searchBar = new JPanel();
        searchBar.add(new JLabel("Status, instructor or keyword"));
        searchBar.add(searchField);
        searchBar.add(searchButton);
        searchBar.add(viewAllButton);
        add(searchBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel editor = new JPanel();
        editor.add(new JLabel("Status"));
        editor.add(statusBox);
        editor.add(new JLabel("Remarks"));
        editor.add(remarksField);
        editor.add(saveButton);
        add(editor, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                loadSelection();
            }
        });
        searchButton.addActionListener(event -> runAction(this::loadProblems));
        searchField.addActionListener(event -> runAction(this::loadProblems));
        viewAllButton.addActionListener(event -> {
            searchField.setText("");
            runAction(this::loadProblems);
        });
        saveButton.addActionListener(event -> runAction(this::saveProgress));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                runAction(FacilityProblemsPanel.this::loadProblems);
            }
        });
        loadSelection();
    }

    private void loadProblems() {
        String term = searchField.getText().strip().toLowerCase(Locale.ROOT).replace('_', ' ');
        Map<String, String> names = new HashMap<>();
        for (User user : users.getAll()) {
            names.put(user.getId(), user.getName());
        }
        List<FacilityProblem> problems = service.getAll();
        table.clearSelection();
        model.setRowCount(0);
        for (FacilityProblem problem : problems) {
            String id = problem.getInstructorId();
            String instructor = names.containsKey(id) ? names.get(id) + " (" + id + ")" : id;
            String searchable = String.join(" ", problem.getId(), instructor, problem.getFacilityName(),
                    problem.getDescription(), problem.getStatus().name(), problem.getRemarks());
            if (searchable.toLowerCase(Locale.ROOT).replace('_', ' ').contains(term)) {
                model.addRow(new Object[]{problem.getId(), instructor, problem.getFacilityName(),
                        problem.getDescription(), problem.getDate(), problem.getStatus(), problem.getRemarks()});
            }
        }
    }

    private void loadSelection() {
        int row = table.getSelectedRow();
        boolean selected = row >= 0;
        statusBox.removeAllItems();
        statusBox.setEnabled(selected);
        remarksField.setEnabled(selected);
        saveButton.setEnabled(selected);
        remarksField.setText("");
        if (selected) {
            ProblemStatus current = (ProblemStatus) model.getValueAt(row, 5);
            statusBox.addItem(current);
            ProblemStatus next = FacilityProblemService.nextStatus(current);
            if (next != null) {
                statusBox.addItem(next);
            }
            remarksField.setText((String) model.getValueAt(row, 6));
        }
    }

    private void saveProgress() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            service.updateProgress((String) model.getValueAt(row, 0),
                    (ProblemStatus) statusBox.getSelectedItem(), remarksField.getText());
            loadProblems();
        }
    }

    private void runAction(Runnable action) {
        try {
            action.run();
        } catch (InvalidInputException | DataAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Facility Problems", JOptionPane.ERROR_MESSAGE);
        }
    }
}
