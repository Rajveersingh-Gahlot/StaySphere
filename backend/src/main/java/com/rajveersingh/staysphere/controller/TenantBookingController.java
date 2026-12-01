package com.rajveersingh.staysphere.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.rajveersingh.staysphere.dto.booking.BookingPageResponse;

import com.rajveersingh.staysphere.dto.booking.BookingResponse;
import com.rajveersingh.staysphere.dto.booking.CreateBookingRequest;
import com.rajveersingh.staysphere.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tenant/bookings")
@RequiredArgsConstructor
public class TenantBookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateBookingRequest request) {

        UUID tenantId = getTenantId(userDetails);

        BookingResponse response = bookingService.createBooking(tenantId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<BookingPageResponse> getMyBookings(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        UUID tenantId = getTenantId(userDetails);

        BookingPageResponse response = bookingService
                .getMyBookings(tenantId, page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID bookingId) {

        UUID tenantId = getTenantId(userDetails);

        BookingResponse response = bookingService.getBookingById(tenantId, bookingId);

        return ResponseEntity.ok(response);
    }

    private UUID getTenantId(UserDetails userDetails) {
        return UUID.fromString(userDetails.getUsername());
    }
}