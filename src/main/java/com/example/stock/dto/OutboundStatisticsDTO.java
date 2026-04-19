package com.example.stock.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboundStatisticsDTO {
    private String productName;
    private String categoryName;
    private Integer totalOutQuantity;
    private Integer outCount;
    private LocalDateTime lastOutTime;
    private String operator;
}