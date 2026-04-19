// OutboundRecord.java
package com.example.stock.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class OutboundRecord implements Serializable {
    private static final long serialVersionUID = 3L;

    private Integer id;
    private Integer productId;
    private Integer quantity;
    private LocalDateTime outTime;
    private String operator;

    // 一对一关联
    private Product product;
}