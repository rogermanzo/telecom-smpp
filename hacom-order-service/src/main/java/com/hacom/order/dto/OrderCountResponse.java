package com.hacom.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCountResponse {
    
    private long totalOrders;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private String message;
}
