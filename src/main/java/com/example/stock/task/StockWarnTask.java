package com.example.stock.task;

import com.example.stock.entity.Product;
import com.example.stock.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

// ...

@Component
public class StockWarnTask {

    private static final Logger log = LoggerFactory.getLogger(StockWarnTask.class); // 👈 添加这一行

    @Autowired
    private ProductService productService;

    @Value("${stock.warn-threshold:10}")
    private Integer warnThreshold;

    @Scheduled(fixedRate = 600000) // 10分钟
    public void checkStockWarning() {
        log.info("开始执行库存预警检查..."); // 现在不会报错了

        // 第一次查询
        List<Product> products = productService.getAllProducts();
        log.info("第一次查询，获取商品数量: {}", products.size());

        // 第二次查询，验证二级缓存
        products = productService.getAllProducts();
        log.info("第二次查询，验证二级缓存效果");

        // 检查库存预警
        List<Product> lowStockProducts = products.stream()
                .filter(p -> p.getStock() < warnThreshold)
                .collect(Collectors.toList());

        if (!lowStockProducts.isEmpty()) {
            log.warn("发现 {} 个商品库存低于阈值 {}:",
                    lowStockProducts.size(), warnThreshold);
            lowStockProducts.forEach(p ->
                    log.warn("商品ID: {}, 名称: {}, 库存: {}",
                            p.getId(), p.getName(), p.getStock()));
        }
    }
}