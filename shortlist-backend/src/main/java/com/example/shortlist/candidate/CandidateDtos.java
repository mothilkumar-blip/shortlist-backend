package com.example.shortlist.candidate;

import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public final class CandidateDtos {

    private CandidateDtos() {
    }

    // No status field on purpose: every new candidate starts as APPLIED.
    public record CreateCandidateRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank String phone,
            @NotBlank String position,
            List<String> skills,
            @Min(0) @Max(60) int experienceYears) {
    }

    public record UpdateStatusRequest(@NotNull CandidateStatus status) {
    }

    /** allowedNextStatuses tells the frontend which action buttons to show. */
    public record CandidateResponse(
            String id, String name, String email, String phone, String position,
            List<String> skills, int experienceYears,
            CandidateStatus status, List<CandidateStatus> allowedNextStatuses,
            List<StatusChange> history, Instant createdAt, Instant updatedAt) {

        static CandidateResponse from(Candidate c) {
            return new CandidateResponse(c.id(), c.name(), c.email(), c.phone(), c.position(),
                    c.skills(), c.experienceYears(), c.status(), c.status().allowedNext(),
                    c.history(), c.createdAt(), c.updatedAt());
        }
    }
}
