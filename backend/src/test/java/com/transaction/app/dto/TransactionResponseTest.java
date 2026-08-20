package com.transaction.app.dto;

import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionResponseTest {

    @Test
    void from_mapsAllFieldsIncludingComments() {
        Transaction transaction = new Transaction();
        transaction.setTransactionId("TXN-9");
        transaction.setTimestamp(LocalDateTime.of(2026, 1, 1, 8, 0));
        transaction.setAccountId("ACC-9");
        transaction.setStatus(TransactionStatus.FAILED);
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(new BigDecimal("99.99"));
        transaction.setCurrencyCode("EUR");
        transaction.setMerchantName("Bank");
        transaction.setComments(List.of("one", "two"));

        TransactionResponse response = TransactionResponse.from(transaction);

        assertEquals("TXN-9", response.getTransactionId());
        assertEquals("ACC-9", response.getAccountId());
        assertEquals(TransactionStatus.FAILED, response.getStatus());
        assertEquals(TransactionType.TRANSFER, response.getTransactionType());
        assertEquals(new BigDecimal("99.99"), response.getAmount());
        assertEquals("EUR", response.getCurrencyCode());
        assertEquals("Bank", response.getMerchantName());
        assertEquals(List.of("one", "two"), response.getComments());
    }
}
