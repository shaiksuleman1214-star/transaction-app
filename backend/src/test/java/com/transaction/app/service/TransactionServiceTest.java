package com.transaction.app.service;

import com.transaction.app.dto.TransactionRequest;
import com.transaction.app.dto.TransactionResponse;
import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import com.transaction.app.exception.DuplicateResourceException;
import com.transaction.app.exception.ResourceNotFoundException;
import com.transaction.app.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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
        request.setComment("Initial note");

        transaction = new Transaction();
        transaction.setTransactionId("TXN-101");
        transaction.setTimestamp(LocalDateTime.of(2026, 4, 1, 10, 30));
        transaction.setAccountId("ACC-1");
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setTransactionType(TransactionType.DEBIT);
        transaction.setAmount(new BigDecimal("100.25"));
        transaction.setCurrencyCode("USD");
        transaction.setMerchantName("Amazon");
        transaction.addComment("Existing note");
    }

    @Test
    void createTransaction_success() {
        when(transactionRepository.existsById("TXN-101")).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.create(request);

        assertEquals("TXN-101", response.getTransactionId());
        assertEquals(List.of("Initial note"), response.getComments());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void createTransaction_duplicateId_throwsException() {
        when(transactionRepository.existsById("TXN-101")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> transactionService.create(request));
    }

    @Test
    void findById_success() {
        when(transactionRepository.findById("TXN-101")).thenReturn(Optional.of(transaction));

        TransactionResponse response = transactionService.findById("TXN-101");

        assertEquals("TXN-101", response.getTransactionId());
        assertEquals("Amazon", response.getMerchantName());
    }

    @Test
    void findById_notFound_throwsException() {
        when(transactionRepository.findById("TXN-404")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> transactionService.findById("TXN-404"));
    }

    @Test
    void findAll_returnsMappedPage() {
        Pageable pageable = PageRequest.of(0, 10);
        when(transactionRepository.searchTransactions(
                eq("Amazon"),
                eq(TransactionStatus.SUCCESS),
                eq(TransactionType.DEBIT),
                eq(LocalDate.of(2026, 4, 1).atStartOfDay()),
                eq(LocalDate.of(2026, 4, 30).atTime(23, 59, 59)),
                eq(pageable)
        )).thenReturn(new PageImpl<>(List.of(transaction)));

        Page<TransactionResponse> page = transactionService.findAll(
                "Amazon",
                TransactionStatus.SUCCESS,
                TransactionType.DEBIT,
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                pageable
        );

        assertEquals(1, page.getTotalElements());
        assertEquals("TXN-101", page.getContent().get(0).getTransactionId());
    }

    @Test
    void findAll_invalidDateRange_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> transactionService.findAll(
                null,
                null,
                null,
                LocalDate.of(2026, 4, 30),
                LocalDate.of(2026, 4, 1),
                PageRequest.of(0, 10)
        ));
    }

    @Test
    void update_success_appendsComment() {
        when(transactionRepository.findById("TXN-101")).thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        request.setComment("Follow-up note");
        TransactionResponse response = transactionService.update("TXN-101", request);

        assertEquals(List.of("Existing note", "Follow-up note"), response.getComments());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());
    }

    @Test
    void update_mismatchedIds_throwsException() {
        when(transactionRepository.findById("TXN-101")).thenReturn(Optional.of(transaction));
        request.setTransactionId("TXN-999");

        assertThrows(IllegalArgumentException.class, () -> transactionService.update("TXN-101", request));
    }

    @Test
    void updateComments_appendsWithoutReplacing() {
        when(transactionRepository.findById("TXN-101")).thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.updateComments("TXN-101", "New comment");

        assertEquals(List.of("Existing note", "New comment"), response.getComments());
    }

    @Test
    void delete_success() {
        when(transactionRepository.findById("TXN-101")).thenReturn(Optional.of(transaction));

        transactionService.delete("TXN-101");

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).delete(captor.capture());
        assertEquals("TXN-101", captor.getValue().getTransactionId());
    }

    @Test
    void findAll_nullDates_passNullBounds() {
        Pageable pageable = PageRequest.of(0, 5);
        when(transactionRepository.searchTransactions(isNull(), isNull(), isNull(), isNull(), isNull(), eq(pageable)))
                .thenReturn(Page.empty());

        Page<TransactionResponse> page = transactionService.findAll(null, null, null, null, null, pageable);

        assertTrue(page.isEmpty());
    }
}
