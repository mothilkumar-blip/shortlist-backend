package com.example.shortlist.candidate;

import com.example.shortlist.candidate.CandidateDtos.*;
import com.example.shortlist.user.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Role rules for these endpoints are declared in SecurityConfig. */
@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    private final CandidateService service;

    public CandidateController(CandidateService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidateResponse> list(@RequestParam(name = "status", required = false) CandidateStatus status) {
        return service.list(status).stream().map(CandidateResponse::from).toList();
    }

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return service.summary();
    }

    @GetMapping("/{id}")
    public CandidateResponse get(@PathVariable("id") String id) {
        return CandidateResponse.from(service.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CandidateResponse create(@Valid @RequestBody CreateCandidateRequest request) {
        return CandidateResponse.from(service.create(request));
    }

    @PatchMapping("/{id}/status")
    public CandidateResponse updateStatus(@PathVariable("id") String id,
                                          @Valid @RequestBody UpdateStatusRequest request,
                                          @AuthenticationPrincipal User user) {
        return CandidateResponse.from(service.updateStatus(id, request.status(), user));
    }
}
