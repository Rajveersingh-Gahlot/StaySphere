package com.rajveersingh.staysphere.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rajveersingh.staysphere.dto.booking.BookingResponse;
import com.rajveersingh.staysphere.dto.booking.CreateBookingRequest;

import com.rajveersingh.staysphere.entity.Bed;
import com.rajveersingh.staysphere.entity.Booking;
import com.rajveersingh.staysphere.entity.PgProperty;
import com.rajveersingh.staysphere.entity.Room;
import com.rajveersingh.staysphere.entity.User;

import com.rajveersingh.staysphere.enums.AccountStatus;
import com.rajveersingh.staysphere.enums.ApprovalStatus;
import com.rajveersingh.staysphere.enums.Role;
import com.rajveersingh.staysphere.enums.bed.BedStatus;
import com.rajveersingh.staysphere.enums.booking.BookingStatus;
import com.rajveersingh.staysphere.enums.property.PropertyStatus;

import com.rajveersingh.staysphere.exception.BadRequestException;
import com.rajveersingh.staysphere.exception.ResourceAlreadyExistsException;
import com.rajveersingh.staysphere.exception.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.rajveersingh.staysphere.dto.booking.BookingPageResponse;

import com.rajveersingh.staysphere.repository.BedRepository;
import com.rajveersingh.staysphere.repository.BookingRepository;
import com.rajveersingh.staysphere.repository.PgPropertyRepository;
import com.rajveersingh.staysphere.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BedRepository bedRepository;
    private final UserRepository userRepository;
    private final PgPropertyRepository propertyRepository;

    private static final int MAX_PENDING_REQUESTS = 5;

    @Transactional
    public BookingResponse createBooking(
            UUID tenantId,
            CreateBookingRequest request) {

        User tenant = userRepository.findOneById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        if (tenant.getRole() != Role.TENANT
                || tenant.getAccountStatus() != AccountStatus.ACTIVE
                || tenant.getApprovalStatus() != ApprovalStatus.APPROVED) {

            throw new BadRequestException(
                    "Tenant is not eligible to submit booking requests");
        }

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

        if (request.getRequestedMoveInDate().isBefore(today)) {

            throw new BadRequestException(
                    "Move-in date cannot be in the past");
        }

        UUID propertyId = bedRepository
                .findPropertyIdByBedId(request.getBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found"));

        PgProperty property = propertyRepository
                .findOneById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        if (property.getStatus() != PropertyStatus.ACTIVE) {

            throw new BadRequestException(
                    "Property is not available for booking");
        }

        User owner = property.getOwner();

        if (owner.getAccountStatus() != AccountStatus.ACTIVE
                || owner.getApprovalStatus() != ApprovalStatus.APPROVED) {

            throw new BadRequestException(
                    "Property owner is not eligible to accept bookings");
        }

        Bed bed = bedRepository.findOneById(request.getBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found"));

        if (bed.getStatus() != BedStatus.AVAILABLE) {

            throw new BadRequestException(
                    "Bed is not available for booking");
        }

        boolean duplicateRequest = bookingRepository
                .existsByTenant_IdAndBed_IdAndStatusIn(
                        tenantId,
                        bed.getId(),
                        List.of(
                                BookingStatus.PENDING,
                                BookingStatus.APPROVED,
                                BookingStatus.CONFIRMED));

        if (duplicateRequest) {

            throw new ResourceAlreadyExistsException(
                    "You already have an ongoing request for this bed");
        }

        boolean hasActiveBooking = bookingRepository
                .existsByTenant_IdAndStatusIn(
                        tenantId,
                        List.of(
                                BookingStatus.APPROVED,
                                BookingStatus.CONFIRMED));

        if (hasActiveBooking) {

            throw new BadRequestException(
                    "You already have an active booking");
        }

        long pendingRequests = bookingRepository
                .countByTenant_IdAndStatus(
                        tenantId,
                        BookingStatus.PENDING);

        if (pendingRequests >= MAX_PENDING_REQUESTS) {

            throw new BadRequestException(
                    "Maximum pending booking request limit reached");
        }

        Booking booking = new Booking();

        booking.setTenant(tenant);
        booking.setBed(bed);
        booking.setRequestedMoveInDate(
                request.getRequestedMoveInDate());
        booking.setStatus(BookingStatus.PENDING);

        Booking savedBooking = bookingRepository.save(booking);

        return toBookingResponse(savedBooking);
    }

    @Transactional(readOnly = true)
    public BookingPageResponse getMyBookings(
            UUID tenantId,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException(
                    "Invalid pagination parameters");
        }

        Sort sorting = Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.asc("id"));

        PageRequest pageable = PageRequest.of(
                page, size, sorting);

        Page<Booking> bookings = bookingRepository
                .findByTenant_Id(tenantId, pageable);

        List<BookingResponse> content = bookings.getContent()
                .stream()
                .map(this::toBookingResponse)
                .toList();

        BookingPageResponse response = new BookingPageResponse();

        response.setContent(content);
        response.setPage(bookings.getNumber());
        response.setSize(bookings.getSize());
        response.setTotalElements(bookings.getTotalElements());
        response.setTotalPages(bookings.getTotalPages());
        response.setFirst(bookings.isFirst());
        response.setLast(bookings.isLast());

        return response;
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(UUID tenantId, UUID bookingId) {

        Booking booking = bookingRepository
                .findByIdAndTenant_Id(bookingId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        return toBookingResponse(booking);
    }

    private BookingResponse toBookingResponse(Booking booking) {

        Bed bed = booking.getBed();
        Room room = bed.getRoom();
        PgProperty property = room.getProperty();
        User tenant = booking.getTenant();

        BookingResponse response = new BookingResponse();

        response.setId(booking.getId());

        response.setTenantId(tenant.getId());
        response.setTenantName(tenant.getName());

        response.setPropertyId(property.getId());
        response.setPropertyName(property.getName());

        response.setRoomId(room.getId());
        response.setRoomNumber(room.getRoomNumber());

        response.setBedId(bed.getId());
        response.setBedNumber(bed.getBedNumber());

        response.setStatus(booking.getStatus());

        response.setRequestedMoveInDate(
                booking.getRequestedMoveInDate());

        response.setAgreedMonthlyRent(
                booking.getAgreedMonthlyRent());

        response.setApprovedAt(booking.getApprovedAt());

        response.setReservationExpiresAt(
                booking.getReservationExpiresAt());

        response.setConfirmedAt(booking.getConfirmedAt());

        response.setCreatedAt(booking.getCreatedAt());
        response.setUpdatedAt(booking.getUpdatedAt());

        return response;
    }
}