package com.transaction.app.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnumAndUserTest {

    @Test
    void enumsExposeExpectedValues() {
        assertEquals(4, TransactionStatus.values().length);
        assertEquals(4, TransactionType.values().length);
        assertEquals(2, Role.values().length);
        assertEquals(TransactionStatus.PENDING, TransactionStatus.valueOf("PENDING"));
        assertEquals(TransactionType.REFUND, TransactionType.valueOf("REFUND"));
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
    }

    @Test
    void userDefaults() {
        User user = new User();
        user.setUsername("u1");
        user.setPassword("p1");

        assertEquals(Role.USER, user.getRole());
        assertEquals(true, user.isActive());
    }
}
