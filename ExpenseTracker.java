import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Vector;

public class ExpenseTracker {
    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField amountField;
    private JTextField dateField;
    private JComboBox<String> categoryBox;
    private JLabel totalExpenseLabel;
    private double totalExpense = 0.0;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String CSV_FILE = "expenses.csv";

    public ExpenseTracker() {
        frame = new JFrame("Personal Expense Tracker");
        frame.setSize(600, 400);
        frame.getContentPane().setBackground(Color.WHITE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        String[] columnNames = {"Amount", "Category", "Date"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        table.setBackground(Color.WHITE);
        table.setForeground(Color.darkGray);
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(Color.PINK);
        inputPanel.setLayout(new GridLayout(6, 2, 5, 5));
        
        inputPanel.add(new JLabel("Amount:"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        inputPanel.add(new JLabel("Category:"));
        categoryBox = new JComboBox<>(new String[]{"Food", "Transport", "Shopping", "Bills","Groceries", "Other"});
        inputPanel.add(categoryBox);
        
        inputPanel.add(new JLabel("Date (DD-MM-YYYY):"));
        dateField = new JTextField(LocalDate.now().format(DATE_FORMATTER));
        inputPanel.add(dateField);
        
        JButton addButton = new JButton("Add Expense");
        addButton.setBackground(Color.BLUE);
        addButton.setForeground(Color.cyan);
        addButton.addActionListener(e -> addExpense());
        inputPanel.add(addButton);
        
        JButton exportButton = new JButton("Export CSV");
        exportButton.setBackground(new Color(0, 100, 0)); // Dark Green
        exportButton.setForeground(new Color(144, 238, 144)); // Light Green
        exportButton.addActionListener(e -> exportToCSV());
        inputPanel.add(exportButton);
        
        JButton filterButton = new JButton("Filter by Date");
        filterButton.setBackground(new Color(204, 153, 0)); // Dark Yellow
        filterButton.setForeground(new Color(255, 255, 153)); // Light Yellow
        filterButton.addActionListener(e -> filterExpenses());
        inputPanel.add(filterButton);
        
        JButton weeklyButton = new JButton("Weekly Expense");
        weeklyButton.setBackground(new Color(138, 43, 226)); // Violet
        weeklyButton.setForeground(new Color(200, 162, 200)); // Lilac
        weeklyButton.addActionListener(e -> calculateWeeklyExpense());
        inputPanel.add(weeklyButton);
        
        JButton monthlyButton = new JButton("Monthly Expense");
        monthlyButton.addActionListener(e -> calculateMonthlyExpense());
        inputPanel.add(monthlyButton);
        
        frame.add(inputPanel, BorderLayout.NORTH);
        
        totalExpenseLabel = new JLabel("Total Expense: $0.00");
        totalExpenseLabel.setForeground(Color.RED);
        frame.add(totalExpenseLabel, BorderLayout.SOUTH);

        loadExpenses();
        frame.setVisible(true);
    }

    private void addExpense() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            String category = (String) categoryBox.getSelectedItem();
            String date = dateField.getText();
            
            LocalDate parsedDate;
            try {
                parsedDate = LocalDate.parse(date, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(frame, "Invalid date format. Please enter date as dd-MM-yyyy.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            tableModel.addRow(new Object[]{amount, category, date});
            totalExpense += amount;
            totalExpenseLabel.setText("Total Expense: $" + totalExpense);
            
            try (FileWriter writer = new FileWriter(CSV_FILE, true)) {
                writer.append(amount + "," + category + "," + date + "\n");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(frame, "Error saving to CSV file: " + e.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            }
            
            amountField.setText("");
            dateField.setText(LocalDate.now().format(DATE_FORMATTER));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void exportToCSV() {
        JOptionPane.showMessageDialog(frame, "Expenses already being saved to expenses.csv!");
    }

    private void loadExpenses() {
        try (BufferedReader reader = new BufferedReader(new FileReader(CSV_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 3) {
                    try {
                        double amount = Double.parseDouble(data[0]);
                        tableModel.addRow(new Object[]{amount, data[1], data[2]});
                        totalExpense += amount;
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping invalid entry: " + line);
                    }
                }
            }
            totalExpenseLabel.setText("Total Expense: $" + totalExpense);
        } catch (IOException e) {
            // No previous data
        }
    }
    
    private void filterExpenses() {
        String dateInput = JOptionPane.showInputDialog(frame, "Enter date (dd-MM-yyyy) to filter:");
        if (dateInput != null) {
            DefaultTableModel filteredModel = new DefaultTableModel(new String[]{"Amount", "Category", "Date"}, 0);
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 2).equals(dateInput)) {
                    filteredModel.addRow(new Object[]{
                            tableModel.getValueAt(i, 0),
                            tableModel.getValueAt(i, 1),
                            tableModel.getValueAt(i, 2)
                    });
                }
            }
            table.setModel(filteredModel);
        }
    }
    
    private void calculateWeeklyExpense() {
        JOptionPane.showMessageDialog(frame, "Weekly expense calculation feature coming soon!");
    }
    
    private void calculateMonthlyExpense() {
        JOptionPane.showMessageDialog(frame, "Monthly expense calculation feature coming soon!");
    }

    public static void main(String[] args) {
        new ExpenseTracker();
    }
}
