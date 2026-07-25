-- =====================================================
-- 宠物商城管理系统 数据库脚本
-- 数据库：pet_mall  字符集：utf8mb4
-- 默认账号：管理员 admin/123456  测试用户 test/123456
-- =====================================================

CREATE DATABASE IF NOT EXISTS pet_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE pet_mall;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------- 用户表 ----------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `gender` TINYINT DEFAULT 0 COMMENT '0未知 1男 2女',
  `role` TINYINT NOT NULL DEFAULT 0 COMMENT '0普通用户 1管理员',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0正常 1禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------- 商品分类 ----------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `icon` VARCHAR(255) DEFAULT NULL COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ---------- 商品 ----------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `subtitle` VARCHAR(200) DEFAULT NULL COMMENT '副标题',
  `main_image` VARCHAR(255) DEFAULT NULL COMMENT '主图',
  `images` TEXT COMMENT '商品图片(逗号分隔)',
  `detail` TEXT COMMENT '商品详情',
  `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `sales` INT NOT NULL DEFAULT 0 COMMENT '销量',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ---------- 购物车 ----------
DROP TABLE IF EXISTS `cart_item`;
CREATE TABLE `cart_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `checked` TINYINT NOT NULL DEFAULT 1 COMMENT '0未选中 1选中',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ---------- 收货地址 ----------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `receiver` VARCHAR(50) NOT NULL COMMENT '收货人',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `province` VARCHAR(30) NOT NULL COMMENT '省',
  `city` VARCHAR(30) NOT NULL COMMENT '市',
  `district` VARCHAR(30) NOT NULL COMMENT '区/县',
  `detail` VARCHAR(200) NOT NULL COMMENT '详细地址',
  `is_default` TINYINT NOT NULL DEFAULT 0 COMMENT '0非默认 1默认',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ---------- 订单 ----------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `total_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品总金额',
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  `pay_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0待付款 1待发货 2待收货 3已完成 4已取消',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人',
  `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货电话',
  `receiver_address` VARCHAR(255) NOT NULL COMMENT '收货地址',
  `user_coupon_id` BIGINT DEFAULT NULL COMMENT '使用的用户优惠券ID',
  `pay_type` VARCHAR(20) DEFAULT NULL COMMENT '支付方式',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '订单备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ---------- 订单项 ----------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称快照',
  `product_image` VARCHAR(255) DEFAULT NULL COMMENT '商品图片快照',
  `price` DECIMAL(10,2) NOT NULL COMMENT '成交单价',
  `quantity` INT NOT NULL COMMENT '数量',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '小计金额',
  `commented` TINYINT NOT NULL DEFAULT 0 COMMENT '0未评价 1已评价',
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

-- ---------- 收藏 ----------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏表';

-- ---------- 评价 ----------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `order_item_id` BIGINT NOT NULL COMMENT '订单项ID',
  `content` VARCHAR(500) NOT NULL COMMENT '评价内容',
  `score` TINYINT NOT NULL DEFAULT 5 COMMENT '评分1-5',
  `images` VARCHAR(1000) DEFAULT NULL COMMENT '图片(逗号分隔)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- ---------- 优惠券 ----------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` VARCHAR(50) NOT NULL COMMENT '优惠券名称',
  `threshold_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '满减门槛',
  `discount_amount` DECIMAL(10,2) NOT NULL COMMENT '立减金额',
  `total_count` INT NOT NULL DEFAULT -1 COMMENT '发放总量 -1不限量',
  `received_count` INT NOT NULL DEFAULT 0 COMMENT '已领取数量',
  `valid_start` DATETIME NOT NULL COMMENT '有效期开始',
  `valid_end` DATETIME NOT NULL COMMENT '有效期结束',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ---------- 用户优惠券 ----------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
  `order_id` BIGINT DEFAULT NULL COMMENT '使用的订单ID',
  `receive_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `use_time` DATETIME DEFAULT NULL COMMENT '使用时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ---------- 轮播图 ----------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `title` VARCHAR(100) DEFAULT NULL COMMENT '标题',
  `image` VARCHAR(255) NOT NULL COMMENT '图片',
  `product_id` BIGINT DEFAULT NULL COMMENT '跳转商品ID',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0隐藏 1显示',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- ---------- 公告 ----------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `content` TEXT COMMENT '内容',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0隐藏 1显示',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 初始化数据
-- 密码均为 123456 的 BCrypt 加密结果
-- =====================================================

INSERT INTO `user` (`username`,`password`,`nickname`,`avatar`,`phone`,`role`,`status`) VALUES
('admin','$2b$10$GZSYmNbzY3btZ39q6aXJhu3iQmPy3XRr9W8givWpM/Si2EEpJ/v7O','系统管理员','/uploads/seed/avatar-admin.svg','13800000001',1,0),
('test','$2b$10$GZSYmNbzY3btZ39q6aXJhu3iQmPy3XRr9W8givWpM/Si2EEpJ/v7O','测试用户','/uploads/seed/avatar-default.svg','13800000002',0,0);

INSERT INTO `category` (`name`,`icon`,`sort`,`status`) VALUES
('狗狗主粮','🐶',1,1),
('猫猫主粮','🐱',2,1),
('宠物零食','🦴',3,1),
('宠物玩具','🎾',4,1),
('清洁洗护','🛁',5,1),
('窝垫服饰','🛏️',6,1);

INSERT INTO `product` (`category_id`,`name`,`subtitle`,`main_image`,`images`,`detail`,`price`,`stock`,`sales`,`status`) VALUES
(1,'全价冻干双拼犬粮 10kg','冻干生骨肉+低温烘焙，全犬期适用','/uploads/seed/p1.png','/uploads/seed/p1.png','【适用阶段】全犬期\n【主要成分】鸡肉、鸭肉、冻干生骨肉、红薯、豌豆\n【规格】10kg/袋\n低温烘焙工艺锁住营养，冻干添加量高达15%，适口性极佳，呵护肠胃健康。',299.00,200,586,1),
(1,'小型犬幼犬奶糕粮 2.5kg','羊奶粉+乳清蛋白，离乳期必备','/uploads/seed/p2.png','/uploads/seed/p2.png','专为1-4月龄幼犬研制，颗粒小巧易咀嚼，添加DHA助力脑部发育。',89.00,150,320,1),
(1,'成犬牛肉味天然粮 5kg','无谷低敏，亮毛护肤','/uploads/seed/p3.png','/uploads/seed/p3.png','无谷配方减少过敏风险，牛肉高蛋白，添加鱼油和卵磷脂，毛发更亮泽。',159.00,180,245,1),
(2,'全价鲜肉猫粮 6kg','85%动物性原料，高肉高蛋白','/uploads/seed/p4.png','/uploads/seed/p4.png','鲜肉直灌工艺，粗蛋白≥40%，满足猫咪肉食天性，全猫期适用。',269.00,220,723,1),
(2,'幼猫奶糕罐头组合装','离乳期幼猫营养套餐','/uploads/seed/p5.png','/uploads/seed/p5.png','含羊奶粉+慕斯奶糕罐头12罐，细腻易舔食，助力幼猫健康成长。',129.00,120,198,1),
(2,'成猫泌尿道呵护粮 3kg','蔓越莓配方，呵护泌尿','/uploads/seed/p6.png','/uploads/seed/p6.png','低镁配方+蔓越莓提取物，维持尿液弱酸性，适合成猫长期食用。',189.00,160,167,1),
(3,'冻干鸡肉粒 100g','纯肉冻干，猫犬通用','/uploads/seed/p7.png','/uploads/seed/p7.png','-36℃低温冻干，0添加，高蛋白低脂肪，训练奖励首选。',39.90,500,1024,1),
(3,'磨牙洁齿骨 混合装','洁齿去口臭，耐磨耐咬','/uploads/seed/p8.png','/uploads/seed/p8.png','天然牛皮制作，添加薄荷因子，清洁牙齿同时清新口气。',29.90,400,856,1),
(4,'猫抓板猫窝二合一','耐磨瓦楞纸，可抓可睡','/uploads/seed/p9.png','/uploads/seed/p9.png','高密度瓦楞纸，耐抓不掉屑，弧形设计贴合猫咪身体曲线。',45.00,300,412,1),
(4,'狗狗发声玩具三件套','乳胶材质，洁齿耐咬','/uploads/seed/p10.png','/uploads/seed/p10.png','天然乳胶安全无毒，内置发声器，缓解狗狗分离焦虑。',35.00,260,289,1),
(5,'宠物沐浴露 500ml','氨基酸配方，温和不刺激','/uploads/seed/p11.png','/uploads/seed/p11.png','氨基酸表活+芦荟精华，温和清洁，留香持久，猫犬通用。',59.00,280,345,1),
(5,'宠物除臭喷雾 300ml','生物酶分解，根源除臭','/uploads/seed/p12.png','/uploads/seed/p12.png','生物酶技术分解异味分子，可用于猫砂盆、窝垫、车内等场景。',32.00,350,278,1),
(6,'四季通用宠物窝','可拆洗，防滑底','/uploads/seed/p13.png','/uploads/seed/p13.png','高回弹PP棉填充，外套可拆洗，底部防滑颗粒设计。',79.00,190,156,1),
(6,'宠物潮牌卫衣','加绒保暖，多尺码','/uploads/seed/p14.png','/uploads/seed/p14.png','精梳棉加绒面料，柔软亲肤，XS-XXL六码可选。',49.00,220,201,1);

INSERT INTO `banner` (`title`,`image`,`product_id`,`sort`,`status`) VALUES
('鲜肉猫粮 新品上市','/uploads/seed/b1.png',4,1,1),
('冻干零食 第二件半价','/uploads/seed/b2.png',7,2,1),
('新用户立享优惠券','/uploads/seed/b3.png',NULL,3,1);

INSERT INTO `notice` (`title`,`content`,`status`) VALUES
('平台上线公告','亲爱的铲屎官们，宠物商城正式上线啦！全场满100减10，欢迎选购。',1),
('物流配送说明','默认快递48小时内发货，生鲜冻干类商品全程冷链配送，请放心购买。',1),
('售后服务承诺','支持7天无理由退换货（食品类开封后除外），如有问题请联系在线客服。',1);

INSERT INTO `coupon` (`name`,`threshold_amount`,`discount_amount`,`total_count`,`received_count`,`valid_start`,`valid_end`,`status`) VALUES
('新客满100减10',100.00,10.00,-1,0,'2026-01-01 00:00:00','2027-12-31 23:59:59',1),
('囤货满200减30',200.00,30.00,1000,0,'2026-01-01 00:00:00','2027-12-31 23:59:59',1),
('零食满50减5',50.00,5.00,500,0,'2026-01-01 00:00:00','2027-12-31 23:59:59',1);
