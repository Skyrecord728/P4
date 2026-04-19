package com.example.stock.mapper;

import com.example.stock.entity.OutboundRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OutboundRecordMapper {

    @Insert("INSERT INTO outbound_record(product_id, quantity, out_time, operator) " +
            "VALUES(#{productId}, #{quantity}, #{outTime}, #{operator})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OutboundRecord record);

    @Select("SELECT * FROM outbound_record WHERE id = #{id}")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "quantity", column = "quantity"),
            @Result(property = "outTime", column = "out_time"),
            @Result(property = "operator", column = "operator"),
            @Result(property = "product", column = "product_id",
                    one = @One(select = "com.example.stock.mapper.ProductMapper.findById"))
    })
    OutboundRecord findById(Integer id);

    @Select("SELECT * FROM outbound_record WHERE product_id = #{productId} ORDER BY out_time DESC")
    List<OutboundRecord> findByProductId(Integer productId);

    // 动态时间段查询（改为 SelectProvider，避免 <script>/<if> 在注解里被当成 SQL 解析）
    @SelectProvider(type = OutboundRecordSqlProvider.class, method = "findRecordsByTimeRange")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "productId", column = "product_id"),
            @Result(property = "quantity", column = "quantity"),
            @Result(property = "outTime", column = "out_time"),
            @Result(property = "operator", column = "operator"),
            @Result(property = "product.id", column = "product_id"),
            @Result(property = "product.name", column = "product_name")
    })
    List<OutboundRecord> findRecordsByTimeRange(@Param("startTime") String startTime,
                                                @Param("endTime") String endTime,
                                                @Param("productId") Integer productId,
                                                @Param("operator") String operator);

    @Select("SELECT * FROM outbound_record")
    List<OutboundRecord> findAll();
}