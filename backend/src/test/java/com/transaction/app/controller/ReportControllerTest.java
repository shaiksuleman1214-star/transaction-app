package com.transaction.app.controller;

import com.transaction.app.dto.ReportSummaryResponse;
import com.transaction.app.dto.TransactionResponse;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import com.transaction.app.security.JwtAuthenticationFilter;
import com.transaction.app.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReportController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    @WithMockUser
    void getReport_returnsPage() throws Exception {
        TransactionResponse response = new TransactionResponse();
        response.setTransactionId("TXN-1");
        response.setTimestamp(LocalDateTime.of(2026, 4, 1, 10, 0));
        response.setAccountId("ACC-1");
        response.setStatus(TransactionStatus.SUCCESS);
        response.setTransactionType(TransactionType.DEBIT);
        response.setAmount(new BigDecimal("10.00"));
        response.setCurrencyCode("USD");
        response.setMerchantName("Store");
        response.setComments(List.of());

        when(reportService.getReport(isNull(), isNull(), isNull(), any()))
                .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/reports/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].transactionId").value("TXN-1"));
    }

    @Test
    @WithMockUser
    void getSummary_returnsStats() throws Exception {
        when(reportService.getSummary(isNull(), isNull(), isNull()))
                .thenReturn(new ReportSummaryResponse(1, Map.of("SUCCESS", 1L), Map.of("USD", 1L)));

        mockMvc.perform(get("/api/reports/transactions/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords").value(1));
    }

    @Test
    @WithMockUser
    void exportExcel_returnsAttachment() throws Exception {
        when(reportService.exportExcel(isNull(), isNull(), isNull())).thenReturn(new byte[]{1, 2, 3});

        mockMvc.perform(get("/api/reports/transactions/export/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=transaction-report.xlsx"))
                .andExpect(header().string("Content-Type",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    @Test
    @WithMockUser
    void exportPdf_returnsAttachment() throws Exception {
        when(reportService.exportPdf(isNull(), isNull(), isNull())).thenReturn(new byte[]{37, 80, 68, 70});

        mockMvc.perform(get("/api/reports/transactions/export/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=transaction-report.pdf"))
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PDF_VALUE));
    }
}
