package com.transaction.app.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExceptionClassesTest {

    @Test
    void resourceNotFoundException_storesMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException("not found");
        assertEquals("not found", exception.getMessage());
    }

    @Test
    void duplicateResourceException_storesMessage() {
        DuplicateResourceException exception = new DuplicateResourceException("duplicate");
        assertEquals("duplicate", exception.getMessage());
    }
}
