package com.example.shortlist.config;

import com.example.shortlist.user.Role;
import com.example.shortlist.user.User;
import com.example.shortlist.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** HR cannot self-register, so the HR account is created from environment variables on first start. */
@Component
public class HrAccountSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(HrAccountSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public HrAccountSeeder(UserRepository users, PasswordEncoder encoder,
                           @Value("${app.hr.email}") String email,
                           @Value("${app.hr.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email.trim().toLowerCase();
        this.password = password;
    }

    @Override
    public void run(String... args) {
        users.findByEmail(email).ifPresentOrElse(
                existing -> {
                    if (existing.role() != Role.HR) {
                        log.warn("HR_EMAIL already belongs to a non-HR user; no HR account was created");
                    }
                },
                () -> users.save(new User(null, "HR", email, encoder.encode(password), Role.HR, Instant.now())));
    }
}
