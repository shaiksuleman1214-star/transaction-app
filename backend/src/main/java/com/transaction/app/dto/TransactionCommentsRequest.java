package com.transaction.app.dto;

import jakarta.validation.constraints.Size;

public class TransactionCommentsRequest {

    @Size(max = 500)
    private String comment;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
