package ui;

import database.DBconnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Dashboard extends JFrame {

    private final int USER_ID;

    private final List<String> symbols = new ArrayList<>();
    private final List<BigDecimal> prices = new ArrayList<>();
    private final DefaultTableModel model =
            createModel("Company Name", "Symbol", "Price (Rs.)");
    private final JTable table = new JTable(model);
    private final JLabel balanceLabel = new JLabel();

    public Dashboard(int userId) {
        USER_ID = userId;

        setTitle("Stock Trading Platform");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("STOCK MARKET DASHBOARD", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.BLUE);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(heading);
        topPanel.add(balanceLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        table.setRowHeight(35);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton buyButton = new JButton("BUY STOCK");
        JButton sellButton = new JButton("SELL STOCK");
        JButton portfolioButton = new JButton("MY PORTFOLIO");
        JButton historyButton = new JButton("TRANSACTION HISTORY");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(buyButton);
        buttonPanel.add(sellButton);
        buttonPanel.add(portfolioButton);
        buttonPanel.add(historyButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        buyButton.addActionListener(e -> trade("BUY"));
        sellButton.addActionListener(e -> trade("SELL"));

        portfolioButton.addActionListener(e -> showData("My Portfolio",
                "SELECT s.company_name, p.symbol, p.quantity FROM portfolio p "
                        + "JOIN stocks s ON s.symbol = p.symbol WHERE p.user_id = ?",
                "Company Name", "Symbol", "Quantity"));

        historyButton.addActionListener(e -> showData("Transaction History",
                "SELECT symbol, transaction_type, quantity, price, total_amount, "
                        + "transaction_time FROM transactions WHERE user_id = ? "
                        + "ORDER BY transaction_id",
                "Symbol", "Type", "Quantity", "Price (Rs.)", "Total (Rs.)", "Date & Time"));

        add(mainPanel);
        loadStocks();
        loadBalance();
    }

    private static DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void loadStocks() {
        String sql = "SELECT company_name, symbol, price FROM stocks ORDER BY symbol";

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                symbols.add(rs.getString("symbol"));
                prices.add(rs.getBigDecimal("price"));
                model.addRow(new Object[]{rs.getString("company_name"),
                        rs.getString("symbol"), rs.getBigDecimal("price")});
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void loadBalance() {
        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT username, balance FROM users WHERE user_id = ?")) {

            ps.setInt(1, USER_ID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    balanceLabel.setText("Welcome, " + rs.getString("username")
                            + "  |  Available Balance: Rs. "
                            + rs.getBigDecimal("balance"));
                }
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void trade(String type) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a stock!");
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (input == null) return;

        int quantity;
        try {
            quantity = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            quantity = 0;
        }
        if (quantity <= 0) {
            JOptionPane.showMessageDialog(this, "Please enter a valid quantity!");
            return;
        }

        String symbol = symbols.get(row);
        BigDecimal price = prices.get(row);
        BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));

        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (type.equals("BUY")) {
                    int changed = update(con, "UPDATE users SET balance = balance - ? "
                            + "WHERE user_id = ? AND balance >= ?", total, USER_ID, total);
                    if (changed == 0) {
                        con.rollback();
                        JOptionPane.showMessageDialog(this, "Insufficient balance!");
                        return;
                    }
                    update(con, "INSERT INTO portfolio (user_id, symbol, quantity) "
                                    + "VALUES (?, ?, ?) "
                                    + "ON DUPLICATE KEY UPDATE quantity = quantity + ?",
                            USER_ID, symbol, quantity, quantity);
                } else {
                    int changed = update(con, "UPDATE portfolio SET quantity = quantity - ? "
                                    + "WHERE user_id = ? AND symbol = ? AND quantity >= ?",
                            quantity, USER_ID, symbol, quantity);
                    if (changed == 0) {
                        con.rollback();
                        JOptionPane.showMessageDialog(this, "Not enough shares to sell!");
                        return;
                    }
                    update(con, "UPDATE users SET balance = balance + ? WHERE user_id = ?",
                            total, USER_ID);
                    update(con, "DELETE FROM portfolio WHERE user_id = ? AND quantity = 0",
                            USER_ID);
                }

                update(con, "INSERT INTO transactions (user_id, symbol, transaction_type, "
                                + "quantity, price, total_amount) VALUES (?, ?, ?, ?, ?, ?)",
                        USER_ID, symbol, type, quantity, price, total);

                con.commit();
                JOptionPane.showMessageDialog(this, type + " successful!");
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            showError(ex);
        }

        loadBalance();
    }

    private int update(Connection con, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            return ps.executeUpdate();
        }
    }

    private void showData(String title, String sql, String... columns) {
        DefaultTableModel data = createModel(columns);

        try (Connection con = DBconnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, USER_ID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] values = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) {
                        values[i] = rs.getObject(i + 1);
                    }
                    data.addRow(values);
                }
            }
        } catch (SQLException ex) {
            showError(ex);
            return;
        }

        if (data.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No records found.");
            return;
        }

        JTable dataTable = new JTable(data);
        dataTable.setRowHeight(30);

        JFrame frame = new JFrame(title);
        frame.setSize(850, 350);
        frame.setLocationRelativeTo(this);
        frame.add(new JScrollPane(dataTable));
        frame.setVisible(true);
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
    }
}