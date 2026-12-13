
package com.fincore.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.fincore.entity.Transaction;
import com.fincore.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Money Transfer API
    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transferMoney(
            @RequestParam String fromAccount,
            @RequestParam String toAccount,
            @RequestParam BigDecimal amount) {

        Transaction transaction =
                transactionService.transferMoney(
                        fromAccount, toAccount, amount);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transaction);
    }

    // Get All Transactions
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {

        return ResponseEntity.ok(
                transactionService.getAllTransactions());
    }

    // Get Sender Transaction History
    @GetMapping("/sender/{accountNumber}")
    public ResponseEntity<List<Transaction>> getSenderHistory(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByFromAccount(accountNumber));
    }

    // Get Receiver Transaction History
    @GetMapping("/receiver/{accountNumber}")
    public ResponseEntity<List<Transaction>> getReceiverHistory(
            @PathVariable String accountNumber) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByToAccount(accountNumber));
    }
}
