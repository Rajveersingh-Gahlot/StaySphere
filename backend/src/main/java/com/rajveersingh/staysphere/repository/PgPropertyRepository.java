package com.rajveersingh.staysphere.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;

import com.rajveersingh.staysphere.entity.PgProperty;
import com.rajveersingh.staysphere.enums.property.PropertyStatus;

import jakarta.persistence.LockModeType;

public interface PgPropertyRepository extends
        JpaRepository<PgProperty, UUID>,
        JpaSpecificationExecutor<PgProperty> {
    List<PgProperty> findByOwner_Id(UUID ownerId);

    Optional<PgProperty> findByIdAndOwner_Id(UUID id, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PgProperty> findOneByIdAndOwner_Id(UUID id, UUID ownerId);

    Optional<PgProperty> findByIdAndStatus(UUID propertyId, PropertyStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PgProperty> findOneById(UUID propertyId);
}
