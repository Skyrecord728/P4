package com.example.stock.service;

import com.example.stock.entity.Product;
import com.example.stock.exception.InsufficientStockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@Rollback
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Test
    void testAddProduct() {
        Product product = new Product();
        product.setName("测试商品");
        product.setStock(100);

        Product savedProduct = productService.addProduct(product);
        assertNotNull(savedProduct.getId());
        assertEquals("测试商品", savedProduct.getName());
    }

    @Test
    void testOutboundProductSuccess() {
        // 先添加商品
        Product product = new Product();
        product.setName("测试商品");
        product.setStock(100);
        productService.addProduct(product);

        // 正常出库
        assertDoesNotThrow(() ->
                productService.outboundProduct(product.getId(), 10));
    }

    @Test
    void testOutboundProductInsufficientStock() {
        Product product = new Product();
        product.setName("测试商品");
        product.setStock(5);
        productService.addProduct(product);

        // 库存不足异常
        InsufficientStockException exception = assertThrows(InsufficientStockException.class, () ->
                productService.outboundProduct(product.getId(), 10));

        // 验证异常消息
        assertEquals("库存不足，当前库存：5", exception.getMessage());
    }
}