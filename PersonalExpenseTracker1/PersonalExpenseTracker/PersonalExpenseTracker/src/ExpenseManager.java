import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Backend manager class containing all business logic and file-handling
 * functions for the Personal Expense Tracker.
 */
public class ExpenseManager {
    private final List<Expense> expenses;
    private final String dataFilePath;
    private int nextId;

    public ExpenseManager(String dataFilePath) {
        this.expenses = new ArrayList<Expense>();
        this.dataFilePath = dataFilePath;
        this.nextId = 1;
        loadFromFile();
    }

    /**
     * Backend Function 1: Validates input and adds a new expense.
     */
    public Expense addExpense(String date, String category, String description, double amount) {
        if (date == null || date.trim().isEmpty()) {
            throw new IllegalArgumentException("Date cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        Expense expense = new Expense(
            nextId++,
            date.trim(),
            category.trim(),
            description.trim(),
            amount
        );
        expenses.add(expense);
        saveToFile();
        return expense;
    }

    /**
     * Backend Function 2: Deletes an expense by its unique ID.
     * Returns true if found and deleted, false otherwise.
     */
    public boolean deleteExpense(int id) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == id) {
                expenses.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    /**
     * Backend Function 3: Returns all stored expenses.
     */
    public List<Expense> getAllExpenses() {
        return new ArrayList<Expense>(expenses);
    }

    /**
     * Backend Function 4: Filters expenses by category.
     * If category is "All", returns all expenses.
     */
    public List<Expense> filterByCategory(String category) {
        return filterExpenses("All", category);
    }

    /**
     * Backend Function 4B: Filters expenses by both date and category.
     * Passing "All" or empty string skips that filter.
     */
    public List<Expense> filterExpenses(String date, String category) {
        boolean allDates = (date == null || date.trim().isEmpty() || date.equalsIgnoreCase("All"));
        boolean allCategories = (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("All"));

        List<Expense> filtered = new ArrayList<Expense>();
        for (Expense expense : expenses) {
            boolean dateMatches = allDates || expense.getDate().equals(date.trim());
            boolean categoryMatches = allCategories || expense.getCategory().equalsIgnoreCase(category.trim());
            if (dateMatches && categoryMatches) {
                filtered.add(expense);
            }
        }
        return filtered;
    }

    /**
     * Backend Function 5: Calculates the total amount for a given list of expenses.
     */
    public double calculateTotalAmount(List<Expense> list) {
        double total = 0.0;
        for (Expense expense : list) {
            total += expense.getAmount();
        }
        return total;
    }

    /**
     * Backend Function 6: Groups and sums expenses by category.
     */
    public Map<String, Double> getCategoryTotals() {
        Map<String, Double> totals = new LinkedHashMap<String, Double>();
        for (Expense expense : expenses) {
            String cat = expense.getCategory();
            double current = totals.containsKey(cat) ? totals.get(cat) : 0.0;
            totals.put(cat, current + expense.getAmount());
        }
        return totals;
    }

    /**
     * Backend Function 7: Finds the category with the highest total spending.
     */
    public String getTopSpendingCategory() {
        Map<String, Double> totals = getCategoryTotals();
        String topCategory = "None";
        double maxAmount = 0.0;
        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            if (entry.getValue() > maxAmount) {
                maxAmount = entry.getValue();
                topCategory = entry.getKey();
            }
        }
        return topCategory;
    }

    /**
     * Backend Function 8: Groups and sums expenses by date (newest date first)
     * so users can analyze daily spending trends.
     */
    public Map<String, Double> getDailyTotals() {
        Map<String, Double> dailyTotals = new TreeMap<String, Double>(Collections.reverseOrder());
        for (Expense expense : expenses) {
            String date = expense.getDate();
            double current = dailyTotals.containsKey(date) ? dailyTotals.get(date) : 0.0;
            dailyTotals.put(date, current + expense.getAmount());
        }
        return dailyTotals;
    }

    /**
     * Backend Function 9: Calculates average daily spending across all recorded days.
     */
    public double getAverageDailySpending() {
        Map<String, Double> dailyTotals = getDailyTotals();
        if (dailyTotals.isEmpty()) {
            return 0.0;
        }
        double total = calculateTotalAmount(expenses);
        return total / dailyTotals.size();
    }

    /**
     * Backend Function 10: Finds the single day with the highest total spending.
     */
    public String getHighestSpendingDay() {
        Map<String, Double> dailyTotals = getDailyTotals();
        String topDay = "None";
        double maxAmount = 0.0;
        for (Map.Entry<String, Double> entry : dailyTotals.entrySet()) {
            if (entry.getValue() > maxAmount) {
                maxAmount = entry.getValue();
                topDay = entry.getKey();
            }
        }
        return topDay;
    }

    /**
     * Backend Function 8: Saves all expenses to a CSV file so data persists.
     */
    private void saveToFile() {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(dataFilePath));
            for (Expense expense : expenses) {
                writer.write(expense.toCsvRow());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving expenses: " + e.getMessage());
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    /**
     * Backend Function 9: Loads saved expenses from the CSV file on startup.
     */
    private void loadFromFile() {
        File file = new File(dataFilePath);
        if (!file.exists()) {
            return;
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            int maxId = 0;
            while ((line = reader.readLine()) != null) {
                Expense expense = Expense.fromCsvRow(line);
                if (expense != null) {
                    expenses.add(expense);
                    if (expense.getId() > maxId) {
                        maxId = expense.getId();
                    }
                }
            }
            nextId = maxId + 1;
        } catch (IOException e) {
            System.err.println("Error loading expenses: " + e.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
