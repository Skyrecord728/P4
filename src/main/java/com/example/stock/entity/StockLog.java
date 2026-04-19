package com.example.stock.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockLog {
    private Long logId;
    private Integer productId;
    private Integer outQuantity;
    private Date operateTime;
    private String result;
}