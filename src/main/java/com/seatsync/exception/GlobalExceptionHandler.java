
package com.seatsync.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(
            RuntimeException exception) {

        String message = exception.getMessage();

        HttpStatus status = HttpStatus.BAD_REQUEST;

        if ("Seat is not available".equals(message)
                || "Booking is already cancelled".equals(message)) {
            status = HttpStatus.CONFLICT;
        } else if ("Booking not found".equals(message)
                || "Bus not found".equals(message)
                || "Seat not found".equals(message)
                || "User not found".equals(message)) {
            status = HttpStatus.NOT_FOUND;
        } else if ("You cannot cancel another user's booking".equals(message)) {
            status = HttpStatus.FORBIDDEN;
        }

        return ResponseEntity.status(status)
                .body(Map.of("error",
                        message != null ? message : "An unexpected error occurred"));
    }
}
