// OutboundRequest.java
package com.example.stock.dto;

import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class OutboundRequest {
    @NotNull(message = "商品ID不能为空")
    private Integer productId;

    @NotNull(message = "出库数量不能为空")
    @Min(value = 1, message = "出库数量必须大于0")
    private Integer quantity;

    @NotNull(message = "操作人不能为空")
    private String operator;
}