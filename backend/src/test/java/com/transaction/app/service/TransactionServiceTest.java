package com.transaction.app.service;

import com.transaction.app.dto.TransactionRequest;
import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import com.transaction.app.exception.DuplicateResourceException;
import com.transaction.app.exception.ResourceNotFoundException;
import com.transaction.app.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private TransactionRequest request;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        request = new TransactionRequest();
        request.setTransactionId("TXN-101");
        request.setTimestamp(LocalDateTime.of(2026, 4, 1, 10, 30));
        request.setAccountId("ACC-1");
        request.setStatus(TransactionStatus.SUCCESS);
        request.setTransactionType(TransactionType.DEBIT);
        request.setAmount(new BigDecimal("100.25"));
        request.setCurrencyCode("USD");
        request.setMerchantName("Amazon");

        transaction = new Transaction();
        transaction.setTransactionId("TXN-101");
        transaction.setTimestamp(LocalDateTime.of(2026, 4, 1, 10, 30));
        transaction.setAccountId("ACC-1");
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setTransactionType(TransactionType.DEBIT);
        transaction.setAmount(new BigDecimal("100.25"));
        transaction.setCurrencyCode("USD");
        transaction.setMerchantName("Amazon");
    }

    @Test
    void createTransaction_success() {
        when(transactionRepository.existsById("TXN-101")).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        var response = transactionService.create(request);

        assertEquals("TXN-101", response.getTransactionId());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createTransaction_duplicateId_throwsException() {
        when(transactionRepository.existsById("TXN-101")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> transactionService.create(request));
    }

    @Test
    void findById_notFound_throwsException() {
        when(transactionRepository.findById("TXN-404")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> transactionService.findById("TXN-404"));
    }
}
