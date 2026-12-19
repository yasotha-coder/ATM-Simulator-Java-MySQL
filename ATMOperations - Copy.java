package com.atm;

import java.sql.*;
import java.util.Scanner;

public class ATMOperations {

    static Scanner sc = new Scanner(System.in);

    // User Login
   
    public static long login() {

        System.out.print("Enter Account Number: ");
        long account = sc.nextLong();

        System.out.print("Enter PIN: ");
        String pin = sc.next();

        String sql = "SELECT account_holder, pin FROM accounts "
                   + "WHERE account_number=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, account);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("pin");

                    if (PasswordUtil.verifyPin(pin, storedHash)) {

                        System.out.println("\nLogin Successful!");
                        System.out.println("Welcome, "
                                + rs.getString("account_holder"));

                        return account;

                    } else {
                        System.out.println("Invalid PIN!");
                        return -1;
                    }

                } else {
                    System.out.println("Account Not Found!");
                    return -1;
                }
            }

        } catch (Exception e) {
            System.out.println("Login Error: " + e.getMessage());
            return -1;
        }
    }
    // Check Balance
    public static void checkBalance(long account) {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT balance FROM accounts WHERE account_number=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, account);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Available Balance: Rs. " + rs.getBigDecimal("balance"));
            }

            con.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // Deposit Money
    public static void deposit(long account) {
        System.out.print("Enter Deposit Amount: ");
        double amount = sc.nextDouble();

        if (amount <= 0) {
            System.out.println("Invalid Amount!");
            return;
        }


        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String sql = "UPDATE accounts SET balance = balance + ? "
                       + "WHERE account_number=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
            ps.setLong(2, account);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Account not found!");
            }

            saveTransaction(con, account, "DEPOSIT",
                    amount, "Cash Deposit");

            con.commit();

            System.out.println("Deposit Successful!");
            System.out.println("Transaction Saved Successfully!");

            ps.close();

        } catch (Exception e) {

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            System.out.println("Deposit Failed: " + e.getMessage());

        } finally {
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Withdraw Money
    
    public static void withdraw(long account) {

        System.out.print("Enter Withdrawal Amount: ");
        double amount = sc.nextDouble();

        if (amount <= 0) {
            System.out.println("Invalid Amount!");
            return;
        }

        Connection con = null;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String sql = "UPDATE accounts SET balance = balance - ? "
                       + "WHERE account_number = ? AND balance >= ?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
            ps.setLong(2, account);
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(amount));

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Insufficient balance or account not found!");
            }

            saveTransaction(con, account, "WITHDRAW",
                    amount, "Cash Withdrawal");

            con.commit();

            System.out.println("Withdrawal Successful!");
            System.out.println("Transaction Saved Successfully!");

            ps.close();

        } catch (Exception e) {

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            System.out.println("Withdrawal Failed: " + e.getMessage());

        } finally {
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    // Save Transaction
    public static void saveTransaction(Connection con, long account,
            String type, double amount, String description) throws SQLException {

        String sql = "INSERT INTO transactions "
                + "(account_number, transaction_type, amount, description) "
                + "VALUES (?, ?, ?, ?)";

        PreparedStatement ps = con.prepareStatement(sql);

        ps.setLong(1, account);
        ps.setString(2, type);
        ps.setDouble(3, amount);
        ps.setString(4, description);

        ps.executeUpdate();
        ps.close();
    }

    // Mini Statement
    public static void miniStatement(long account) {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "SELECT transaction_type, amount, transaction_date "
                    + "FROM transactions WHERE account_number=? "
                    + "ORDER BY transaction_date DESC LIMIT 5";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setLong(1, account);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n===== MINI STATEMENT =====");

            while (rs.next()) {
                System.out.println(
                        rs.getString("transaction_type") + " | Rs. "
                        + rs.getBigDecimal("amount") + " | "
                        + rs.getTimestamp("transaction_date"));
            }

            con.close();

        } catch (Exception e) {
            System.out.println("Statement Error: " + e.getMessage());
        }
    }

    // ATM Menu
    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       ATM SIMULATOR");
        System.out.println("================================");

        long account = login();

        if (account == -1) {
            return;
        }

        int choice;

        do {
            System.out.println("\n1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Mini Statement");
            System.out.println("5. Exit");

            System.out.print("Enter Your Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    checkBalance(account);
                    break;

                case 2:
                    deposit(account);
                    break;

                case 3:
                    withdraw(account);
                    break;

                case 4:
                    miniStatement(account);
                    break;

                case 5:
                    System.out.println("Thank you for using our ATM!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}