package com.transaction.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.transaction.app.dto.TransactionCommentsRequest;
import com.transaction.app.dto.TransactionRequest;
import com.transaction.app.dto.TransactionResponse;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.entity.TransactionType;
import com.transaction.app.security.JwtAuthenticationFilter;
import com.transaction.app.service.TransactionService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private TransactionResponse sampleResponse() {
        TransactionResponse response = new TransactionResponse();
        response.setTransactionId("TXN-1");
        response.setTimestamp(LocalDateTime.of(2026, 4, 1, 10, 0));
        response.setAccountId("ACC-1");
        response.setStatus(TransactionStatus.SUCCESS);
        response.setTransactionType(TransactionType.DEBIT);
        response.setAmount(new BigDecimal("10.00"));
        response.setCurrencyCode("USD");
        response.setMerchantName("Store");
        response.setComments(List.of("note"));
        return response;
    }

    private TransactionRequest sampleRequest() {
        TransactionRequest request = new TransactionRequest();
        request.setTransactionId("TXN-1");
        request.setTimestamp(LocalDateTime.of(2026, 4, 1, 10, 0));
        request.setAccountId("ACC-1");
        request.setStatus(TransactionStatus.SUCCESS);
        request.setTransactionType(TransactionType.DEBIT);
        request.setAmount(new BigDecimal("10.00"));
        request.setCurrencyCode("USD");
        request.setMerchantName("Store");
        request.setComment("note");
        return request;
    }

    @Test
    @WithMockUser
    void getTransactions_returnsPage() throws Exception {
        when(transactionService.findAll(isNull(), isNull(), isNull(), isNull(), isNull(), any()))
                .thenReturn(new PageImpl<>(List.of(sampleResponse()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].transactionId").value("TXN-1"));
    }

    @Test
    @WithMockUser
    void getTransaction_returnsOne() throws Exception {
        when(transactionService.findById("TXN-1")).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/transactions/TXN-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.merchantName").value("Store"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTransaction_returnsCreated() throws Exception {
        when(transactionService.create(any(TransactionRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionId").value("TXN-1"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateTransaction_returnsOk() throws Exception {
        when(transactionService.update(eq("TXN-1"), any(TransactionRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(put("/api/transactions/TXN-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void updateComments_returnsOk() throws Exception {
        TransactionCommentsRequest commentsRequest = new TransactionCommentsRequest();
        commentsRequest.setComment("new");
        when(transactionService.updateComments("TXN-1", "new")).thenReturn(sampleResponse());

        mockMvc.perform(patch("/api/transactions/TXN-1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(commentsRequest)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteTransaction_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/transactions/TXN-1"))
                .andExpect(status().isNoContent());

        verify(transactionService).delete("TXN-1");
    }
}
