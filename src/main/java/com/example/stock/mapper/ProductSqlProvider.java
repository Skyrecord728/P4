package com.example.stock.mapper;

import org.apache.ibatis.jdbc.SQL;

import java.util.Map;

public class ProductSqlProvider {

    /**
     * 对应 ProductMapper#searchProducts 的 @Param 参数。
     * MyBatis 会把参数按名称放进 Map：
     * name / minStock / maxStock / categoryId
     */
    public String searchProducts(Map<String, Object> params) {
        final Object name = params.get("name");
        final Object minStock = params.get("minStock");
        final Object maxStock = params.get("maxStock");
        final Object categoryId = params.get("categoryId");

        return new SQL() {{
            SELECT("p.*");
            FROM("product p");

            if (name != null && name.toString().trim().length() > 0) {
                // 这里用 CONCAT('%', #{name}, '%')，避免自己拼接引号
                WHERE("p.name LIKE CONCAT('%', #{name}, '%')");
            }
            if (minStock != null) {
                WHERE("p.stock >= #{minStock}");
            }
            if (maxStock != null) {
                WHERE("p.stock <= #{maxStock}");
            }
            if (categoryId != null) {
                WHERE("p.category_id = #{categoryId}");
            }

            ORDER_BY("p.id ASC");
        }}.toString();
    }
}