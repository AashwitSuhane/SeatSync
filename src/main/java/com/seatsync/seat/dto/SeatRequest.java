package com.seatsync.seat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SeatRequest(

        @NotNull
        Long busId,

        @NotBlank
        String seatNumber,

        @NotBlank
        String seatType

) {
}