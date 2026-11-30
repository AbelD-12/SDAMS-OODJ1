package sdams.ui.facilities;

import sdams.model.Equipment;
import sdams.service.EquipmentService;
import sdams.util.DataAccessException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

public class StockReportPanel extends JPanel {

    public static final int LOW_STOCK_THRESHOLD = 5;

    private final EquipmentService service = new EquipmentService();
    private final JTextField searchField = new JTextField(16);
    private final JLabel totals = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Equipment ID", "Name", "Category", "Quantity", "Condition", "Stock"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public StockReportPanel() {
        setLayout(new BorderLayout(10, 10));

        JButton searchButton = new JButton("Search");
        JButton viewAllButton = new JButton("View All");
        JPanel searchBar = new JPanel();
        searchBar.add(new JLabel("ID or name"));
        searchBar.add(searchField);
        searchBar.add(searchButton);
        searchBar.add(viewAllButton);
        add(searchBar, BorderLayout.NORTH);

        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component cell = super.prepareRenderer(renderer, row, column);
                if (!isCellSelected(row, column)) {
                    int quantity = (int) model.getValueAt(convertRowIndexToModel(row), 3);
                    cell.setBackground(quantity < LOW_STOCK_THRESHOLD ? new Color(255, 225, 173) : getBackground());
                    cell.setForeground(quantity < LOW_STOCK_THRESHOLD ? Color.BLACK : getForeground());
                }
                return cell;
            }
        };
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(totals, BorderLayout.SOUTH);

        searchButton.addActionListener(event -> loadStock());
        searchField.addActionListener(event -> loadStock());
        viewAllButton.addActionListener(event -> {
            searchField.setText("");
            loadStock();
        });
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                loadStock();
            }
        });
    }

    private void loadStock() {
        try {
            List<Equipment> items = service.search(searchField.getText());
            model.setRowCount(0);
            long units = 0;
            for (Equipment item : items) {
                int quantity = item.getQuantity();
                units += quantity;
                model.addRow(new Object[]{item.getId(), item.getName(), item.getCategory(),
                        quantity, item.getCondition(), quantity < LOW_STOCK_THRESHOLD ? "Low stock" : ""});
            }
            totals.setText("Items shown: " + items.size() + "   |   Total units shown: " + units);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stock Report", JOptionPane.ERROR_MESSAGE);
        }
    }
}
