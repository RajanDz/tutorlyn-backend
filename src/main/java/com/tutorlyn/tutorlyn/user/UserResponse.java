package com.tutorlyn.tutorlyn.user;

import java.util.UUID;

public record UserResponse(UUID id, String username, String email) {
}
