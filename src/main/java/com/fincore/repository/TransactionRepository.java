
package com.fincore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fincore.entity.Transaction;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // Get transactions by sender account
    List<Transaction> findByFromAccount(String fromAccount);

    // Get transactions by receiver account
    List<Transaction> findByToAccount(String toAccount);

}
