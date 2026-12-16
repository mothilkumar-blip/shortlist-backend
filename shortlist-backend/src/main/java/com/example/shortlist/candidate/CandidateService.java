package com.example.shortlist.candidate;

import com.example.shortlist.candidate.CandidateDtos.CreateCandidateRequest;
import com.example.shortlist.user.User;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Service
public class CandidateService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt");

    private final CandidateRepository candidates;
    private final MongoTemplate mongo;

    public CandidateService(CandidateRepository candidates, MongoTemplate mongo) {
        this.candidates = candidates;
        this.mongo = mongo;
    }

    public List<Candidate> list(CandidateStatus status) {
        return status == null ? candidates.findAll(NEWEST_FIRST) : candidates.findByStatus(status, NEWEST_FIRST);
    }

    public Candidate get(String id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    public Candidate create(CreateCandidateRequest r) {
        String email = r.email().trim().toLowerCase();
        if (candidates.existsByEmail(email)) {
            throw duplicate();
        }
        Instant now = Instant.now();
        try {
            return candidates.save(new Candidate(null, r.name().trim(), email, r.phone().trim(),
                    r.position().trim(), r.skills() == null ? List.of() : r.skills(), r.experienceYears(),
                    CandidateStatus.APPLIED, List.of(), now, now));
        } catch (DuplicateKeyException e) {
            throw duplicate();
        }
    }

    public Candidate updateStatus(String id, CandidateStatus next, User actor) {
        CandidateStatus current = get(id).status();
        if (!current.canMoveTo(next)) {
            String reason = current.allowedNext().isEmpty()
                    ? current + " is a final status and cannot be changed"
                    : "Cannot move from " + current + " to " + next + ". Allowed: " + current.allowedNext();
            throw new ResponseStatusException(HttpStatus.CONFLICT, reason);
        }

        // Update only if the status is still what we checked, so two users cannot both change it.
        Instant now = Instant.now();
        Candidate updated = mongo.findAndModify(
                Query.query(where("id").is(id).and("status").is(current)),
                new Update()
                        .set("status", next)
                        .set("updatedAt", now)
                        .push("history", new StatusChange(current, next, actor.email(), now)),
                FindAndModifyOptions.options().returnNew(true),
                Candidate.class);

        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Status was changed by someone else. Refresh and retry.");
        }
        return updated;
    }

    public Map<String, Long> summary() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (CandidateStatus status : CandidateStatus.values()) {
            counts.put(status.name(), candidates.countByStatus(status));
        }
        counts.put("TOTAL", candidates.count());
        return counts;
    }

    private static ResponseStatusException duplicate() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "A candidate with this email already exists");
    }
}
