package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private String symbol;
    private String type;
    private int quantity;
    private double price;
    private double totalAmount;
    private LocalDateTime dateTime;

    // Constructor
    public Transaction(String symbol, String type,
                       int quantity, double price) {

        this.symbol = symbol;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
        this.totalAmount = quantity * price;
        this.dateTime = LocalDateTime.now();
    }

    // Getters
    public String getSymbol() {
        return symbol;
    }

    public String getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getDateTime() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        return dateTime.format(formatter);
    }

    // Display transaction
    public void displayTransaction() {

        System.out.println("Stock: " + symbol);
        System.out.println("Type: " + type);
        System.out.println("Quantity: " + quantity);
        System.out.println("Price: Rs. " + price);
        System.out.println("Total: Rs. " + totalAmount);
        System.out.println("Date: " + getDateTime());

        System.out.println("------------------------");
    }
}
