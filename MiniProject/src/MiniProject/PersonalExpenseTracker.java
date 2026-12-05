package MiniProject;

//public class MiniProject {
//
//}

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * A small GUI-based personal expense tracker.
 * Compile: javac PersonalExpenseTracker.java
 * Run:     java PersonalExpenseTracker
 */
public class PersonalExpenseTracker extends JFrame {
    private static final Path DATA_FILE = Paths.get("expenses.csv");

    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField descriptionField = new JTextField(16);
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "Food", "Transport", "Education", "Shopping", "Bills", "Entertainment", "Other"
    });
    private final JTextField amountField = new JTextField(10);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Date", "Description", "Category", "Amount"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable expenseTable = new JTable(tableModel);
    private final JLabel totalLabel = new JLabel("Total: 0.00");

    public PersonalExpenseTracker() {
        super("Personal Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 480);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Enter an expense"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        addField(form, c, 0, "Date (YYYY-MM-DD):", dateField);
        addField(form, c, 1, "Description:", descriptionField);
        addField(form, c, 2, "Category:", categoryBox);
        addField(form, c, 3, "Amount:", amountField);

        JButton addButton = new JButton("Add Expense");
        addButton.addActionListener(e -> addExpense());
        c.gridx = 4; c.gridy = 0; c.gridwidth = 1;
        form.add(addButton, c);

        expenseTable.setFillsViewportHeight(true);
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(expenseTable);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelected());
        JButton refreshButton = new JButton("Refresh Total");
        refreshButton.addActionListener(e -> updateTotal());
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        bottom.add(buttons, BorderLayout.WEST);
        totalLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 12));
        bottom.add(totalLabel, BorderLayout.EAST);

        setLayout(new BorderLayout(8, 8));
        add(form, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        loadExpenses();
        updateTotal();
    }

    private void addField(JPanel panel, GridBagConstraints c, int x, String label, JComponent field) {
        c.gridx = x; c.gridy = 0; c.gridwidth = 1;
        panel.add(new JLabel(label), c);
        c.gridx = x; c.gridy = 1;
        panel.add(field, c);
    }

    private void addExpense() {
        String date = dateField.getText().trim();
        String description = descriptionField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        double amount;
        try {
            LocalDate.parse(date);
            amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) throw new NumberFormatException();
        } catch (DateTimeParseException ex) {
            showError("Enter a valid date in YYYY-MM-DD format.");
            return;
        } catch (NumberFormatException ex) {
            showError("Enter an amount greater than zero (for example, 125.50).");
            return;
        }
        if (description.isEmpty()) {
            showError("Enter a short description for the expense.");
            return;
        }

        String[] row = {date, description, category, String.format(java.util.Locale.US, "%.2f", amount)};
        try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(toCsv(row));
            writer.newLine();
            tableModel.addRow(row);
            descriptionField.setText("");
            amountField.setText("");
            updateTotal();
        } catch (IOException ex) {
            showError("Could not save the expense: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        int viewRow = expenseTable.getSelectedRow();
        if (viewRow < 0) {
            showError("Select an expense in the table first.");
            return;
        }
        int row = expenseTable.convertRowIndexToModel(viewRow);
        tableModel.removeRow(row);
        if (!saveAllExpenses()) {
            loadExpenses();
            return;
        }
        updateTotal();
    }

    private void loadExpenses() {
        tableModel.setRowCount(0);
        if (!Files.exists(DATA_FILE)) return;
        try (BufferedReader reader = Files.newBufferedReader(DATA_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> values = parseCsv(line);
                if (values.size() == 4) {
                    tableModel.addRow(new Object[]{values.get(0), values.get(1), values.get(2), values.get(3)});
                }
            }
        } catch (IOException ex) {
            showError("Could not read the saved expenses: " + ex.getMessage());
        }
    }

    private boolean saveAllExpenses() {
        try (BufferedWriter writer = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                String[] row = new String[4];
                for (int col = 0; col < 4; col++) row[col] = String.valueOf(tableModel.getValueAt(r, col));
                writer.write(toCsv(row));
                writer.newLine();
            }
            return true;
        } catch (IOException ex) {
            showError("Could not update the expense file: " + ex.getMessage());
            return false;
        }
    }

    private void updateTotal() {
        YearMonth currentMonth = YearMonth.now();
        double total = 0;
        for (int r = 0; r < tableModel.getRowCount(); r++) {
            try {
                if (YearMonth.from(LocalDate.parse(String.valueOf(tableModel.getValueAt(r, 0)))).equals(currentMonth)) {
                    total += Double.parseDouble(String.valueOf(tableModel.getValueAt(r, 3)));
                }
            } catch (RuntimeException ignored) { /* Skip malformed rows in an edited data file. */ }
        }
        totalLabel.setText(String.format(java.util.Locale.US, "This month: %.2f", total));
    }

    private static String toCsv(String[] fields) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) result.append(',');
            String value = fields[i] == null ? "" : fields[i];
            result.append('"').append(value.replace("\"", "\"\"")).append('"');
        }
        return result.toString();
    }

    private static List<String> parseCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"'); i++;
                } else quoted = !quoted;
            } else if (ch == ',' && !quoted) {
                fields.add(value.toString()); value.setLength(0);
            } else value.append(ch);
        }
        fields.add(value.toString());
        return fields;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Expense Tracker", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PersonalExpenseTracker().setVisible(true));
    }
}