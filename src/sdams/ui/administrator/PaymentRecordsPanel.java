package sdams.ui.administrator;

import sdams.model.Payment;
import sdams.service.PaymentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PaymentRecordsPanel extends JPanel {

    private final PaymentService paymentService;

    private JTable paymentTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public PaymentRecordsPanel(PaymentService paymentService) {

        this.paymentService = paymentService;

        setLayout(new BorderLayout(10, 10));

        setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        createTopPanel();
        createTable();
        createButtonPanel();

        loadPayments();
    }

    // =========================
    // TOP PANEL
    // =========================

    private void createTopPanel() {

        JPanel topPanel =
                new JPanel(new BorderLayout(10, 10));

        JLabel titleLabel =
                new JLabel("Payment Records");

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
                e -> searchPayments()
        );

        searchField.addActionListener(
                e -> searchPayments()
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
                "Payment ID",
                "Student ID",
                "Booking ID",
                "Amount",
                "Method",
                "Status",
                "Date"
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

        paymentTable =
                new JTable(tableModel);

        paymentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        paymentTable.setRowHeight(25);

        JScrollPane scrollPane =
                new JScrollPane(paymentTable);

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

        JButton refreshButton =
                new JButton("Refresh");

        JButton viewButton =
                new JButton("View Details");

        refreshButton.addActionListener(
                e -> loadPayments()
        );

        viewButton.addActionListener(
                e -> viewPayment()
        );

        buttonPanel.add(viewButton);
        buttonPanel.add(refreshButton);

        add(
                buttonPanel,
                BorderLayout.SOUTH
        );
    }

    // =========================
    // LOAD PAYMENTS
    // =========================

    private void loadPayments() {

        tableModel.setRowCount(0);

        List<Payment> payments =
                paymentService.getAll();

        for (Payment payment : payments) {

            addPaymentToTable(payment);
        }
    }

    // =========================
    // ADD PAYMENT TO TABLE
    // =========================

    private void addPaymentToTable(
            Payment payment) {

        tableModel.addRow(
                new Object[]{
                        payment.getId(),
                        payment.getStudentId(),
                        payment.getBookingId(),
                        payment.getAmount(),
                        payment.getMethod(),
                        payment.getStatus(),
                        payment.getDate()
                }
        );
    }

    // =========================
    // SEARCH
    // =========================

    private void searchPayments() {

        String keyword =
                searchField.getText()
                        .trim()
                        .toLowerCase();

        tableModel.setRowCount(0);

        List<Payment> payments =
                paymentService.getAll();

        for (Payment payment : payments) {

            boolean match =
                    payment.getId()
                            .toLowerCase()
                            .contains(keyword)

                            || payment.getStudentId()
                            .toLowerCase()
                            .contains(keyword)

                            || payment.getBookingId()
                            .toLowerCase()
                            .contains(keyword)

                            || payment.getMethod()
                            .toLowerCase()
                            .contains(keyword)

                            || payment.getStatus()
                            .toString()
                            .toLowerCase()
                            .contains(keyword)

                            || payment.getDate()
                            .toLowerCase()
                            .contains(keyword);

            if (match) {

                addPaymentToTable(payment);
            }
        }
    }

    // =========================
    // VIEW PAYMENT
    // =========================

    private void viewPayment() {

        int selectedRow =
                paymentTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a payment first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String paymentId =
                tableModel
                        .getValueAt(
                                selectedRow,
                                0
                        )
                        .toString();

        Payment payment =
                paymentService.getById(paymentId);

        if (payment == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Payment record not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        String details =
                "Payment ID: "
                        + payment.getId()
                        + "\n\n"

                        + "Student ID: "
                        + payment.getStudentId()
                        + "\n\n"

                        + "Booking ID: "
                        + payment.getBookingId()
                        + "\n\n"

                        + "Amount: "
                        + payment.getAmount()
                        + "\n\n"

                        + "Payment Method: "
                        + payment.getMethod()
                        + "\n\n"

                        + "Status: "
                        + payment.getStatus()
                        + "\n\n"

                        + "Date: "
                        + payment.getDate();

        JOptionPane.showMessageDialog(
                this,
                details,
                "Payment Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}