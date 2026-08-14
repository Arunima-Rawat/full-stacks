package com.bank;

import java.math.BigDecimal;
import java.util.Scanner;

public class App {
    private final BankService bankService = new BankService();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        new App().run();
    }

    public void run() throws Exception {
        while (true) {
            System.out.println("\n=== Simple Bank ===");
            System.out.println("1. Create account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check balance");
            System.out.println("5. Exit");
            System.out.print("Choose: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> createAccount();
                case "2" -> deposit();
                case "3" -> withdraw();
                case "4" -> checkBalance();
                case "5" -> {
                    System.out.println("Goodbye");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private void createAccount() throws Exception {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Opening balance: ");
        BigDecimal balance = new BigDecimal(scanner.nextLine());
        int id = bankService.createAccount(name, balance);
        System.out.println("Account created with ID: " + id);
    }

    private void deposit() throws Exception {
        System.out.print("Account ID: ");
        int id = Integer.parseInt(scanner.nextLine());
        System.out.print("Amount: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine());
        bankService.deposit(id, amount);
        System.out.println("Deposit done");
    }

    private void withdraw() throws Exception {
        System.out.print("Account ID: ");
        int id = Integer.parseInt(scanner.nextLine());
        System.out.print("Amount: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine());
        bankService.withdraw(id, amount);
        System.out.println("Withdrawal done");
    }

    private void checkBalance() throws Exception {
        System.out.print("Account ID: ");
        int id = Integer.parseInt(scanner.nextLine());
        BigDecimal balance = bankService.getBalance(id);
        System.out.println("Balance: " + balance);
    }
}
