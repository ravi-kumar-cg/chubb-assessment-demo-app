package com.example.demo.domain.claim;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ClaimTest {

    private Claim validClaim() {
        return new Claim(
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDate.now().minusDays(1),
                "Downtown accident location",
                "Rear-end collision at the intersection",
                new BigDecimal("12500.50")
        );
    }

    @Test
    void createsSubmittedClaimAndTrimsUserInput() {
        Claim claim = validClaim();

        assertEquals(ClaimStatus.SUBMITTED, claim.getStatus());
        assertEquals("Downtown accident location", claim.getIncidentLocation());
        assertEquals("Rear-end collision at the intersection", claim.getDescription());
        assertEquals(1, claim.getDomainEvents().size());
    }

    @Test
    void rejectsFutureIncidentDate() {
        assertThrows(InvalidClaimException.class, () -> new Claim(
                UUID.randomUUID(), UUID.randomUUID(), LocalDate.now().plusDays(1),
                "Valid location", "Valid claim description", new BigDecimal("100")
        ), "Incident date cannot be in the future");
    }

    @Test
    void rejectsInvalidClaimAmounts() {
        for (String amount : new String[]{"0", "-1", "1000000.01"}) {
            assertThrows(InvalidClaimException.class, () -> new Claim(
                    UUID.randomUUID(), UUID.randomUUID(), LocalDate.now().minusDays(1),
                    "Valid location", "Valid claim description", new BigDecimal(amount)
            ), "Claim amount " + amount + " should be rejected");
        }
    }

    @Test
    void rejectsDescriptionOutsideAllowedLength() {
        assertThrows(InvalidClaimException.class, () -> new Claim(
                UUID.randomUUID(), UUID.randomUUID(), LocalDate.now().minusDays(1),
                "Valid location", "short", new BigDecimal("100")
        ));
        assertThrows(InvalidClaimException.class, () -> new Claim(
                UUID.randomUUID(), UUID.randomUUID(), LocalDate.now().minusDays(1),
                "Valid location", "x".repeat(1001), new BigDecimal("100")
        ));
    }
}
