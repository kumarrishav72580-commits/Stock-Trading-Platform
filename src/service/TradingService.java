package service;

import model.User;
import model.Stock;
import model.Portfolio;
import model.Transaction;

import java.util.ArrayList;
import java.util.List;

public class TradingService {

    private List<Transaction> transactions = new ArrayList<>();

    // Buy stock
    public void buyStock(User user, Stock stock,
                         Portfolio portfolio, int quantity) {

        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        double totalPrice = stock.getPrice() * quantity;

        if (user.deductBalance(totalPrice)) {

            portfolio.buyStock(stock.getSymbol(), quantity);

            transactions.add(new Transaction(
                    stock.getSymbol(), "BUY",
                    quantity, stock.getPrice()
            ));

            System.out.println("Purchase Successful!");
            System.out.println("Total Amount: Rs. " + totalPrice);

        } else {
            System.out.println("Insufficient Balance!");
        }
    }

    // Sell stock
    public void sellStock(User user, Stock stock,
                          Portfolio portfolio, int quantity) {

        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        int available = portfolio.getQuantity(stock.getSymbol());

        if (available >= quantity) {

            double totalPrice = stock.getPrice() * quantity;

            portfolio.sellStock(stock.getSymbol(), quantity);
            user.addBalance(totalPrice);

            transactions.add(new Transaction(
                    stock.getSymbol(), "SELL",
                    quantity, stock.getPrice()
            ));

            System.out.println("Sale Successful!");
            System.out.println("Amount Received: Rs. " + totalPrice);

        } else {
            System.out.println("Not Enough Shares!");
        }
    }

    // Get transaction history for GUI
    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    // Display transaction history
    public void displayTransactionHistory() {

        System.out.println("\nTRANSACTION HISTORY");
        System.out.println("========================");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : transactions) {
            transaction.displayTransaction();
        }
    }
}
