package com.example.shortlist.candidate;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CandidateStatusTest {

    @Test
    void onlyTheTwoForwardStepsAreAllowed() {
        List<String> allowed = new ArrayList<>();
        for (CandidateStatus from : CandidateStatus.values()) {
            for (CandidateStatus to : CandidateStatus.values()) {
                if (from.canMoveTo(to)) {
                    allowed.add(from + ">" + to);
                }
            }
        }
        assertEquals(List.of("APPLIED>SHORTLISTED", "SHORTLISTED>REJECTED"), allowed);
    }
}
