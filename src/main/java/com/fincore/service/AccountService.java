
package com.fincore.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fincore.entity.Account;
import com.fincore.entity.Transaction;
import com.fincore.repository.AccountRepository;
import com.fincore.repository.TransactionRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // Create Account
    public Account createAccount(Account account) {

        account.setStatus("ACTIVE");

        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }

        if (account.getAccountNumber() == null ||
                account.getAccountNumber().isBlank()) {

            throw new RuntimeException("Account number is required");
        }

        if (accountRepository.existsByAccountNumber(
                account.getAccountNumber())) {

            throw new RuntimeException("Account number already exists");
        }

        return accountRepository.save(account);
    }

    // Get All Accounts
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Get Account By Number
    public Account getAccountByNumber(String accountNumber) {

        return accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                    new RuntimeException("Account not found"));
    }

    // Get Account Balance
    public BigDecimal getAccountBalance(String accountNumber) {

        Account account = getAccountByNumber(accountNumber);

        return account.getBalance();
    }

    // Get Account Statement
    public List<Transaction> getAccountStatement(
            String accountNumber) {

        // Check Account Exists
        getAccountByNumber(accountNumber);

        // Get Debit Transactions
        List<Transaction> debitTransactions =
                transactionRepository.findByFromAccount(accountNumber);

        // Get Credit Transactions
        List<Transaction> creditTransactions =
                transactionRepository.findByToAccount(accountNumber);

        // Combine Transactions
        List<Transaction> statement = new ArrayList<>();

        statement.addAll(debitTransactions);
        statement.addAll(creditTransactions);

        // Sort Transactions By Date
        statement.sort(
                Comparator.comparing(Transaction::getTransactionDate));

        return statement;
    }
}
