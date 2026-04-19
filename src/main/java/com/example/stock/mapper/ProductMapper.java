package com.example.stock.mapper;

import com.example.stock.entity.Product;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.mapping.FetchType;

import java.util.List;

@Mapper
@CacheNamespace
public interface ProductMapper {

    // 基础CRUD
    @Select("SELECT * FROM product")
    List<Product> findAll();

    @Select("SELECT * FROM product WHERE id = #{id}")
    Product findById(Integer id);

    @Insert("INSERT INTO product(name, stock, category_id) VALUES(#{name}, #{stock}, #{categoryId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("UPDATE product SET name = #{name}, stock = #{stock}, category_id = #{categoryId} WHERE id = #{id}")
    int update(Product product);

    @Delete("DELETE FROM product WHERE id = #{id}")
    int delete(Integer id);

    // 更新库存
    @Update("UPDATE product SET stock = stock - #{quantity} WHERE id = #{productId} AND stock >= #{quantity}")
    int updateStock(@Param("productId") Integer productId, @Param("quantity") Integer quantity);

    // 增加库存
    @Update("UPDATE product SET stock = stock + #{quantity} WHERE id = #{productId}")
    int addStock(@Param("productId") Integer productId, @Param("quantity") Integer quantity);

    // 一对一关联查询：商品及其分类
    @Select("SELECT p.*, c.id as c_id, c.name as c_name, c.description as c_description " +
            "FROM product p LEFT JOIN category c ON p.category_id = c.id WHERE p.id = #{id}")
    @Results(id = "productWithCategory", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "category.id", column = "c_id"),
            @Result(property = "category.name", column = "c_name"),
            @Result(property = "category.description", column = "c_description")
    })
    Product findProductWithCategoryById(Integer id);

    // 一对多关联查询：商品及其所有出库记录
    @Select("SELECT * FROM product WHERE id = #{id}")
    @Results(id = "productWithRecords", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "category", column = "category_id",
                    one = @One(select = "com.example.stock.mapper.CategoryMapper.findById",
                            fetchType = FetchType.EAGER)),
            @Result(property = "outboundRecords", column = "id",
                    many = @Many(select = "com.example.stock.mapper.OutboundRecordMapper.findByProductId",
                            fetchType = FetchType.LAZY))
    })
    Product findProductWithOutboundRecords(Integer id);

    // 动态多条件查询（改为 SelectProvider，避免 <script>/<if> 解析报错）
    @SelectProvider(type = ProductSqlProvider.class, method = "searchProducts")
    @Results(id = "productList", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "stock", column = "stock"),
            @Result(property = "categoryId", column = "category_id"),
            @Result(property = "category", column = "category_id",
                    one = @One(select = "com.example.stock.mapper.CategoryMapper.findById",
                            fetchType = FetchType.EAGER))
    })
    List<Product> searchProducts(@Param("name") String name,
                                 @Param("minStock") Integer minStock,
                                 @Param("maxStock") Integer maxStock,
                                 @Param("categoryId") Integer categoryId);
}