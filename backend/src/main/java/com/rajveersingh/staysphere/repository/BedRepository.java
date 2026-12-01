package com.rajveersingh.staysphere.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.rajveersingh.staysphere.entity.Bed;
import com.rajveersingh.staysphere.enums.property.PropertyStatus;

import jakarta.persistence.LockModeType;

public interface BedRepository extends JpaRepository<Bed, UUID> {

        List<Bed> findByRoom_IdAndRoom_Property_Owner_Id(
                        UUID roomId, UUID ownerId);

        Optional<Bed> findByIdAndRoom_IdAndRoom_Property_Owner_Id(
                        UUID bedId, UUID roomId, UUID ownerId);

        boolean existsByRoom_IdAndBedNumber(
                        UUID roomId, String bedNumber);

        boolean existsByRoom_Id(UUID roomId);

        List<Bed> findByRoom_IdAndRoom_Property_IdAndRoom_Property_StatusOrderByBedNumberAsc(
                        UUID roomId,
                        UUID propertyId,
                        PropertyStatus status);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        Optional<Bed> findOneById(UUID bedId);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        Optional<Bed> findOneByIdAndRoom_IdAndRoom_Property_Owner_Id(
                        UUID bedId,
                        UUID roomId,
                        UUID ownerId);

        @Query("""
                        SELECT b.room.property.id
                        FROM Bed b
                        WHERE b.id = :bedId
                        """)
        Optional<UUID> findPropertyIdByBedId(
                        @org.springframework.data.repository.query.Param("bedId") UUID bedId);
}