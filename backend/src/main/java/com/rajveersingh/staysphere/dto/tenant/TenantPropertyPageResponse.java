package com.rajveersingh.staysphere.dto.tenant;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantPropertyPageResponse {

    private List<TenantPropertyResponse> content;

    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    private boolean first;
    private boolean last;
}