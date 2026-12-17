package com.comid.comid.users.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        String profileImageUrl,
        String status,
        String language,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}