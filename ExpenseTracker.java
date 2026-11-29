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

    static ArrayList<Expense> expenses = new ArrayList<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        loadExpenses();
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
                    System.out.println("Thank you for using Expense Tracker!");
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

        System.out.print("Enter category: ");
        String category = getValidText(sc,"Enter category:");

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

    System.out.print("Enter new category: ");
    expense.setCategory(getValidText(sc,"Enter new category:"));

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
    String monthInput = sc.nextLine();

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

        System.out.print("Enter amount: ");

        try {
            double amount = Double.parseDouble(sc.nextLine());

            if (amount > 0) {
                return amount;
            }

            System.out.println("Amount must be greater than zero!");

        } catch (NumberFormatException e) {

            System.out.println("Please enter a valid number!");
        }
    }
}
public static String getValidDate(Scanner sc) {

    while (true) {

        System.out.print("Enter date (dd-MM-yyyy): ");

        String date = sc.nextLine();

        if (isValidDate(date)) {
            return date;
        }

        System.out.println(
            "Invalid date! Please enter a valid date."
        );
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
}