package com.bank;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BankService {
    public BankService() {
        try {
            DBConnection.initializeDatabase();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int createAccount(String name, BigDecimal balance) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO accounts(name, balance) VALUES(?, ?)")) {
            ps.setString(1, name);
            ps.setBigDecimal(2, balance);
            ps.executeUpdate();
            return 1;
        }
    }

    public void deposit(int id, BigDecimal amount) throws SQLException {
        BigDecimal current = getBalance(id);
        updateBalance(id, current.add(amount));
    }

    public void withdraw(int id, BigDecimal amount) throws SQLException {
        BigDecimal current = getBalance(id);
        if (current.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Not enough balance");
        }
        updateBalance(id, current.subtract(amount));
    }

    public BigDecimal getBalance(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT balance FROM accounts WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        }
        throw new IllegalArgumentException("Account not found");
    }

    private void updateBalance(int id, BigDecimal newBalance) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE accounts SET balance = ? WHERE id = ?")) {
            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }
}
