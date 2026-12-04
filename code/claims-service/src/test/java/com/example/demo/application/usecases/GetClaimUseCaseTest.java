package com.example.demo.application.usecases;

import com.example.demo.application.exceptions.UnauthorizedClaimAccessException;
import com.example.demo.domain.claim.Claim;
import com.example.demo.domain.claim.ClaimRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetClaimUseCaseTest {

    private ClaimRepository claimRepository;
    private GetClaimUseCase useCase;

    @BeforeEach
    void setUp() {
        claimRepository = mock(ClaimRepository.class);
        useCase = new GetClaimUseCase(claimRepository);
    }

    @Test
    void allowsOwnerToRetrieveOwnClaim() {
        UUID claimId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Claim claim = new Claim(claimId, ownerId, LocalDate.now().minusDays(1),
                "Downtown accident location", "Rear-end collision at the intersection", new BigDecimal("100"));
        when(claimRepository.findById(claimId)).thenReturn(Optional.of(claim));

        assertSame(claim, useCase.execute(new GetClaimQuery(claimId, ownerId)));
    }

    @Test
    void rejectsAnotherUsersClaim() {
        UUID claimId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID requesterId = UUID.randomUUID();
        Claim claim = new Claim(claimId, ownerId, LocalDate.now().minusDays(1),
                "Downtown accident location", "Rear-end collision at the intersection", new BigDecimal("100"));
        when(claimRepository.findById(claimId)).thenReturn(Optional.of(claim));

        assertThrows(UnauthorizedClaimAccessException.class,
                () -> useCase.execute(new GetClaimQuery(claimId, requesterId)));
    }
}
