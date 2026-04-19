// ProductServiceImpl.java
package com.example.stock.service.impl;

import com.example.stock.entity.OutboundRecord;
import com.example.stock.entity.Product;
import com.example.stock.exception.InsufficientStockException;
import com.example.stock.mapper.CategoryMapper;
import com.example.stock.mapper.OutboundRecordMapper;
import com.example.stock.mapper.ProductMapper;
import com.example.stock.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private OutboundRecordMapper outboundRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean outboundProduct(Integer productId, Integer quantity, String operator)
            throws InsufficientStockException {

        // 1. 查询商品
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在，ID: " + productId);
        }

        // 2. 检查库存是否充足
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(
                    String.format("商品【%s】库存不足，当前库存：%d，出库数量：%d",
                            product.getName(), product.getStock(), quantity));
        }

        // 3. 扣减库存
        int rows = productMapper.updateStock(productId, quantity);
        if (rows == 0) {
            throw new RuntimeException("库存更新失败，可能库存已被其他操作修改");
        }

        // 4. 插入出库记录
        OutboundRecord record = new OutboundRecord();
        record.setProductId(productId);
        record.setQuantity(quantity);
        record.setOutTime(LocalDateTime.now());
        record.setOperator(operator);

        int result = outboundRecordMapper.insert(record);
        if (result == 0) {
            throw new RuntimeException("出库记录插入失败");
        }

        log.info("出库成功：商品ID={}，数量={}，操作人={}", productId, quantity, operator);

        // 测试事务回滚（注释掉正常使用，需要测试时打开）
        // if (result > 0) {
        //     throw new RuntimeException("模拟异常，测试事务回滚");
        // }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inboundProduct(Integer productId, Integer quantity, String operator) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            throw new RuntimeException("商品不存在，ID: " + productId);
        }

        // 增加库存
        int rows = productMapper.addStock(productId, quantity);
        if (rows == 0) {
            throw new RuntimeException("入库失败");
        }

        // 可以记录入库记录（如果需要）
        log.info("入库成功：商品ID={}，数量={}，操作人={}", productId, quantity, operator);
    }

    @Override
    public Product getProductDetailWithRecords(Integer id) {
        Product product = productMapper.findProductWithOutboundRecords(id);
        if (product == null) {
            throw new RuntimeException("商品不存在，ID: " + id);
        }
        return product;
    }

    @Override
    public List<Product> searchProductsByCondition(String name, Integer minStock,
                                                   Integer maxStock, Integer categoryId) {
        return productMapper.searchProducts(name, minStock, maxStock, categoryId);
    }

    @Override
    public List<Product> getAllProducts() {
        return productMapper.findAll();
    }

    @Override
    public Product getProductById(Integer id) {
        Product product = productMapper.findById(id);
        if (product == null) {
            throw new RuntimeException("商品不存在，ID: " + id);
        }
        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Product addProduct(Product product) {
        // 验证分类是否存在
        com.example.stock.entity.Category category = categoryMapper.findById(product.getCategoryId());
        if (category == null) {
            throw new RuntimeException("分类不存在，ID: " + product.getCategoryId());
        }

        int result = productMapper.insert(product);
        if (result == 0) {
            throw new RuntimeException("商品添加失败");
        }

        return product;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Product updateProduct(Product product) {
        if (product.getId() == null) {
            throw new RuntimeException("商品ID不能为空");
        }

        Product existingProduct = productMapper.findById(product.getId());
        if (existingProduct == null) {
            throw new RuntimeException("商品不存在，ID: " + product.getId());
        }

        int result = productMapper.update(product);
        if (result == 0) {
            throw new RuntimeException("商品更新失败");
        }

        return productMapper.findById(product.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Integer id) {
        // 检查商品是否有出库记录
        List<OutboundRecord> records = outboundRecordMapper.findByProductId(id);
        if (!records.isEmpty()) {
            throw new RuntimeException("商品存在出库记录，不能删除");
        }

        int result = productMapper.delete(id);
        if (result == 0) {
            throw new RuntimeException("商品删除失败，可能商品不存在");
        }
    }

    @Override
    public List<com.example.stock.entity.Category> getAllCategories() {
        return categoryMapper.findAll();
    }
}