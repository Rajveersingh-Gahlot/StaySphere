package com.rajveersingh.staysphere.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rajveersingh.staysphere.entity.Booking;
import com.rajveersingh.staysphere.enums.booking.BookingStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

        boolean existsByBed_Id(UUID bedId);

        boolean existsByBed_Room_Id(UUID roomId);

        boolean existsByBed_Room_Property_IdAndStatusIn(UUID propertyId, Collection<BookingStatus> statuses);

        boolean existsByTenant_IdAndBed_IdAndStatusIn(UUID tenantId, UUID bedId, Collection<BookingStatus> statuses);

        boolean existsByTenant_IdAndStatusIn(UUID tenantId, Collection<BookingStatus> statuses);

        long countByTenant_IdAndStatus(UUID tenantId, BookingStatus status);

        @EntityGraph(attributePaths = {
                        "tenant",
                        "bed",
                        "bed.room",
                        "bed.room.property"
        })
        Page<Booking> findByTenant_Id(UUID tenantId, Pageable pageable);

        @EntityGraph(attributePaths = {
                        "tenant",
                        "bed",
                        "bed.room",
                        "bed.room.property"
        })
        Optional<Booking> findByIdAndTenant_Id(UUID bookingId, UUID tenantId);
}