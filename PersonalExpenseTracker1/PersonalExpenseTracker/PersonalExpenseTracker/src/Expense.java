/**
 * Model class representing a single expense record.
 */
public class Expense {
    private int id;
    private String date;
    private String category;
    private String description;
    private double amount;

    public Expense(int id, String date, String category, String description, double amount) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    public int getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    /**
     * Converts this expense into a CSV line for saving to file.
     * Replaces commas in text fields with spaces to keep CSV formatting safe.
     */
    public String toCsvRow() {
        String safeDate = date.replace(",", " ");
        String safeCategory = category.replace(",", " ");
        String safeDescription = description.replace(",", " ");
        return id + "," + safeDate + "," + safeCategory + "," + safeDescription + "," + amount;
    }

    /**
     * Parses a CSV line back into an Expense object.
     * Returns null if the line is invalid.
     */
    public static Expense fromCsvRow(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length < 5) {
            return null;
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            String date = parts[1].trim();
            String category = parts[2].trim();
            String description = parts[3].trim();
            double amount = Double.parseDouble(parts[4].trim());
            return new Expense(id, date, category, description, amount);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
