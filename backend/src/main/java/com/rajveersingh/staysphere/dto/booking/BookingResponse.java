package com.rajveersingh.staysphere.dto.booking;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.rajveersingh.staysphere.enums.booking.BookingStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingResponse {

    private UUID id;

    private UUID tenantId;
    private String tenantName;

    private UUID propertyId;
    private String propertyName;

    private UUID roomId;
    private String roomNumber;

    private UUID bedId;
    private String bedNumber;

    private BookingStatus status;

    private LocalDate requestedMoveInDate;
    private BigDecimal agreedMonthlyRent;

    private LocalDateTime approvedAt;
    private LocalDateTime reservationExpiresAt;
    private LocalDateTime confirmedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}