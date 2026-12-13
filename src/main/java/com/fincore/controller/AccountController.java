
package com.fincore.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fincore.entity.Account;
import com.fincore.entity.Transaction;
import com.fincore.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Create Account
    @PostMapping
    public ResponseEntity<Account> createAccount(
            @Valid @RequestBody Account account) {

        Account savedAccount = accountService.createAccount(account);

        return new ResponseEntity<>(
                savedAccount, HttpStatus.CREATED);
    }

    // Get All Accounts
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {

        return ResponseEntity.ok(
                accountService.getAllAccounts());
    }

    // Get Account By Number
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccountByNumber(
            @PathVariable String accountNumber) {

        Account account =
                accountService.getAccountByNumber(accountNumber);

        return ResponseEntity.ok(account);
    }

    // Get Account Balance
    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BigDecimal> getAccountBalance(
            @PathVariable String accountNumber) {

        BigDecimal balance =
                accountService.getAccountBalance(accountNumber);

        return ResponseEntity.ok(balance);
    }

    // Get Account Statement
    @GetMapping("/{accountNumber}/statement")
    public ResponseEntity<List<Transaction>> getAccountStatement(
            @PathVariable String accountNumber) {

        List<Transaction> statement =
                accountService.getAccountStatement(accountNumber);

        return ResponseEntity.ok(statement);
        //testing 
    }
}
