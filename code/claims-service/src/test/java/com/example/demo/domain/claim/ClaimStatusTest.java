package com.example.demo.domain.claim;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClaimStatusTest {

    @ParameterizedTest
    @CsvSource({
            "SUBMITTED, SUBMITTED, false", "SUBMITTED, UNDER_REVIEW, true", "SUBMITTED, APPROVED, false", "SUBMITTED, REJECTED, true", "SUBMITTED, CLOSED, false",
            "UNDER_REVIEW, SUBMITTED, true", "UNDER_REVIEW, UNDER_REVIEW, false", "UNDER_REVIEW, APPROVED, true", "UNDER_REVIEW, REJECTED, true", "UNDER_REVIEW, CLOSED, false",
            "APPROVED, SUBMITTED, false", "APPROVED, UNDER_REVIEW, false", "APPROVED, APPROVED, false", "APPROVED, REJECTED, false", "APPROVED, CLOSED, true",
            "REJECTED, SUBMITTED, false", "REJECTED, UNDER_REVIEW, false", "REJECTED, APPROVED, false", "REJECTED, REJECTED, false", "REJECTED, CLOSED, true",
            "CLOSED, SUBMITTED, false", "CLOSED, UNDER_REVIEW, false", "CLOSED, APPROVED, false", "CLOSED, REJECTED, false", "CLOSED, CLOSED, false"
    })
    void definesAllowedStatusTransitions(ClaimStatus from, ClaimStatus to, boolean allowed) {
        assertEquals(allowed, from.canTransitionTo(to));
    }
}
