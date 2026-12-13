
package com.fincore.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fincore.entity.Account;
import com.fincore.entity.Transaction;
import com.fincore.repository.AccountRepository;
import com.fincore.repository.TransactionRepository;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // Money Transfer
    @Transactional
    public Transaction transferMoney(
            String fromAccount,
            String toAccount,
            BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Amount must be greater than zero");
        }

        if (fromAccount.equals(toAccount)) {
            throw new RuntimeException(
                    "Cannot transfer to same account");
        }

        Account sender = accountRepository
                .findByAccountNumber(fromAccount)
                .orElseThrow(() ->
                    new RuntimeException("Sender account not found"));

        Account receiver = accountRepository
                .findByAccountNumber(toAccount)
                .orElseThrow(() ->
                    new RuntimeException("Receiver account not found"));

        if (!"ACTIVE".equals(sender.getStatus())
                || !"ACTIVE".equals(receiver.getStatus())) {
            throw new RuntimeException(
                    "Both accounts must be ACTIVE");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException(
                    "Insufficient balance");
        }

        sender.setBalance(
                sender.getBalance().subtract(amount));

        receiver.setBalance(
                receiver.getBalance().add(amount));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction transaction = new Transaction();

        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setStatus("SUCCESS");
        transaction.setTransactionDate(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    // Get All Transactions
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // Get Transactions By Sender Account
    public List<Transaction> getTransactionsByFromAccount(
            String fromAccount) {

        return transactionRepository.findByFromAccount(fromAccount);
    }

    // Get Transactions By Receiver Account
    public List<Transaction> getTransactionsByToAccount(
            String toAccount) {

        return transactionRepository.findByToAccount(toAccount);
    }
}
