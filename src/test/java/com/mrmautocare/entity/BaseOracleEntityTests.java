package com.mrmautocare.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BaseOracleEntityTests {

    @Test
    void preservesAuditFieldsWhenAFormBackedEntityIsUpdated() {
        Customer stored = new Customer();
        LocalDateTime created = LocalDateTime.of(2026, 8, 1, 9, 30);
        LocalDateTime updated = LocalDateTime.of(2026, 8, 2, 10, 45);
        stored.setCreatedAt(created);
        stored.setUpdatedAt(updated);

        Customer submittedForm = new Customer();
        submittedForm.preserveAuditFrom(stored);

        assertThat(submittedForm.getCreatedAt()).isEqualTo(created);
        assertThat(submittedForm.getUpdatedAt()).isEqualTo(updated);
    }
}
