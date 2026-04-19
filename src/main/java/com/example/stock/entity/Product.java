// Product.java
package com.example.stock.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private Integer stock;
    private Integer categoryId;

    // 一对一关联
    private Category category;

    // 一对多关联
    private List<OutboundRecord> outboundRecords;
}