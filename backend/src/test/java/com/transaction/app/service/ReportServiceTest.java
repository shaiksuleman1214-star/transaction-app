package com.transaction.app.service;

import com.transaction.app.dto.ReportSummaryResponse;
import com.transaction.app.dto.TransactionResponse;
import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import com.transaction.app.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ReportService reportService;

    private Transaction transaction;

    @BeforeEach
    void setUp() {
        transaction = new Transaction();
        transaction.setTransactionId("TXN-1");
        transaction.setTimestamp(LocalDateTime.of(2026, 4, 1, 10, 0));
        transaction.setAccountId("ACC-1");
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setTransactionType(TransactionType.DEBIT);
        transaction.setAmount(new BigDecimal("12.50"));
        transaction.setCurrencyCode("USD");
        transaction.setMerchantName("Store");
        transaction.addComment("First");
        transaction.addComment("Second");
    }

    @Test
    void getReport_returnsMappedPage() {
        when(transactionRepository.findForReport(
                eq(LocalDate.of(2026, 4, 1).atStartOfDay()),
                eq(LocalDate.of(2026, 4, 30).atTime(23, 59, 59)),
                eq(TransactionStatus.SUCCESS),
                any()
        )).thenReturn(new PageImpl<>(List.of(transaction)));

        Page<TransactionResponse> page = reportService.getReport(
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                TransactionStatus.SUCCESS,
                PageRequest.of(0, 10)
        );

        assertEquals(1, page.getTotalElements());
        assertEquals("TXN-1", page.getContent().get(0).getTransactionId());
    }

    @Test
    void getSummary_aggregatesCounts() {
        when(transactionRepository.countForReport(any(), any(), isNull())).thenReturn(2L);
        when(transactionRepository.countByStatus(any(), any(), isNull()))
                .thenReturn(List.<Object[]>of(new Object[]{TransactionStatus.SUCCESS, 2L}));
        when(transactionRepository.countByCurrencyCode(any(), any(), isNull()))
                .thenReturn(List.<Object[]>of(new Object[]{"USD", 2L}));

        ReportSummaryResponse summary = reportService.getSummary(null, null, null);

        assertEquals(2L, summary.getTotalRecords());
        assertEquals(2L, summary.getRecordsByStatus().get("SUCCESS"));
        assertEquals(2L, summary.getRecordsByCurrencyCode().get("USD"));
    }

    @Test
    void getReport_invalidDateRange_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                reportService.getReport(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 4, 1), null, PageRequest.of(0, 10)));
    }

    @Test
    void exportExcel_containsWorkbookBytes() throws IOException {
        when(transactionRepository.findAllForExport(any(), any(), any())).thenReturn(List.of(transaction));

        byte[] data = reportService.exportExcel(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30), TransactionStatus.SUCCESS);

        assertTrue(data.length > 0);
    }

    @Test
    void exportPdf_containsPdfBytes() throws IOException {
        when(transactionRepository.findAllForExport(any(), any(), any())).thenReturn(List.of(transaction));

        byte[] data = reportService.exportPdf(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30), null);

        assertTrue(data.length > 0);
        assertEquals('%', (char) data[0]);
        assertEquals('P', (char) data[1]);
        assertEquals('D', (char) data[2]);
        assertEquals('F', (char) data[3]);
    }
}
