package com.example.shortlist.candidate;

import java.util.List;

/** The critical business rule: APPLIED -> SHORTLISTED -> REJECTED. No skipping, no going back. */
public enum CandidateStatus {
    APPLIED, SHORTLISTED, REJECTED;

    public List<CandidateStatus> allowedNext() {
        return switch (this) {
            case APPLIED -> List.of(SHORTLISTED);
            case SHORTLISTED -> List.of(REJECTED);
            case REJECTED -> List.of(); // final
        };
    }

    public boolean canMoveTo(CandidateStatus next) {
        return allowedNext().contains(next);
    }
}
