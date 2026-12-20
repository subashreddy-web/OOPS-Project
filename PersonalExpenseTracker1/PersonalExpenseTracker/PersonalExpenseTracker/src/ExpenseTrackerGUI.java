import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Frontend GUI built with Java Swing.
 * Connects user interactions (buttons, dropdowns) to ExpenseManager backend functions.
 */
public class ExpenseTrackerGUI extends JFrame {
    private static final String[] CATEGORIES = {
        "Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Other"
    };

    private final ExpenseManager manager;

    private JTextField dateField;
    private JComboBox<String> categoryBox;
    private JTextField descriptionField;
    private JTextField amountField;
    private JComboBox<String> filterBox;

    private DefaultTableModel tableModel;
    private JTable expenseTable;

    private JLabel totalLabel;
    private JLabel countLabel;
    private JLabel topCategoryLabel;

    public ExpenseTrackerGUI(ExpenseManager manager) {
        this.manager = manager;
        applyLookAndFeel();
        initUI();
        refreshTable();
    }

    private void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void initUI() {
        setTitle("Personal Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 580);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(12, 12));
        rootPanel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        rootPanel.setBackground(new Color(245, 247, 250));
        setContentPane(rootPanel);

        // Header + Input Form
        JPanel topSection = new JPanel(new BorderLayout(10, 10));
        topSection.setOpaque(false);
        topSection.add(createHeaderPanel(), BorderLayout.NORTH);
        topSection.add(createInputPanel(), BorderLayout.CENTER);
        rootPanel.add(topSection, BorderLayout.NORTH);

        // Center Table
        rootPanel.add(createTablePanel(), BorderLayout.CENTER);

        // Bottom Filter + Summary + Actions
        rootPanel.add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(33, 64, 112));
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel("Personal Expense Tracker");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Track daily spending with Java Swing & Backend Logic");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(210, 224, 245));

        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subtitleLabel, BorderLayout.SOUTH);
        return header;
    }

    private JPanel createInputPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 232)),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        dateField = new JTextField(today, 10);
        categoryBox = new JComboBox<String>(CATEGORIES);
        descriptionField = new JTextField(16);
        amountField = new JTextField(10);

        JButton addButton = new JButton("Add Expense");
        addButton.setBackground(new Color(40, 130, 85));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddExpense();
            }
        });

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearInputs();
            }
        });

        // Row 0 labels & fields
        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        formPanel.add(dateField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.3;
        formPanel.add(categoryBox, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        formPanel.add(addButton, gbc);

        // Row 1 labels & fields
        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        formPanel.add(descriptionField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.3;
        formPanel.add(amountField, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        formPanel.add(clearButton, gbc);

        return formPanel;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"ID", "Date", "Category", "Description", "Amount"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        expenseTable = new JTable(tableModel);
        expenseTable.setRowHeight(24);
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expenseTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // Keep ID column compact
        expenseTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        expenseTable.getColumnModel().getColumn(0).setMaxWidth(60);

        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 232)));
        return scrollPane;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 8));
        bottomPanel.setOpaque(false);

        // Left: Filter & Buttons
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controlsPanel.setOpaque(false);

        controlsPanel.add(new JLabel("Filter by Category:"));
        filterBox = new JComboBox<String>();
        filterBox.addItem("All");
        for (String category : CATEGORIES) {
            filterBox.addItem(category);
        }
        filterBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        controlsPanel.add(filterBox);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setBackground(new Color(190, 60, 60));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDeleteExpense();
            }
        });
        controlsPanel.add(deleteButton);

        JButton summaryButton = new JButton("Category Summary");
        summaryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCategorySummary();
            }
        });
        controlsPanel.add(summaryButton);

        // Right: Live Totals
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 232)),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        countLabel = new JLabel("Entries: 0");
        topCategoryLabel = new JLabel("Top Category: None");
        totalLabel = new JLabel("Total: 0.00");
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalLabel.setForeground(new Color(33, 64, 112));

        statsPanel.add(countLabel);
        statsPanel.add(topCategoryLabel);
        statsPanel.add(totalLabel);

        bottomPanel.add(controlsPanel, BorderLayout.WEST);
        bottomPanel.add(statsPanel, BorderLayout.EAST);
        return bottomPanel;
    }

    /**
     * Reads form fields, validates amount, and delegates to ExpenseManager.addExpense().
     */
    private void handleAddExpense() {
        String date = dateField.getText();
        String category = (String) categoryBox.getSelectedItem();
        String description = descriptionField.getText();
        String amountText = amountField.getText().trim();

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid numeric amount (e.g., 250.50).",
                "Invalid Amount",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            manager.addExpense(date, category, description, amount);
            clearInputs();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Reads selected row ID from JTable and delegates to ExpenseManager.deleteExpense().
     */
    private void handleDeleteExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an expense row from the table first.",
                "No Row Selected",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int id = (Integer) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete expense #" + id + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteExpense(id);
            refreshTable();
        }
    }

    /**
     * Calls backend filterByCategory(), calculateTotalAmount(), and getTopSpendingCategory()
     * to update the table and summary labels.
     */
    private void refreshTable() {
        String selectedFilter = (String) filterBox.getSelectedItem();
        List<Expense> visibleExpenses = manager.filterByCategory(selectedFilter);

        tableModel.setRowCount(0);
        for (Expense expense : visibleExpenses) {
            tableModel.addRow(new Object[]{
                expense.getId(),
                expense.getDate(),
                expense.getCategory(),
                expense.getDescription(),
                String.format("%.2f", expense.getAmount())
            });
        }

        double total = manager.calculateTotalAmount(visibleExpenses);
        countLabel.setText("Entries: " + visibleExpenses.size());
        topCategoryLabel.setText("Top Category: " + manager.getTopSpendingCategory());
        totalLabel.setText(String.format("Total: %.2f", total));
    }

    private void showCategorySummary() {
        Map<String, Double> totals = manager.getCategoryTotals();
        if (totals.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No expenses recorded yet.",
                "Category Summary",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        StringBuilder sb = new StringBuilder("Spending by Category:\n\n");
        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            sb.append(String.format("%-15s : %.2f%n", entry.getKey(), entry.getValue()));
        }

        JOptionPane.showMessageDialog(
            this,
            sb.toString(),
            "Category Summary",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void clearInputs() {
        descriptionField.setText("");
        amountField.setText("");
        descriptionField.requestFocus();
    }
}
