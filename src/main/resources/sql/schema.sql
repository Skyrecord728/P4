-- schema.sql
DROP DATABASE IF EXISTS stock_db;
CREATE DATABASE stock_db;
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
                         stock INT NOT NULL DEFAULT 0,
                         category_id INT,
                         FOREIGN KEY (category_id) REFERENCES category(id)
);

-- 出库记录表
CREATE TABLE outbound_record (
                                 id INT PRIMARY KEY AUTO_INCREMENT,
                                 product_id INT NOT NULL,
                                 quantity INT NOT NULL,
                                 out_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 operator VARCHAR(50),
                                 FOREIGN KEY (product_id) REFERENCES product(id)
);

-- 插入初始数据
INSERT INTO category (name, description) VALUES
                                             ('饮料', '各种饮品'),
                                             ('零食', '休闲食品'),
                                             ('日用', '日常用品');

INSERT INTO product (name, stock, category_id) VALUES
                                                   ('可口可乐', 100, 1),
                                                   ('百事可乐', 80, 1),
                                                   ('乐事薯片', 50, 2),
                                                   ('奥利奥饼干', 120, 2),
                                                   ('康师傅红烧牛肉面', 200, 2),
                                                   ('飘柔洗发水', 60, 3),
                                                   ('舒肤佳香皂', 150, 3);

-- 插入出库记录
INSERT INTO outbound_record (product_id, quantity, out_time, operator) VALUES
                                                                           (1, 10, '2024-01-15 10:30:00', '张三'),
                                                                           (1, 5, '2024-01-20 14:20:00', '李四'),
                                                                           (2, 8, '2024-01-18 09:15:00', '王五'),
                                                                           (3, 15, '2024-01-22 16:45:00', '张三'),
                                                                           (4, 20, '2024-01-25 11:00:00', '李四');