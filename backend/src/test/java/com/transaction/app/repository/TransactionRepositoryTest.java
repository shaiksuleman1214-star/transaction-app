package com.transaction.app.repository;

import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        transactionRepository.save(build("TXN-A", TransactionStatus.SUCCESS, TransactionType.DEBIT, "USD",
                LocalDateTime.of(2026, 4, 1, 10, 0)));
        transactionRepository.save(build("TXN-B", TransactionStatus.PENDING, TransactionType.CREDIT, "EUR",
                LocalDateTime.of(2026, 4, 15, 10, 0)));
        transactionRepository.save(build("TXN-C", TransactionStatus.FAILED, TransactionType.DEBIT, "USD",
                LocalDateTime.of(2026, 5, 1, 10, 0)));
    }

    @Test
    void searchTransactions_filtersByStatusTypeAndDate() {
        Page<Transaction> page = transactionRepository.searchTransactions(
                null,
                TransactionStatus.SUCCESS,
                TransactionType.DEBIT,
                LocalDateTime.of(2026, 4, 1, 0, 0),
                LocalDateTime.of(2026, 4, 30, 23, 59, 59),
                PageRequest.of(0, 10)
        );

        assertEquals(1, page.getTotalElements());
        assertEquals("TXN-A", page.getContent().get(0).getTransactionId());
    }

    @Test
    void searchTransactions_searchTextMatchesMerchant() {
        Page<Transaction> page = transactionRepository.searchTransactions(
                "Amazon",
                null,
                null,
                null,
                null,
                PageRequest.of(0, 10)
        );

        assertTrue(page.getTotalElements() >= 1);
    }

    @Test
    void findAllForExport_andSummaryQueries() {
        List<Transaction> exported = transactionRepository.findAllForExport(
                LocalDateTime.of(2026, 4, 1, 0, 0),
                LocalDateTime.of(2026, 4, 30, 23, 59, 59),
                null
        );

        assertEquals(2, exported.size());
        assertEquals(2, transactionRepository.countForReport(
                LocalDateTime.of(2026, 4, 1, 0, 0),
                LocalDateTime.of(2026, 4, 30, 23, 59, 59),
                null
        ));
        assertEquals(2, transactionRepository.countByStatus(
                LocalDateTime.of(2026, 4, 1, 0, 0),
                LocalDateTime.of(2026, 4, 30, 23, 59, 59),
                null
        ).size());
    }

    private Transaction build(String id,
                              TransactionStatus status,
                              TransactionType type,
                              String currency,
                              LocalDateTime timestamp) {
        Transaction transaction = new Transaction();
        transaction.setTransactionId(id);
        transaction.setTimestamp(timestamp);
        transaction.setAccountId("ACC-" + id);
        transaction.setStatus(status);
        transaction.setTransactionType(type);
        transaction.setAmount(new BigDecimal("25.00"));
        transaction.setCurrencyCode(currency);
        transaction.setMerchantName("Amazon");
        transaction.addComment("seed");
        return transaction;
    }
}
