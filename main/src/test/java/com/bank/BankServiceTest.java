package com.bank;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BankServiceTest {
    @Test
    void createAccountStoresInitialDeposit() throws Exception {
        BankService bankService = new BankService();
        int accountId = bankService.createAccount("Test User", new BigDecimal("250.75"));
        assertEquals(new BigDecimal("250.75"), bankService.getBalance(accountId));
    }

    @Test
    void depositIncreasesBalance() throws Exception {
        BankService bankService = new BankService();
        int accountId = bankService.createAccount("Deposit User", new BigDecimal("100.00"));
        bankService.deposit(accountId, new BigDecimal("50.00"));
        assertEquals(new BigDecimal("150.00"), bankService.getBalance(accountId));
    }

    @Test
    void withdrawRejectsOverdraft() {
        BankService bankService = new BankService();
        assertThrows(IllegalArgumentException.class, () -> bankService.withdraw(1, new BigDecimal("100000.00")));
    }
}
