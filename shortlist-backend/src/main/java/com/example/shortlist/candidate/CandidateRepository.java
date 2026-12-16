package com.example.shortlist.candidate;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CandidateRepository extends MongoRepository<Candidate, String> {
    List<Candidate> findByStatus(CandidateStatus status, Sort sort);

    boolean existsByEmail(String email);

    long countByStatus(CandidateStatus status);
}
