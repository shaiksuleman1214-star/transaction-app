package com.transaction.app.service;

import com.transaction.app.dto.TransactionRequest;
import com.transaction.app.dto.TransactionResponse;
import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import com.transaction.app.exception.DuplicateResourceException;
import com.transaction.app.exception.ResourceNotFoundException;
import com.transaction.app.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> findAll(String search,
                                             TransactionStatus status,
                                             TransactionType transactionType,
                                             LocalDate fromDate,
                                             LocalDate toDate,
                                             Pageable pageable) {
        validateDateRange(fromDate, toDate);
        return transactionRepository.searchTransactions(
                search,
                status,
                transactionType,
                startOfDay(fromDate),
                endOfDay(toDate),
                pageable
        ).map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(String transactionId) {
        return TransactionResponse.from(getTransaction(transactionId));
    }

    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        if (transactionRepository.existsById(request.getTransactionId())) {
            throw new DuplicateResourceException("Transaction with transactionId already exists");
        }
        Transaction transaction = mapToEntity(new Transaction(), request);
        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(String transactionId, TransactionRequest request) {
        Transaction transaction = getTransaction(transactionId);
        if (!transactionId.equals(request.getTransactionId())) {
            throw new IllegalArgumentException("Path transactionId must match request transactionId");
        }
        mapToEntity(transaction, request);
        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse updateComments(String transactionId, String comment) {
        Transaction transaction = getTransaction(transactionId);
        transaction.addComment(comment);
        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public void delete(String transactionId) {
        Transaction transaction = getTransaction(transactionId);
        transactionRepository.delete(transaction);
    }

    Transaction getTransaction(String transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with transactionId: " + transactionId));
    }

    private Transaction mapToEntity(Transaction transaction, TransactionRequest request) {
        transaction.setTransactionId(request.getTransactionId());
        transaction.setTimestamp(request.getTimestamp());
        transaction.setAccountId(request.getAccountId());
        transaction.setStatus(request.getStatus());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setAmount(request.getAmount());
        transaction.setCurrencyCode(request.getCurrencyCode());
        transaction.setMerchantName(request.getMerchantName());
        transaction.addComment(request.getComment());
        return transaction;
    }

    private void validateDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("From date must be less than or equal to to date");
        }
    }

    private LocalDateTime startOfDay(LocalDate date) {
        return date != null ? date.atStartOfDay() : null;
    }

    private LocalDateTime endOfDay(LocalDate date) {
        return date != null ? date.atTime(23, 59, 59) : null;
    }
}
