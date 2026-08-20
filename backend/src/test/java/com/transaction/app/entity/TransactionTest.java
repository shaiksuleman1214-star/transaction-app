package com.transaction.app.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionTest {

    @Test
    void addComment_appendsTrimmedValuesAndIgnoresBlank() {
        Transaction transaction = new Transaction();
        transaction.setTransactionId("TXN-1");
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setAccountId("ACC-1");
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setTransactionType(TransactionType.CREDIT);
        transaction.setAmount(new BigDecimal("1.00"));
        transaction.setCurrencyCode("USD");
        transaction.setMerchantName("Shop");

        transaction.addComment("  first  ");
        transaction.addComment("");
        transaction.addComment(null);
        transaction.addComment("second");

        assertEquals(List.of("first", "second"), transaction.getComments());
    }

    @Test
    void setComments_replacesWithCopy() {
        Transaction transaction = new Transaction();
        transaction.setComments(List.of("a", "b"));

        assertEquals(List.of("a", "b"), transaction.getComments());

        transaction.setComments(null);
        assertTrue(transaction.getComments().isEmpty());
    }
}
