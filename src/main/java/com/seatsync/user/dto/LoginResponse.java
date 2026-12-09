
package com.seatsync.user.dto;

public record LoginResponse(
        String message,
        String token,
        String email
) {
}