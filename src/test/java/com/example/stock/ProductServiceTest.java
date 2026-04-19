// ProductServiceTest.java
package com.example.stock;

import com.example.stock.entity.Product;
import com.example.stock.mapper.ProductMapper;
import com.example.stock.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
@Transactional
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductMapper productMapper;

    @Test
    void testSearchProducts() {
        // 测试1：按商品名称模糊查询
        List<Product> result1 = productService.searchProductsByCondition("可乐", null, null, null);
        assertNotNull(result1);
        assertTrue(result1.size() > 0);
        log.info("按名称查询结果数量: {}", result1.size());

        // 测试2：按库存范围查询
        List<Product> result2 = productService.searchProductsByCondition(null, 50, 100, null);
        assertNotNull(result2);
        assertTrue(result2.size() > 0);
        log.info("按库存范围查询结果数量: {}", result2.size());

        // 测试3：按分类和商品名称组合查询
        List<Product> result3 = productService.searchProductsByCondition("薯片", null, null, 2);
        assertNotNull(result3);
        assertEquals(1, result3.size());
        log.info("组合查询结果数量: {}", result3.size());

        // 测试4：所有条件组合查询
        List<Product> result4 = productService.searchProductsByCondition("可乐", 10, 200, 1);
        assertNotNull(result4);
        assertTrue(result4.size() > 0);
        log.info("所有条件组合查询结果数量: {}", result4.size());
    }

    @Test
    void testFindProductWithCategoryById() {
        // 查询商品及其分类
        Product product = productMapper.findProductWithCategoryById(1);
        assertNotNull(product);
        assertNotNull(product.getCategory());
        assertEquals("饮料", product.getCategory().getName());
        log.info("商品[{}]的分类是: {}", product.getName(), product.getCategory().getName());
    }

    @Test
    void testFindProductWithOutboundRecords() {
        // 查询商品及其出库记录
        Product product = productMapper.findProductWithOutboundRecords(1);
        assertNotNull(product);
        assertNotNull(product.getOutboundRecords());
        log.info("商品[{}]的出库记录数量: {}", product.getName(), product.getOutboundRecords().size());
    }

    @Test
    void testOutboundTransaction() {
        // 记录出库前的库存
        Product beforeProduct = productMapper.findById(1);
        int initialStock = beforeProduct.getStock();
        int outboundQuantity = 5;

        try {
            // 执行出库操作
            productService.outboundProduct(1, outboundQuantity, "测试用户");

            // 验证库存已扣减
            Product afterProduct = productMapper.findById(1);
            assertEquals(initialStock - outboundQuantity, afterProduct.getStock());
            log.info("出库成功，库存从{}减少到{}", initialStock, afterProduct.getStock());

        } catch (Exception e) {
            fail("出库操作失败: " + e.getMessage());
        }
    }

    @Test
    void testOutboundTransactionRollback() {
        // 记录出库前的库存
        Product beforeProduct = productMapper.findById(1);
        int initialStock = beforeProduct.getStock();
        int outboundQuantity = 5;

        try {
            // 这里应该模拟一个会导致事务回滚的场景
            // 例如：出库数量超过库存
            productService.outboundProduct(1, 999999, "测试用户");
            fail("应该抛出库存不足异常");

        } catch (Exception e) {
            // 验证库存没有变化（事务回滚）
            Product afterProduct = productMapper.findById(1);
            assertEquals(initialStock, afterProduct.getStock());
            log.info("事务回滚成功，库存保持不变: {}", afterProduct.getStock());
        }
    }
}