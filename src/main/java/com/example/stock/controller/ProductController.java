// ProductController.java
package com.example.stock.controller;

import com.example.stock.dto.OutboundRequest;
import com.example.stock.entity.Product;
import com.example.stock.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 获取商品详情（包含分类信息和出库记录）
     * GET /api/products/{id}/detail
     */
    @GetMapping("/{id}/detail")
    public ResponseEntity<Map<String, Object>> getProductDetail(@PathVariable Integer id) {
        try {
            Product product = productService.getProductDetailWithRecords(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", product);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 多条件查询商品
     * GET /api/products/search?name=可乐&minStock=10&maxStock=100&categoryId=1
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minStock,
            @RequestParam(required = false) Integer maxStock,
            @RequestParam(required = false) Integer categoryId) {

        try {
            List<Product> products = productService.searchProductsByCondition(name, minStock, maxStock, categoryId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "查询成功");
            response.put("data", products);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 出库操作
     * POST /api/products/outbound
     * 请求体：{"productId":1, "quantity":5, "operator":"张三"}
     */
    @PostMapping("/outbound")
    public ResponseEntity<Map<String, Object>> outbound(@Valid @RequestBody OutboundRequest request) {
        try {
            boolean success = productService.outboundProduct(
                    request.getProductId(),
                    request.getQuantity(),
                    request.getOperator()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "出库成功" : "出库失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 健康检查接口
     * GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Stock Management System");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}