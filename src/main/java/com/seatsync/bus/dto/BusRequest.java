package com.seatsync.bus.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BusRequest(

        @NotBlank
        String busNumber,

        @NotBlank
        String operatorName,

        @NotBlank
        String busType,

        @NotBlank
        String source,

        @NotBlank
        String destination,

        @NotNull
        @Min(1)
        Integer totalSeats,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal fare

) {
}
