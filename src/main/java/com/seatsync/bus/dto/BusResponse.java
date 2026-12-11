package com.seatsync.bus.dto;

import java.math.BigDecimal;

public record BusResponse(
        Long id,
        String busNumber,
        String operatorName,
        String busType,
        String source,
        String destination,
        Integer totalSeats,
        BigDecimal fare
) {
}
