package com.example.shortlist.candidate;

import java.time.Instant;

public record StatusChange(CandidateStatus from, CandidateStatus to, String changedBy, Instant changedAt) {
}
