package com.rajveersingh.staysphere.dto.booking;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBookingRequest {

    @NotNull(message = "Bed ID is required")
    private UUID bedId;

    @NotNull(message = "Move-in date is required")
    private LocalDate requestedMoveInDate;
}