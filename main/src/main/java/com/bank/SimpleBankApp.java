package com.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class SimpleBankApp {
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        new SimpleBankApp().run();
    }

    public void run() throws Exception {
        createTable();

        while (true) {
            System.out.println("\n=== Simple Bank App ===");
            System.out.println("1. Create account");
            System.out.println("2. Deposit money");
            System.out.println("3. Withdraw money");
            System.out.println("4. Check balance");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> createAccount();
                case "2" -> depositMoney();
                case "3" -> withdrawMoney();
                case "4" -> checkBalance();
                case "5" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void createTable() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS accounts (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100), balance DECIMAL(10,2))");
        }
    }

    private void createAccount() throws SQLException {
        System.out.print("Enter account holder name: ");
        String name = scanner.nextLine();

        System.out.print("Enter opening balance: ");
        BigDecimal balance = new BigDecimal(scanner.nextLine());

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement("INSERT INTO accounts(name, balance) VALUES(?, ?)")) {
            statement.setString(1, name);
            statement.setBigDecimal(2, balance);
            statement.executeUpdate();
            System.out.println("Account created successfully.");
        }
    }

    private void depositMoney() throws SQLException {
        System.out.print("Enter account ID: ");
        int id = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter amount to deposit: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine());

        BigDecimal currentBalance = getBalance(id);
        BigDecimal newBalance = currentBalance.add(amount);

        updateBalance(id, newBalance);
        System.out.println("Money deposited.");
    }

    private void withdrawMoney() throws SQLException {
        System.out.print("Enter account ID: ");
        int id = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter amount to withdraw: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine());

        BigDecimal currentBalance = getBalance(id);
        if (currentBalance.compareTo(amount) < 0) {
            System.out.println("Not enough balance.");
            return;
        }

        BigDecimal newBalance = currentBalance.subtract(amount);
        updateBalance(id, newBalance);
        System.out.println("Money withdrawn.");
    }

    private void checkBalance() throws SQLException {
        System.out.print("Enter account ID: ");
        int id = Integer.parseInt(scanner.nextLine());
        BigDecimal balance = getBalance(id);
        System.out.println("Current balance: " + balance);
    }

    private BigDecimal getBalance(int id) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT balance FROM accounts WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal("balance");
                }
            }
        }
        throw new IllegalArgumentException("Account not found");
    }

    private void updateBalance(int id, BigDecimal newBalance) throws SQLException {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement("UPDATE accounts SET balance = ? WHERE id = ?")) {
            statement.setBigDecimal(1, newBalance);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:./bankdb;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE", "sa", "");
    }
}
