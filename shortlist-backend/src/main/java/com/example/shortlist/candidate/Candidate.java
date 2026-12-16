package com.example.shortlist.candidate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document("candidates")
public record Candidate(
        @Id String id,
        String name,
        @Indexed(unique = true) String email,
        String phone,
        String position,
        List<String> skills,
        int experienceYears,
        CandidateStatus status,
        List<StatusChange> history,
        Instant createdAt,
        Instant updatedAt) {
}
