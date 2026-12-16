package com.example.shortlist.user;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("users")
public record User(
        @Id String id,
        String name,
        @Indexed(unique = true) String email,
        String passwordHash,
        Role role,
        Instant createdAt) {
}
