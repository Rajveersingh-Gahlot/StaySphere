package com.rajveersingh.staysphere.dto.tenant;

import java.util.UUID;

import com.rajveersingh.staysphere.enums.property.PgType;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantPropertyResponse {

    private UUID id;
    private String name;
    private String description;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private PgType pgType;
    private String coverImageUrl;
}