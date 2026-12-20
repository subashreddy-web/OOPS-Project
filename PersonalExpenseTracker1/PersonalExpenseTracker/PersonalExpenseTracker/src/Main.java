import javax.swing.SwingUtilities;

/**
 * Entry point for the Personal Expense Tracker application.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ExpenseManager manager = new ExpenseManager("expenses.csv");
                ExpenseTrackerGUI gui = new ExpenseTrackerGUI(manager);
                gui.setVisible(true);
            }
        });
    }
}
