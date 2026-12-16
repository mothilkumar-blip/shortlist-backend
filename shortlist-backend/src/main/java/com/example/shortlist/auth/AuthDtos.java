package com.example.shortlist.auth;

import com.example.shortlist.user.Role;
import com.example.shortlist.user.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    // No role field on purpose: public registration always creates a RECRUITER.
    public record RegisterRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, max = 64) String password) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record UserResponse(String id, String name, String email, Role role) {
        static UserResponse from(User u) {
            return new UserResponse(u.id(), u.name(), u.email(), u.role());
        }
    }

    public record AuthResponse(String token, UserResponse user) {
    }
}
