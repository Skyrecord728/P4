package com.example.stock.mapper;

import org.apache.ibatis.jdbc.SQL;

import java.util.Map;

public class OutboundRecordSqlProvider {

    /**
     * 对应 OutboundRecordMapper#findRecordsByTimeRange 的 @Param 参数：
     * startTime / endTime / productId / operator
     */
    public String findRecordsByTimeRange(Map<String, Object> params) {
        Object startTime = params.get("startTime");
        Object endTime = params.get("endTime");
        Object productId = params.get("productId");
        Object operator = params.get("operator");

        return new SQL() {{
            SELECT("r.*");
            SELECT("p.name AS product_name");
            FROM("outbound_record r");
            LEFT_OUTER_JOIN("product p ON r.product_id = p.id");

            if (startTime != null && startTime.toString().trim().length() > 0) {
                WHERE("r.out_time >= #{startTime}");
            }
            if (endTime != null && endTime.toString().trim().length() > 0) {
                WHERE("r.out_time <= #{endTime}");
            }
            if (productId != null) {
                WHERE("r.product_id = #{productId}");
            }
            if (operator != null && operator.toString().trim().length() > 0) {
                WHERE("r.operator LIKE CONCAT('%', #{operator}, '%')");
            }

            ORDER_BY("r.out_time DESC");
        }}.toString();
    }
}