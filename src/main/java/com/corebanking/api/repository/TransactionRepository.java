package com.corebanking.api.repository;

import com.corebanking.api.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByReferenceCode(String referenceCode);

    @Query("""
            SELECT t FROM Transaction t
            WHERE t.sourceAccount.id = :accountId OR t.targetAccount.id = :accountId
            ORDER BY t.createdAt DESC
            """)
    Page<Transaction> findByAccountId(@Param("accountId") Long accountId, Pageable pageable);

    @Query(value = """
            SELECT c.id AS customerId,
                   c.full_name AS fullName,
                   t.currency AS currency,
                   t.transaction_type AS transactionType,
                   COUNT(t.id) AS transactionCount,
                   SUM(t.amount) AS totalAmount
            FROM transactions t
            JOIN accounts a ON a.id = COALESCE(t.source_account_id, t.target_account_id)
            JOIN customers c ON c.id = a.customer_id
            WHERE c.id = :customerId
            GROUP BY c.id, c.full_name, t.currency, t.transaction_type
            ORDER BY t.currency, t.transaction_type
            """, nativeQuery = true)
    List<TransactionSummaryProjection> findCustomerTransactionSummary(@Param("customerId") Long customerId);
}