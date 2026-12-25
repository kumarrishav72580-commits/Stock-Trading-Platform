package model;

public class Stock {

    private String stockName;
    private String symbol;
    private double price;

    // Constructor
    public Stock(String stockName, String symbol, double price) {
        this.stockName = stockName;
        this.symbol = symbol;
        this.price = price;
    }

    // Getters
    public String getStockName() {
        return stockName;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    // Setter
    public void setPrice(double price) {
        this.price = price;
    }

    // Display stock
    public void displayStock() {
        System.out.println(stockName + " | "
                + symbol + " | Rs. " + price);
    }
}