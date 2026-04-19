// ProductService.java
package com.example.stock.service;

import com.example.stock.entity.Product;
import com.example.stock.exception.InsufficientStockException;

import java.util.List;

public interface ProductService {

    // 出库操作
    boolean outboundProduct(Integer productId, Integer quantity, String operator)
            throws InsufficientStockException;

    // 入库操作
    void inboundProduct(Integer productId, Integer quantity, String operator);

    // 根据ID查询商品详情（包含分类和出库记录）
    Product getProductDetailWithRecords(Integer id);

    // 多条件查询商品
    List<Product> searchProductsByCondition(String name, Integer minStock, Integer maxStock, Integer categoryId);

    // 获取所有商品
    List<Product> getAllProducts();

    // 根据ID查询商品
    Product getProductById(Integer id);

    // 新增商品
    Product addProduct(Product product);

    // 更新商品
    Product updateProduct(Product product);

    // 删除商品
    void deleteProduct(Integer id);

    // 获取所有分类
    List<com.example.stock.entity.Category> getAllCategories();
}