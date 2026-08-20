package com.transaction.app.repository;

import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    @Query("""
            SELECT t FROM Transaction t
            WHERE (:search IS NULL OR :search = '' OR
                   LOWER(t.transactionId) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(t.accountId) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(t.merchantName) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(t.currencyCode) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:status IS NULL OR t.status = :status)
              AND (:transactionType IS NULL OR t.transactionType = :transactionType)
              AND (:fromDate IS NULL OR t.timestamp >= :fromDate)
              AND (:toDate IS NULL OR t.timestamp <= :toDate)
            """)
    Page<Transaction> searchTransactions(@Param("search") String search,
                                         @Param("status") TransactionStatus status,
                                         @Param("transactionType") TransactionType transactionType,
                                         @Param("fromDate") LocalDateTime fromDate,
                                         @Param("toDate") LocalDateTime toDate,
                                         Pageable pageable);

    @Query("""
            SELECT t FROM Transaction t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:fromDate IS NULL OR t.timestamp >= :fromDate)
              AND (:toDate IS NULL OR t.timestamp <= :toDate)
            """)
    Page<Transaction> findForReport(@Param("fromDate") LocalDateTime fromDate,
                                    @Param("toDate") LocalDateTime toDate,
                                    @Param("status") TransactionStatus status,
                                    Pageable pageable);

    @Query("""
            SELECT t FROM Transaction t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:fromDate IS NULL OR t.timestamp >= :fromDate)
              AND (:toDate IS NULL OR t.timestamp <= :toDate)
            ORDER BY t.timestamp DESC
            """)
    List<Transaction> findAllForExport(@Param("fromDate") LocalDateTime fromDate,
                                       @Param("toDate") LocalDateTime toDate,
                                       @Param("status") TransactionStatus status);

    @Query("""
            SELECT COUNT(t) FROM Transaction t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:fromDate IS NULL OR t.timestamp >= :fromDate)
              AND (:toDate IS NULL OR t.timestamp <= :toDate)
            """)
    long countForReport(@Param("fromDate") LocalDateTime fromDate,
                        @Param("toDate") LocalDateTime toDate,
                        @Param("status") TransactionStatus status);

    @Query("""
            SELECT t.status, COUNT(t) FROM Transaction t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:fromDate IS NULL OR t.timestamp >= :fromDate)
              AND (:toDate IS NULL OR t.timestamp <= :toDate)
            GROUP BY t.status
            """)
    List<Object[]> countByStatus(@Param("fromDate") LocalDateTime fromDate,
                                 @Param("toDate") LocalDateTime toDate,
                                 @Param("status") TransactionStatus status);

    @Query("""
            SELECT t.currencyCode, COUNT(t) FROM Transaction t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:fromDate IS NULL OR t.timestamp >= :fromDate)
              AND (:toDate IS NULL OR t.timestamp <= :toDate)
            GROUP BY t.currencyCode
            """)
    List<Object[]> countByCurrencyCode(@Param("fromDate") LocalDateTime fromDate,
                                       @Param("toDate") LocalDateTime toDate,
                                       @Param("status") TransactionStatus status);
}
