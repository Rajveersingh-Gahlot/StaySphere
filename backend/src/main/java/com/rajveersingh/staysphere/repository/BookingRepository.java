package com.rajveersingh.staysphere.repository;

import java.util.Collection;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rajveersingh.staysphere.entity.Booking;
import com.rajveersingh.staysphere.enums.booking.BookingStatus;

public interface BookingRepository
        extends JpaRepository<Booking, UUID> {

    boolean existsByBed_Id(UUID bedId);

    boolean existsByBed_Room_Id(UUID roomId);

    boolean existsByBed_Room_Property_IdAndStatusIn(
            UUID propertyId,
            Collection<BookingStatus> statuses);
}