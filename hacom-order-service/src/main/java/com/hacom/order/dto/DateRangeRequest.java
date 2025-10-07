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
public class DateRangeRequest {
    
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
}
