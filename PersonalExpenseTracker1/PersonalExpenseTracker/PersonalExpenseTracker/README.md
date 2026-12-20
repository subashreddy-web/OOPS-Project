# Personal Expense Tracker (Java Swing)

A desktop Graphical User Interface (GUI) application built in Java (Swing) with a cleanly separated backend layer for managing daily expenses.

## Project Structure

- `src/Main.java` — Desktop Swing entry point (`main` method). Launches the desktop window GUI on Swing's Event Dispatch Thread (`SwingUtilities.invokeLater`).
- `src/WebMain.java` — Browser GUI entry point using Java's built-in `HttpServer`. Serves the web GUI at `http://localhost:8080` and connects directly to `ExpenseManager`.
- `src/Expense.java` — **Model class** representing one expense (`id`, `date`, `category`, `description`, `amount`) plus CSV conversion helpers (`toCsvRow()`, `fromCsvRow()`).
- `src/ExpenseManager.java` — **Backend class** containing all core Java functions (adding, deleting, filtering, calculating totals, category summaries, and saving/loading `expenses.csv`).
- `src/ExpenseTrackerGUI.java` — **Desktop Frontend GUI class** built with Java Swing (`JFrame`, `JTable`, `JTextField`, `JComboBox`, `JButton`, `ActionListener`) that calls `ExpenseManager` functions.

## How to Compile and Run

Open a terminal inside the `PersonalExpenseTracker` folder (requires Java JDK 8 or higher):

```bash
mkdir out
javac -d out src/*.java
```

### Option A: Browser GUI (gives you a URL to open)
```bash
java -cp out WebMain
```
Then open **`http://localhost:8080`** in any web browser.

### Option B: Desktop Swing Window GUI
```bash
java -cp out Main
```

Or open the `PersonalExpenseTracker` folder in IntelliJ IDEA, Eclipse, NetBeans, or VS Code (with Java Extension Pack) and run `WebMain.java` (for browser URL) or `Main.java` (for desktop window).

---

## How to Explain the Backend Java Functions to Your Teacher (Ma'am)

### 1. Start with the Overall Architecture (30 seconds)
> "Ma'am, I separated the project into **Frontend (GUI)** and **Backend (Logic)** so the code is clean and modular:
> - `Expense.java` is the **data model** (blueprint for one expense).
> - `ExpenseManager.java` is the **backend** where all Java functions live.
> - `ExpenseTrackerGUI.java` is the **Java Swing interface** that collects user input and calls the backend functions."

### 2. Explain Each Backend Function in `ExpenseManager.java`

1. **`addExpense(date, category, description, amount)`**
   - **What it does:** Checks that no field is empty and `amount > 0` (input validation). If valid, creates a new `Expense` object with an auto-incremented `nextId`, adds it to an `ArrayList<Expense>`, and calls `saveToFile()`.
   - **Why it matters:** Keeps invalid data out and ensures every expense has a unique ID.

2. **`deleteExpense(id)`**
   - **What it does:** Loops through the `ArrayList<Expense>` to match the selected `id`, removes that item, updates `expenses.csv` via `saveToFile()`, and returns `true` or `false`.

3. **`filterByCategory(category)`**
   - **What it does:** If `"All"` is selected, returns all expenses; otherwise loops through `expenses` and collects only the items whose category matches into a new list.

4. **`calculateTotalAmount(list)`**
   - **What it does:** Uses a `for-each` loop to add up `expense.getAmount()` for whichever list is currently displayed (all expenses or filtered category) and returns the `double` total.

5. **`getCategoryTotals()` & `getTopSpendingCategory()`**
   - **What it does:** Uses a `Map<String, Double>` (`LinkedHashMap`) to group and sum spending by category, then finds the category with the maximum total.

6. **`saveToFile()` & `loadFromFile()`**
   - **What it does:** Uses `BufferedWriter` and `BufferedReader` to store expenses in `expenses.csv` so data is saved permanently even after closing the window. On startup, `loadFromFile()` reads the file back and restores `nextId` so new IDs never collide.

### 3. Explain How the GUI Connects to the Backend
> "When the user clicks **Add Expense**, the button's `ActionListener` in `ExpenseTrackerGUI.java` triggers `handleAddExpense()`, converts the text amount using `Double.parseDouble()`, calls `manager.addExpense(...)`, and calls `refreshTable()` to update the `JTable` and total label."
