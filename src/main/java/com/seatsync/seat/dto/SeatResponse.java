package com.seatsync.seat.dto;

import com.seatsync.seat.entity.SeatStatus;

public record SeatResponse(
        Long id,
        Long busId,
        String seatNumber,
        String seatType,
        SeatStatus status
) {
}