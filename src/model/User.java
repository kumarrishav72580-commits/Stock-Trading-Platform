package model;

public class User {

    private int userId;
    private String username;
    private String password;
    private double balance;

    // Constructor
    public User(int userId, String username,
                String password, double balance) {

        this.userId = userId;
        this.username = username;
        this.password = password;
        this.balance = balance;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public double getBalance() {
        return balance;
    }

    // Login validation
    public boolean login(String username, String password) {

        return this.username.equals(username)
                && this.password.equals(password);
    }

    // Add balance
    public void addBalance(double amount) {

        if (amount > 0) {
            balance += amount;
        }
    }

    // Deduct balance
    public boolean deductBalance(double amount) {

        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }

        return false;
    }

    // Display user details
    public void displayUser() {

        System.out.println("User ID: " + userId);
        System.out.println("Username: " + username);
        System.out.println("Balance: Rs. " + balance);
    }
}
