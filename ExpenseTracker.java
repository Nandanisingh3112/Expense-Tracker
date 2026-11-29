import java.util.Scanner;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
public class ExpenseTracker {
    static ArrayList<String> categories = new ArrayList<>();

static final String CATEGORY_FILE = "categories.dat";

    static ArrayList<Expense> expenses = new ArrayList<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        loadExpenses();
        loadCategories();
        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("        EXPENSE TRACKER");
            System.out.println("================================");
            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Calculate Total Expenses");
            System.out.println("4. Category-Wise Expenses");
            System.out.println("5. Filter Expenses by Date");
            System.out.println("6. Filter Expense by Amount");
            System.out.println("7. Edit Expense");
            System.out.println("8. Delete Expense");
            System.out.println("9. Category Management");
            System.out.println("10. Monthly Expense Report");
            System.out.println("11. Category-wise Expense Report");
            System.out.println("12. Exit");
            System.out.println("================================");
            System.out.print("Enter your choice: ");


            choice = sc.nextInt();
        switch (choice) {

                case 1:
                    addExpense(sc);
                    break;

                case 2:
                    viewExpenses();
                    break;

                case 3:
                    calculateTotal();
                    break;

                case 4:
                    categoryWiseExpenses(sc);
                    break;

                case 5:
                    filterByDate(sc);
                    break;
                case 6:
                    filterByAmount(sc);
                    break;
                case 7:
                    editExpense(sc);
                    break;
                case 8:
                    deleteExpense(sc);
                    break;

                case 9:
                    categoryMenu(sc);
                    break;
                case 10:
                    monthlyReport(sc);
                    break;
                case 11:
                    categoryReport();
                    break;
                case 12:
                    System.out.println("Thank you for using Expense Tracker!");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
        while (choice != 12);
    }
    
    public static void addExpense(Scanner sc) {

        System.out.print("Enter date (DD-MM-YYYY): ");
        String date = getValidDate(sc);

        System.out.print("Enter amount: ");
        double amount = getValidAmount(sc);
        sc.nextLine();

        String category = selectCategory(sc);

if (category == null) {
    System.out.println("Expense not added.");
    return;
}

        System.out.print("Enter description: ");
        String description = getValidText(sc,"Enter description:");

        Expense expense = new Expense(
            date, amount, category, description
        );

        expenses.add(expense);
        saveExpenses();

        System.out.println("Expense added successfully!");
    }

    public static void viewExpenses() {

        if (expenses.isEmpty()) {
            System.out.println("No expenses recorded yet.");
            return;
        }

        for (int i = 0; i < expenses.size(); i++) {
            System.out.println("\nExpense " + (i + 1));
            expenses.get(i).displayExpense();
        }
    }

    public static void calculateTotal() {

        double total = 0;

        for (Expense e : expenses) {
            total += e.getAmount();
        }

        System.out.println("Total Expenses: Rs. " + total);
    }

    public static void categoryWiseExpenses(Scanner sc) {

        System.out.print("Enter category to search: ");
        String searchCategory = sc.nextLine();

        double total = 0;
        boolean found = false;

        for (Expense e : expenses) {

            if (e.getCategory().equalsIgnoreCase(searchCategory)) {
                total += e.getAmount();
                found = true;
            }
        }

        if (found) {
            System.out.println("Category: " + searchCategory);
            System.out.println("Total Spending: Rs. " + total);
        } else {
            System.out.println("No expenses found in this category.");
        }
    }

    public static void filterByDate(Scanner sc) {

        System.out.print("Enter date to search (DD-MM-YYYY): ");
        String searchDate = sc.nextLine();

        boolean found = false;

        System.out.println("\n======= SEARCH RESULTS =======");

        for (Expense e : expenses) {

            if (e.getDate().equals(searchDate)) {
                e.displayExpense();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No expenses found for this date.");
        }
    }
    public static void filterByAmount(Scanner sc) {

    System.out.print("Enter minimum amount: ");
    double minAmount = sc.nextDouble();

    System.out.print("Enter maximum amount: ");
    double maxAmount = sc.nextDouble();
    sc.nextLine();

    if (minAmount < 0 || maxAmount < minAmount) {
        System.out.println("Invalid amount range!");
        return;
    }

    boolean found = false;

    System.out.println("\n======= FILTERED EXPENSES =======");

    for (Expense e : expenses) {

        if (e.getAmount() >= minAmount &&
            e.getAmount() <= maxAmount) {

            e.displayExpense();
            found = true;
        }
    }

    if (!found) {
        System.out.println("No expenses found in this range.");
    }
}
public static void editExpense(Scanner sc) {

    if (expenses.isEmpty()) {
        System.out.println("No expenses available to edit.");
        return;
    }

    viewExpenses();

    System.out.print("Enter expense number to edit: ");
    int index = sc.nextInt();
    sc.nextLine();

    if (index < 1 || index > expenses.size()) {
        System.out.println("Invalid expense number!");
        return;
    }

    Expense expense = expenses.get(index - 1);

    System.out.print("Enter new date: ");
    expense.setDate(getValidDate(sc));

    System.out.print("Enter new amount: ");
    expense.setAmount(getValidAmount(sc));
    sc.nextLine();

    System.out.println("\nSelect new category:");

String newCategory = selectCategory(sc);

if (newCategory != null) {
    expense.setCategory(newCategory);
    System.out.println("Category updated successfully!");
}

    System.out.print("Enter new description: ");
    expense.setDescription(getValidText(sc,"Enter new Description:"));
    saveExpenses();
    System.out.println("Expense updated successfully!");
    
}
public static void deleteExpense(Scanner sc) {

    if (expenses.isEmpty()) {
        System.out.println("No expenses available to delete.");
        return;
    }

    viewExpenses();

    System.out.print("Enter expense number to delete: ");
    int index = sc.nextInt();

    if (index < 1 || index > expenses.size()) {
        System.out.println("Invalid expense number!");
        return;
    }

    expenses.remove(index - 1);
    saveExpenses();

    System.out.println("Expense deleted successfully!");
}
public static void saveExpenses() {

    try {
        ObjectOutputStream output =
            new ObjectOutputStream(
                new FileOutputStream("expenses.dat")
            );

        output.writeObject(expenses);
        output.close();

        System.out.println("Expenses saved successfully!");

    } catch (IOException e) {
        System.out.println("Error saving expenses: " + e.getMessage());
    }
}
public static void loadExpenses() {

    File file = new File("expenses.dat");

    if (!file.exists()) {
        System.out.println("No previous expense records found.");
        return;
    }

    try {
        ObjectInputStream input =
            new ObjectInputStream(
                new FileInputStream(file)
            );

        ArrayList<Expense> savedExpenses =
            (ArrayList<Expense>) input.readObject();

        expenses.clear();
        expenses.addAll(savedExpenses);

        input.close();

        System.out.println("Expenses loaded successfully!");

    } catch (IOException | ClassNotFoundException e) {
        System.out.println("Error loading expenses: " + e.getMessage());
    }
}
public static void monthlyReport(Scanner sc) {

    if (expenses.isEmpty()) {
        System.out.println("No expenses available.");
        return;
    }
    System.out.print("Enter month (YYYY-MM): ");

String monthInput = sc.nextLine().trim();

while (monthInput.isEmpty()) {
    System.out.print("Please enter month (YYYY-MM): ");
    monthInput = sc.nextLine().trim();
}
    try {
        YearMonth selectedMonth =
            YearMonth.parse(monthInput);

        double total = 0;
        int count = 0;

        DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

        System.out.println("\n===== MONTHLY EXPENSE REPORT =====");

        for (Expense expense : expenses) {

            LocalDate date = LocalDate.parse(
                expense.getDate(), formatter
            );

            if (YearMonth.from(date).equals(selectedMonth)) {

                System.out.println(
                    expense.getDate() + " | " +
                    expense.getCategory() + " | Rs. " +
                    expense.getAmount()
                );

                total += expense.getAmount();
                count++;
            }
        }

        System.out.println("--------------------------------");
        System.out.println("Total Expenses: Rs. " + total);
        System.out.println("Number of Expenses: " + count);

    } catch (DateTimeParseException e) {
        System.out.println("Invalid date format!");
    }
}
public static void categoryReport() {

    if (expenses.isEmpty()) {
        System.out.println("No expenses available.");
        return;
    }

    HashMap<String, Double> categoryTotals =
        new HashMap<>();

    for (Expense expense : expenses) {

        String category = expense.getCategory();

        double amount = expense.getAmount();

        categoryTotals.put(
            category,
            categoryTotals.getOrDefault(category, 0.0) + amount
        );
    }

    System.out.println("\n===== CATEGORY-WISE REPORT =====");

    for (Map.Entry<String, Double> entry :
            categoryTotals.entrySet()) {

        System.out.println(
            entry.getKey() + " : Rs. " + entry.getValue()
        );
    }

    System.out.println("--------------------------------");

    double grandTotal = 0;

    for (double amount : categoryTotals.values()) {
        grandTotal += amount;
    }

    System.out.println("Grand Total: Rs. " + grandTotal);
}
public static boolean isValidDate(String date) {

    DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd-MM-yyyy");

    try {
        LocalDate.parse(date, formatter);
        return true;

    } catch (DateTimeParseException e) {
        return false;
    }
}
public static double getValidAmount(Scanner sc) {

    while (true) {

        try {
            double amount = Double.parseDouble(sc.nextLine());

            if (amount <= 0) {
                System.out.println("Amount must be greater than zero!");
                System.out.print("Enter amount again: ");
                continue;
            }

            return amount;

        } catch (NumberFormatException e) {

            System.out.println("Invalid amount!");
            System.out.print("Enter amount again: ");
        }
}
}
public static String getValidDate(Scanner sc) {

    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd-MM-uuuu")
                    .withResolverStyle(
                            java.time.format.ResolverStyle.STRICT
                    );

    while (true) {

        System.out.print("Enter date (DD-MM-YYYY): ");

        String date = sc.nextLine().trim();

        try {
            LocalDate.parse(date, formatter);
            return date;

        } catch (DateTimeParseException e) {

            System.out.println(
                    "Invalid date! Please use DD-MM-YYYY."
            );
        }
    }
}

public static String getValidText(
        Scanner sc, String message) {

    while (true) {

        System.out.print(message);

        String value = sc.nextLine().trim();

        if (!value.isEmpty()) {
            return value;
        }

        System.out.println("This field cannot be empty!");
    }
}
public static void saveCategories() {

    try {
        ObjectOutputStream output =
            new ObjectOutputStream(
                new FileOutputStream(CATEGORY_FILE)
            );

        output.writeObject(categories);
        output.close();

    } catch (IOException e) {
        System.out.println("Error saving categories: "
                + e.getMessage());
    }
}
public static void loadCategories() {

    File file = new File(CATEGORY_FILE);

    if (!file.exists()) {

        categories.add("Food");
        categories.add("Travel");
        categories.add("Shopping");
        categories.add("Bills");
        categories.add("Other");

        saveCategories();
        return;
    }

    try {
        ObjectInputStream input =
            new ObjectInputStream(
                new FileInputStream(file)
            );

        ArrayList<String> savedCategories =
            (ArrayList<String>) input.readObject();

        categories.clear();
        categories.addAll(savedCategories);

        input.close();

    } catch (IOException | ClassNotFoundException e) {
        System.out.println("Error loading categories: "
                + e.getMessage());
    }
}
public static void addCategory(Scanner sc) {

    String category =
        getValidText(sc, "Enter new category: ");

    for (String c : categories) {

        if (c.equalsIgnoreCase(category)) {
            System.out.println("Category already exists!");
            return;
        }
    }

    categories.add(category);
    saveCategories();

    System.out.println("Category added successfully!");
}
public static void viewCategories() {

    System.out.println("\n===== EXPENSE CATEGORIES =====");

    if (categories.isEmpty()) {
        System.out.println("No categories available.");
        return;
    }

    for (int i = 0; i < categories.size(); i++) {

        System.out.println(
            (i + 1) + ". " + categories.get(i)
        );
    }
}
public static void renameCategory(Scanner sc) {

    viewCategories();

    String oldName =
        getValidText(sc, "Enter category to rename: ");

    int index = -1;

    for (int i = 0; i < categories.size(); i++) {

        if (categories.get(i).equalsIgnoreCase(oldName)) {
            index = i;
            break;
        }
    }

    if (index == -1) {
        System.out.println("Category not found!");
        return;
    }

    String newName =
        getValidText(sc, "Enter new category name: ");

    for (String c : categories) {
        if (c.equalsIgnoreCase(newName)) {
            System.out.println("Category already exists!");
            return;
        }
    }

    String oldCategory = categories.get(index);

    categories.set(index, newName);

    for (Expense expense : expenses) {

        if (expense.getCategory().equalsIgnoreCase(oldCategory)) {
            expense.setCategory(newName);
        }
    }

    saveCategories();
    saveExpenses();

    System.out.println("Category renamed successfully!");
}
public static void deleteCategory(Scanner sc) {

    viewCategories();

    String name =
        getValidText(sc, "Enter category to delete: ");

    int index = -1;

    for (int i = 0; i < categories.size(); i++) {

        if (categories.get(i).equalsIgnoreCase(name)) {
            index = i;
            break;
        }
    }

    if (index == -1) {
        System.out.println("Category not found!");
        return;
    }

    for (Expense expense : expenses) {

        if (expense.getCategory().equalsIgnoreCase(
                categories.get(index))) {

            System.out.println(
                "Cannot delete! This category has recorded expenses."
            );
            return;
        }
    }

    categories.remove(index);
    saveCategories();

    System.out.println("Category deleted successfully!");
}
public static void categoryMenu(Scanner sc) {

    int categoryChoice = 0;

    do {

        System.out.println("\n===== CATEGORY MANAGEMENT =====");
        System.out.println("1. Add Category");
        System.out.println("2. View Categories");
        System.out.println("3. Rename Category");
        System.out.println("4. Delete Category");
        System.out.println("5. Back to Main Menu");

        System.out.print("Enter your choice: ");

        try {
            categoryChoice =
                Integer.parseInt(sc.nextLine());

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number!");
            continue;
        }

        switch (categoryChoice) {

            case 1:
                addCategory(sc);
                break;

            case 2:
                viewCategories();
                break;

            case 3:
                renameCategory(sc);
                break;

            case 4:
                deleteCategory(sc);
                break;

            case 5:
                System.out.println("Returning to main menu...");
                break;

            default:
                System.out.println("Invalid choice!");
        }

    } while (categoryChoice != 5);
}
public static String selectCategory(Scanner sc) {

    if (categories.isEmpty()) {
        System.out.println("No categories available!");
        return null;
    }

    System.out.println("\n===== SELECT CATEGORY =====");

    for (int i = 0; i < categories.size(); i++) {
        System.out.println(
            (i + 1) + ". " + categories.get(i)
        );
    }

    System.out.print("Enter category number: ");

    try {
        int choice = Integer.parseInt(sc.nextLine());

        if (choice >= 1 && choice <= categories.size()) {
            return categories.get(choice - 1);
        }

    } catch (NumberFormatException e) {
        System.out.println("Please enter a valid number!");
    }

    System.out.println("Invalid category selection!");
    return null;
}
}