# P4商品库存管理系统

基于 Spring Boot + MyBatis 的商品库存管理系统，实现了商品分类管理、出库明细追踪、多条件组合查询等功能。

📋 功能特性

• ✅ 商品分类管理

• ✅ 商品库存管理

• ✅ 出库记录追踪

• ✅ 多条件动态查询

• ✅ 事务控制

• ✅ Druid 连接池

• ✅ 多环境配置

• ✅ RESTful API

• ✅ MyBatis 注解方式实现

• ✅ 一对一/一对多关联映射

• ✅ 动态SQL支持

🏗️ 技术栈

• 后端框架: Spring Boot 2.7.18

• 持久层: MyBatis

• 数据库: MySQL 8.0+

• 连接池: Druid

• 构建工具: Maven

• Java版本: JDK 1.8+

• 其他技术: Lombok、MyBatis二级缓存、Druid监控

📁 项目结构


stock-management/
├── src/main/java/com/example/stock/
│   ├── StockApplication.java          # 主启动类
│   ├── controller/                    # 控制器层
│   │   └── ProductController.java
│   ├── dto/                          # 数据传输对象
│   │   └── OutboundRequest.java
│   ├── entity/                       # 实体类
│   │   ├── Category.java
│   │   ├── Product.java
│   │   └── OutboundRecord.java
│   ├── mapper/                       # MyBatis Mapper接口
│   │   ├── CategoryMapper.java
│   │   ├── ProductMapper.java
│   │   └── OutboundRecordMapper.java
│   └── service/                      # 业务层
│       ├── ProductService.java
│       └── impl/
│           └── ProductServiceImpl.java
└── src/main/resources/
    ├── application.yaml              # 主配置文件
    ├── application-dev.yaml          # 开发环境配置
    ├── application-prod.yaml         # 生产环境配置
    └── sql/                          # SQL脚本
        └── schema.sql


🚀 快速开始

1. 环境准备

安装 MySQL

确保已安装 MySQL 8.0+ 版本

创建数据库

-- 创建数据库
CREATE DATABASE stock_db CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE stock_db;

-- 商品分类表
CREATE TABLE category (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(200)
);

-- 商品表
CREATE TABLE product (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    stock INT NOT NULL,
    category_id INT,
    FOREIGN KEY (category_id) REFERENCES category(id)
);

-- 出库记录表
CREATE TABLE outbound_record (
    id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    out_time DATETIME NOT NULL,
    operator VARCHAR(50),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- 插入初始数据
INSERT INTO category (name, description) VALUES
('饮料', '各种饮品'),
('零食', '休闲食品');

INSERT INTO product (name, stock, category_id) VALUES
('可乐', 100, 1),
('薯片', 50, 2),
('雪碧', 80, 1);


2. 配置修改

修改 src/main/resources/application-dev.yaml 中的数据库连接信息：
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/stock_db
    username: root
    password: your_password


3. 启动应用

方式1：使用 Maven

mvn clean spring-boot:run


方式2：打包后运行

mvn clean package
java -jar target/stock-management-1.0.0.jar


4. 访问地址

• 应用地址: http://localhost:8080/stock

• Druid 监控: http://localhost:8080/stock/druid

• Actuator 健康检查: http://localhost:8080/stock/actuator/health

• MyBatis SQL日志: 控制台输出

📖 API 接口文档

商品管理

方法 路径 描述 参数

GET /api/products/health 健康检查 无

GET /api/products/{id}/detail 获取商品详情 id: 商品ID

GET /api/products/search 多条件查询商品 见查询参数

POST /api/products/outbound 出库操作 JSON请求体

查询参数说明


GET /api/products/search


支持的查询参数：
• name (可选)：商品名称模糊查询

• minStock (可选)：最小库存

• maxStock (可选)：最大库存

• categoryId (可选)：分类ID

示例：

GET /api/products/search?name=可乐&minStock=10&maxStock=200&categoryId=1


出库请求体

{
  "productId": 1,
  "quantity": 5,
  "operator": "张三"
}


🔧 核心特性实现

1. 联表查询实现

一对一关联（商品-分类）

@Select("SELECT p.*, c.id as c_id, c.name as c_name, c.description as c_description " +
        "FROM product p LEFT JOIN category c ON p.category_id = c.id WHERE p.id = #{id}")
@Results(id = "productWithCategory", value = {
    @Result(property = "id", column = "id"),
    @Result(property = "category.id", column = "c_id"),
    @Result(property = "category.name", column = "c_name"),
    @Result(property = "category.description", column = "c_description")
})
Product findProductWithCategoryById(Integer id);


一对多关联（商品-出库记录）

@Select("SELECT * FROM product WHERE id = #{id}")
@Results(id = "productWithRecords", value = {
    @Result(property = "category", column = "category_id",
            one = @One(select = "com.example.stock.mapper.CategoryMapper.findById")),
    @Result(property = "outboundRecords", column = "id",
            many = @Many(select = "com.example.stock.mapper.OutboundRecordMapper.findByProductId"))
})
Product findProductWithOutboundRecords(Integer id);


2. 动态SQL实现

@Select("<script>" +
        "SELECT p.* FROM product p " +
        "<where>" +
        "    <if test='name != null and name.trim() != \"\"'>" +
        "        AND p.name LIKE CONCAT('%', #{name}, '%')" +
        "    </if>" +
        "    <if test='minStock != null'>" +
        "        AND p.stock &gt;= #{minStock}" +  // XML转义
        "    </if>" +
        "    <if test='maxStock != null'>" +
        "        AND p.stock &lt;= #{maxStock}" +  // XML转义
        "    </if>" +
        "    <if test='categoryId != null'>" +
        "        AND p.category_id = #{categoryId}" +
        "    </if>" +
        "</where>" +
        "</script>")
List<Product> searchProducts(@Param("name") String name,
                            @Param("minStock") Integer minStock,
                            @Param("maxStock") Integer maxStock,
                            @Param("categoryId") Integer categoryId);


3. 事务控制实现

@Service
public class ProductServiceImpl implements ProductService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean outboundProduct(Integer productId, Integer quantity, String operator) {
        // 1. 检查库存
        Product product = productMapper.findById(productId);
        if (product.getStock() < quantity) {
            throw new RuntimeException("库存不足");
        }
        
        // 2. 扣减库存
        int rows = productMapper.updateStock(productId, quantity);
        if (rows == 0) {
            throw new RuntimeException("库存更新失败");
        }
        
        // 3. 插入出库记录
        OutboundRecord record = new OutboundRecord();
        record.setProductId(productId);
        record.setQuantity(quantity);
        record.setOutTime(LocalDateTime.now());
        record.setOperator(operator);
        
        return outboundRecordMapper.insert(record) > 0;
    }
}


🎯 测试用例

1. 健康检查

curl -X GET http://localhost:8080/stock/api/products/health


2. 查询商品详情

curl -X GET http://localhost:8080/stock/api/products/1/detail


3. 多条件查询

curl -X GET "http://localhost:8080/stock/api/products/search?name=可乐&minStock=10&maxStock=200&categoryId=1"


4. 出库操作

curl -X POST http://localhost:8080/stock/api/products/outbound \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":5,"operator":"张三"}'


⚙️ 配置说明

多环境配置

开发环境 (application-dev.yaml)

spring:
  profiles: dev
  datasource:
    url: jdbc:mysql://localhost:3306/stock_db
    username: root
    password: 123456


生产环境 (application-prod.yaml)

spring:
  profiles: prod
  datasource:
    url: jdbc:mysql://prod-host:3306/stock_db_prod
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}


Druid 连接池配置

druid:
  initial-size: 5
  min-idle: 5
  max-active: 20
  max-wait: 60000
  validation-query: SELECT 1
  test-while-idle: true


MyBatis 配置

mybatis:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  type-aliases-package: com.example.stock.entity


🐛 常见问题解决

1. 启动时报错："元素内容必须由格式正确的字符数据或标记组成"

原因: MyBatis 注解中使用了 XML 特殊字符
解决: 在动态SQL中将 >= 改为 &gt;=，<= 改为 &lt;=

2. 序列化错误："No serializer found"

原因: MyBatis 懒加载代理对象无法序列化
解决: 
1. 将 fetchType = FetchType.LAZY 改为 fetchType = FetchType.EAGER
2. 在实体类添加 @JsonIgnoreProperties(value = {"handler"})

3. 数据库连接失败

解决:
1. 检查 MySQL 服务是否启动
2. 检查数据库连接配置
3. 检查防火墙设置

4. 404 错误

解决:
1. 确认访问路径是否正确：http://localhost:8080/stock/api/products/health
2. 检查应用是否成功启动
3. 查看控制台日志

📈 性能优化

1. MyBatis 二级缓存

@Mapper
@CacheNamespace
public interface ProductMapper {
    // 启用二级缓存
}


2. Druid 监控

访问 http://localhost:8080/stock/druid 查看：
• 数据库连接池状态

• SQL 执行统计

• 慢SQL查询

3. 分页查询

可根据需要添加分页功能：
@Select("SELECT * FROM product LIMIT #{offset}, #{pageSize}")
List<Product> findByPage(@Param("offset") int offset, @Param("pageSize") int pageSize);


📄 日志配置

logging:
  level:
    com.example.stock.mapper: debug
    org.springframework.transaction: debug
  file:
    name: logs/stock.log


📋 功能验证清单
基础CRUD功能

联表查询功能

动态SQL查询

事务控制

多环境配置

Druid连接池

RESTful API

单元测试

异常处理

输入验证

📄 许可证

MIT License

🤝 贡献指南

1. Fork 项目
2. 创建功能分支 (git checkout -b feature/AmazingFeature)
3. 提交更改 (git commit -m 'Add some AmazingFeature')
4. 推送到分支 (git push origin feature/AmazingFeature)
5. 开启 Pull Request

📞 支持与反馈

如有问题或建议，请通过以下方式联系：
• 提交 Issue

• 发送邮件

• 在项目页面留言

项目状态: ✅ 稳定可用  
最后更新: 2026-04-19  
版本: 1.0.0
