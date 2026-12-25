package model;

import java.util.HashMap;
import java.util.Map;

public class Portfolio {

    // Store stock symbol and quantity
    private Map<String, Integer> holdings = new HashMap<>();

    // Buy stock
    public void buyStock(String symbol, int quantity) {

        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        holdings.put(
                symbol,
                holdings.getOrDefault(symbol, 0) + quantity
        );

        System.out.println("Stock purchased successfully!");
    }

    // Sell stock
    public void sellStock(String symbol, int quantity) {

        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        int currentQuantity = holdings.getOrDefault(symbol, 0);

        if (currentQuantity >= quantity) {

            int remaining = currentQuantity - quantity;

            if (remaining == 0) {
                holdings.remove(symbol);
            } else {
                holdings.put(symbol, remaining);
            }

            System.out.println("Stock sold successfully!");

        } else {
            System.out.println("Not enough stocks!");
        }
    }

    // Get stock quantity
    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    // Get all holdings for GUI
    public Map<String, Integer> getHoldings() {
        return new HashMap<>(holdings);
    }

    // Display portfolio
    public void displayPortfolio() {

        System.out.println("\nMY PORTFOLIO");
        System.out.println("----------------------");

        if (holdings.isEmpty()) {
            System.out.println("No stocks available.");
            return;
        }

        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {

            System.out.println(
                    entry.getKey() + " : "
                            + entry.getValue() + " shares"
            );
        }
    }
}