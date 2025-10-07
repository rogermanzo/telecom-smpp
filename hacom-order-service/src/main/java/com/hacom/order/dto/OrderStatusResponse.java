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
public class OrderStatusResponse {
    
    private String orderId;
    private String customerId;
    private String customerPhoneNumber;
    private String status;
    private OffsetDateTime timestamp;
    private String message;
}
