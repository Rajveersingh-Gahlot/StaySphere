package com.rajveersingh.staysphere.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rajveersingh.staysphere.dto.bed.BedResponse;
import com.rajveersingh.staysphere.dto.property.PropertyImageResponse;
import com.rajveersingh.staysphere.dto.room.RoomResponse;
import com.rajveersingh.staysphere.dto.tenant.TenantPropertyPageResponse;
import com.rajveersingh.staysphere.dto.tenant.TenantPropertyResponse;
import com.rajveersingh.staysphere.enums.property.PgType;
import com.rajveersingh.staysphere.service.TenantPropertyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tenant/properties")
@RequiredArgsConstructor
public class TenantPropertyController {

    private final TenantPropertyService tenantPropertyService;

    @GetMapping
    public ResponseEntity<TenantPropertyPageResponse> getProperties(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) PgType pgType,
            @RequestParam(required = false) BigDecimal minRent,
            @RequestParam(required = false) BigDecimal maxRent,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sort) {

        TenantPropertyPageResponse response = tenantPropertyService.getProperties(
                keyword,
                city,
                pgType,
                minRent,
                maxRent,
                page,
                size,
                sort);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{propertyId}")
    public ResponseEntity<TenantPropertyResponse> getPropertyById(@PathVariable UUID propertyId) {
        TenantPropertyResponse response = tenantPropertyService.getPropertyById(propertyId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{propertyId}/images")
    public ResponseEntity<List<PropertyImageResponse>> getPropertyImages(@PathVariable UUID propertyId) {

        List<PropertyImageResponse> response = tenantPropertyService.getPropertyImages(propertyId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{propertyId}/rooms")
    public ResponseEntity<List<RoomResponse>> getPropertyRooms(
            @PathVariable UUID propertyId) {

        List<RoomResponse> response = tenantPropertyService.getPropertyRooms(propertyId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{propertyId}/rooms/{roomId}/beds")
    public ResponseEntity<List<BedResponse>> getRoomBeds(
            @PathVariable UUID propertyId,
            @PathVariable UUID roomId) {

        List<BedResponse> response = tenantPropertyService.getRoomBeds(propertyId, roomId);

        return ResponseEntity.ok(response);
    }

}