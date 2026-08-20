package com.transaction.app.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.transaction.app.dto.ReportSummaryResponse;
import com.transaction.app.dto.TransactionResponse;
import com.transaction.app.entity.Transaction;
import com.transaction.app.entity.TransactionStatus;
import com.transaction.app.repository.TransactionRepository;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

@Service
public class ReportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final TransactionRepository transactionRepository;

    public ReportService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getReport(LocalDate fromDate,
                                               LocalDate toDate,
                                               TransactionStatus status,
                                               Pageable pageable) {
        validateDateRange(fromDate, toDate);
        return transactionRepository.findForReport(startOfDay(fromDate), endOfDay(toDate), status, pageable)
                .map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse getSummary(LocalDate fromDate, LocalDate toDate, TransactionStatus status) {
        validateDateRange(fromDate, toDate);

        LocalDateTime fromDateTime = startOfDay(fromDate);
        LocalDateTime toDateTime = endOfDay(toDate);
        long total = transactionRepository.countForReport(fromDateTime, toDateTime, status);
        Map<String, Long> byStatus = toCountMap(transactionRepository.countByStatus(fromDateTime, toDateTime, status));
        Map<String, Long> byCurrencyCode = toCountMap(transactionRepository.countByCurrencyCode(fromDateTime, toDateTime, status));

        return new ReportSummaryResponse(total, byStatus, byCurrencyCode);
    }

    @Transactional(readOnly = true)
    public byte[] exportExcel(LocalDate fromDate, LocalDate toDate, TransactionStatus status) throws IOException {
        validateDateRange(fromDate, toDate);
        List<Transaction> transactions = transactionRepository.findAllForExport(startOfDay(fromDate), endOfDay(toDate), status);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Transactions");

            Row header = sheet.createRow(0);
            String[] columns = {"Transaction ID", "Timestamp", "Account ID", "Status", "Type", "Amount", "Currency", "Merchant", "Comments"};
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            int rowIdx = 1;
            for (Transaction transaction : transactions) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(transaction.getTransactionId());
                row.createCell(1).setCellValue(transaction.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                row.createCell(2).setCellValue(transaction.getAccountId());
                row.createCell(3).setCellValue(transaction.getStatus().name());
                row.createCell(4).setCellValue(transaction.getTransactionType().name());
                row.createCell(5).setCellValue(transaction.getAmount().doubleValue());
                row.createCell(6).setCellValue(transaction.getCurrencyCode());
                row.createCell(7).setCellValue(transaction.getMerchantName());
                row.createCell(8).setCellValue(formatComments(transaction));
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    @Transactional(readOnly = true)
    public byte[] exportPdf(LocalDate fromDate, LocalDate toDate, TransactionStatus status) throws IOException {
        validateDateRange(fromDate, toDate);
        List<Transaction> transactions = transactionRepository.findAllForExport(startOfDay(fromDate), endOfDay(toDate), status);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("Transaction Report")
                    .setBold()
                    .setFontSize(16));
            document.add(new Paragraph("Generated: " + LocalDate.now().format(DATE_FORMAT)));
            document.add(new Paragraph(" "));

            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 4, 3, 2, 2, 2, 2, 3, 4}))
                    .useAllAvailableWidth();

            String[] headers = {"Transaction ID", "Timestamp", "Account ID", "Status", "Type", "Amount", "Currency", "Merchant", "Comments"};
            for (String header : headers) {
                table.addHeaderCell(new Cell().add(new Paragraph(header).setBold()));
            }

            for (Transaction transaction : transactions) {
                table.addCell(transaction.getTransactionId());
                table.addCell(transaction.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                table.addCell(transaction.getAccountId());
                table.addCell(transaction.getStatus().name());
                table.addCell(transaction.getTransactionType().name());
                table.addCell(transaction.getAmount().toPlainString());
                table.addCell(transaction.getCurrencyCode());
                table.addCell(transaction.getMerchantName());
                table.addCell(formatComments(transaction));
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        }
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

    private Map<String, Long> toCountMap(List<Object[]> rows) {
        Map<String, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            result.put(String.valueOf(row[0]), (Long) row[1]);
        }
        return result;
    }

    private String formatComments(Transaction transaction) {
        if (transaction.getComments() == null || transaction.getComments().isEmpty()) {
            return "";
        }

        StringJoiner joiner = new StringJoiner(" | ");
        for (String comment : transaction.getComments()) {
            joiner.add(comment);
        }
        return joiner.toString();
    }
}
