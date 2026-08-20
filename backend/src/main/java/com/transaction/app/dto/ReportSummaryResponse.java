package com.transaction.app.dto;

import java.util.Map;

public class ReportSummaryResponse {

    private long totalRecords;
    private Map<String, Long> recordsByStatus;
    private Map<String, Long> recordsByCurrencyCode;

    public ReportSummaryResponse() {
    }

    public ReportSummaryResponse(long totalRecords,
                                 Map<String, Long> recordsByStatus,
                                 Map<String, Long> recordsByCurrencyCode) {
        this.totalRecords = totalRecords;
        this.recordsByStatus = recordsByStatus;
        this.recordsByCurrencyCode = recordsByCurrencyCode;
    }

    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public Map<String, Long> getRecordsByStatus() {
        return recordsByStatus;
    }

    public void setRecordsByStatus(Map<String, Long> recordsByStatus) {
        this.recordsByStatus = recordsByStatus;
    }

    public Map<String, Long> getRecordsByCurrencyCode() {
        return recordsByCurrencyCode;
    }

    public void setRecordsByCurrencyCode(Map<String, Long> recordsByCurrencyCode) {
        this.recordsByCurrencyCode = recordsByCurrencyCode;
    }
}
