package com.rajveersingh.staysphere.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rajveersingh.staysphere.dto.tenant.TenantPropertyResponse;
import com.rajveersingh.staysphere.dto.property.PropertyImageResponse;
import com.rajveersingh.staysphere.dto.tenant.TenantPropertyPageResponse;
import com.rajveersingh.staysphere.entity.PgProperty;
import com.rajveersingh.staysphere.entity.PropertyImage;
import com.rajveersingh.staysphere.enums.property.PgType;
import com.rajveersingh.staysphere.enums.property.PropertyStatus;
import com.rajveersingh.staysphere.exception.BadRequestException;
import com.rajveersingh.staysphere.exception.ResourceNotFoundException;
import com.rajveersingh.staysphere.repository.PgPropertyRepository;
import com.rajveersingh.staysphere.repository.PropertyImageRepository;
import com.rajveersingh.staysphere.specification.PropertySpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TenantPropertyService {

    private final PgPropertyRepository propertyRepository;
    private final PropertyImageRepository propertyImageRepository;

    @Transactional(readOnly = true)
    public TenantPropertyPageResponse getProperties(
            String keyword,
            String city,
            PgType pgType,
            BigDecimal minRent,
            BigDecimal maxRent,
            int page,
            int size,
            String sort) {

        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException(
                    "Invalid pagination parameters");
        }

        if ((minRent != null && minRent.signum() < 0)
                || (maxRent != null && maxRent.signum() < 0)) {

            throw new BadRequestException("Rent cannot be negative");
        }

        if (minRent != null && maxRent != null
                && minRent.compareTo(maxRent) > 0) {

            throw new BadRequestException(
                    "Minimum rent cannot exceed maximum rent");
        }

        Sort sorting = switch (sort) {

            case "newest" -> Sort.by(
                    Sort.Order.desc("createdAt"),
                    Sort.Order.asc("id"));

            case "name" -> Sort.by(
                    Sort.Order.asc("name"),
                    Sort.Order.asc("id"));

            default -> throw new BadRequestException(
                    "Invalid sort option");
        };

        PageRequest pageable = PageRequest.of(page, size, sorting);

        Page<PgProperty> properties = propertyRepository.findAll(
                PropertySpecification.search(
                        keyword, city, pgType, minRent, maxRent),
                pageable);

        List<UUID> propertyIds = properties.getContent()
                .stream()
                .map(PgProperty::getId)
                .toList();

        Map<UUID, String> coverImages = propertyIds.isEmpty()
                ? Map.of()
                : propertyImageRepository
                        .findByProperty_IdInAndIsCoverTrue(propertyIds)
                        .stream()
                        .collect(Collectors.toMap(
                                image -> image.getProperty().getId(),
                                PropertyImage::getImageUrl));

        List<TenantPropertyResponse> content = properties.getContent()
                .stream()
                .map(property -> toTenantPropertyResponse(
                        property, coverImages.get(property.getId())))
                .toList();

        TenantPropertyPageResponse response = new TenantPropertyPageResponse();

        response.setContent(content);
        response.setPage(properties.getNumber());
        response.setSize(properties.getSize());
        response.setTotalElements(properties.getTotalElements());
        response.setTotalPages(properties.getTotalPages());
        response.setFirst(properties.isFirst());
        response.setLast(properties.isLast());

        return response;
    }

    @Transactional(readOnly = true)
    public TenantPropertyResponse getPropertyById(UUID propertyId) {

        PgProperty property = propertyRepository
                .findByIdAndStatus(propertyId, PropertyStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        String coverImageUrl = propertyImageRepository
                .findByProperty_IdAndIsCoverTrue(propertyId)
                .map(PropertyImage::getImageUrl)
                .orElse(null);

        return toTenantPropertyResponse(property, coverImageUrl);
    }

    @Transactional(readOnly = true)
    public List<PropertyImageResponse> getPropertyImages(UUID propertyId) {

        propertyRepository.findByIdAndStatus(propertyId, PropertyStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        List<PropertyImage> images = propertyImageRepository
                .findByProperty_IdAndProperty_StatusOrderByIsCoverDescCreatedAtAscIdAsc(
                    propertyId,PropertyStatus.ACTIVE);

        return images.stream()
                .map(this::toPropertyImageResponse)
                .toList();
    }

    private PropertyImageResponse toPropertyImageResponse(PropertyImage image) {

        PropertyImageResponse response = new PropertyImageResponse();

        response.setId(image.getId());
        response.setPropertyId(image.getProperty().getId());
        response.setImageUrl(image.getImageUrl());
        response.setCover(image.isCover());
        response.setCreatedAt(image.getCreatedAt());
        response.setUpdatedAt(image.getUpdatedAt());

        return response;
    }

    private TenantPropertyResponse toTenantPropertyResponse(
            PgProperty property, String coverImageUrl) {

        TenantPropertyResponse response = new TenantPropertyResponse();

        response.setId(property.getId());
        response.setName(property.getName());
        response.setDescription(property.getDescription());
        response.setAddress(property.getAddress());
        response.setCity(property.getCity());
        response.setState(property.getState());
        response.setPincode(property.getPincode());
        response.setPgType(property.getPgType());
        response.setCoverImageUrl(coverImageUrl);

        return response;
    }
}