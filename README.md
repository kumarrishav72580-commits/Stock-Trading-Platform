# Stock Trading Platform

A desktop stock trading simulator built with Core Java, Swing and MySQL.

## Features
- User registration and login (SHA-256 password hashing)
- Buy and sell stocks
- Portfolio and transaction history
- Balance and share checks using database transactions

## Tech Stack
Java, Swing, JDBC, MySQL, IntelliJ IDEA

## Database Setup
```sql
CREATE DATABASE stock_trading_db;
USE stock_trading_db;

CREATE TABLE users (
  user_id INT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  balance DECIMAL(12,2) NOT NULL
);

CREATE TABLE stocks (
  symbol VARCHAR(20) PRIMARY KEY,
  company_name VARCHAR(100) NOT NULL,
  price DECIMAL(12,2) NOT NULL
);

CREATE TABLE portfolio (
  user_id INT,
  symbol VARCHAR(20),
  quantity INT NOT NULL,
  PRIMARY KEY (user_id, symbol),
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (symbol) REFERENCES stocks(symbol)
);

CREATE TABLE transactions (
  transaction_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT,
  symbol VARCHAR(20),
  transaction_type VARCHAR(10),
  quantity INT,
  price DECIMAL(12,2),
  total_amount DECIMAL(12,2),
  transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (symbol) REFERENCES stocks(symbol)
);

INSERT INTO stocks VALUES
('TATAMOTORS', 'Tata Motors', 750.50),
('INFY', 'Infosys', 1500.00),
('RELIANCE', 'Reliance', 1200.00),
('TCS', 'TCS', 3500.00),
('WIPRO', 'Wipro', 450.00);
```

## How to Run
1. Run the SQL above in MySQL Workbench.
2. Add MySQL Connector/J to the project libraries.
3. Set your MySQL password in `src/database/DBconnection.java`.
4. Run `Main.java`, register a user and log in.

*Stock prices are fixed sample values, not live market data.*
