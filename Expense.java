import java.io.Serializable;

public class Expense implements Serializable {

    private static final long serialVersionUID = 1L;

    // Variables to store expense details
    private String date;
    private double amount;
    private String category;
    private String description;
    public double getAmount(){
        return amount;
    }
    public String getCategory(){
        return category;
    }
    public String getDate(){
        return date;
    }
    public void setDate(String date) {
    this.date = date;
}

public void setAmount(double amount) {
    this.amount = amount;
}

public void setCategory(String category) {
    this.category = category;
}

public void setDescription(String description) {
    this.description = description;
}

    // Constructor
    public Expense(String date, double amount,
                   String category, String description) {

        this.date = date;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    // Method to display expense details
    public void displayExpense() {

        System.out.println("Date: " + date);
        System.out.println("Amount: Rs. " + amount);
        System.out.println("Category: " + category);
        System.out.println("Description: " + description);
        System.out.println("----------------------------");
    }
}