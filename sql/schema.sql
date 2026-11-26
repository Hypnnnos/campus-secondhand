-- ============================================================
-- 校园二手商品交易平台  数据库脚本
-- 数据库名：2024012265（课程要求：同组同学学号）
-- MySQL 8.0
-- ============================================================
DROP DATABASE IF EXISTS `2024012265`;
CREATE DATABASE `2024012265` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `2024012265`;

-- ------------------------------------------------------------
-- 1. 用户表（普通用户 / 商家 / 管理员 共用）
-- ------------------------------------------------------------
CREATE TABLE `user` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`         VARCHAR(50)  NOT NULL COMMENT '登录账号',
  `password`         VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
  `real_name`        VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
  `phone`            VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `email`            VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `city`             VARCHAR(50)  DEFAULT NULL COMMENT '城市',
  `gender`           TINYINT      DEFAULT 0 COMMENT '0未知 1男 2女',
  `bank_account`     VARCHAR(32)  DEFAULT NULL COMMENT '银行账号(16位)',
  `avatar`           VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `role`             VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER/MERCHANT/ADMIN',
  `status`           TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核 1正常 2审核驳回 3封禁',
  `reject_reason`    VARCHAR(255) DEFAULT NULL COMMENT '审核驳回原因',
  `shop_name`        VARCHAR(100) DEFAULT NULL COMMENT '店铺名称(商家)',
  `business_license` VARCHAR(255) DEFAULT NULL COMMENT '营业执照图片',
  `id_card`          VARCHAR(255) DEFAULT NULL COMMENT '身份证图片',
  `merchant_level`   INT          DEFAULT 1 COMMENT '商家等级1-5',
  `satisfaction`     DECIMAL(5,2) DEFAULT 100.00 COMMENT '商家好评率',
  `buyer_rate`       DECIMAL(5,2) DEFAULT 100.00 COMMENT '买家好评率',
  `total_sales`      DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计成交额',
  `points`           INT          DEFAULT 0 COMMENT '积分余额',
  `ban_until`        DATETIME     DEFAULT NULL COMMENT '限时封禁截止(禁止发布商品)',
  `shop_status`      TINYINT      DEFAULT 0 COMMENT '0营业 1关闭',
  `create_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `update_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`          TINYINT      DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_status` (`role`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 商家入驻申请表
-- ------------------------------------------------------------
CREATE TABLE `merchant_apply` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`          BIGINT       NOT NULL COMMENT '申请人',
  `shop_name`        VARCHAR(100) NOT NULL COMMENT '店铺名称',
  `business_license` VARCHAR(255) NOT NULL COMMENT '营业执照',
  `id_card`          VARCHAR(255) NOT NULL COMMENT '身份证',
  `status`           TINYINT      DEFAULT 0 COMMENT '0待审核 1通过 2驳回',
  `audit_remark`     VARCHAR(255) DEFAULT NULL,
  `create_time`      DATETIME     DEFAULT CURRENT_TIMESTAMP,
  `audit_time`       DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家入驻申请';

-- ------------------------------------------------------------
-- 3. 商品分类
-- ------------------------------------------------------------
CREATE TABLE `category` (
  `id`     INT         NOT NULL AUTO_INCREMENT,
  `name`   VARCHAR(50) NOT NULL,
  `sort`   INT         DEFAULT 0,
  `status` TINYINT     DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类';

-- ------------------------------------------------------------
-- 4. 商品表
-- ------------------------------------------------------------
CREATE TABLE `product` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT,
  `merchant_id`     BIGINT        NOT NULL COMMENT '商家ID',
  `category_id`     INT           NOT NULL COMMENT '分类ID',
  `name`            VARCHAR(120)  NOT NULL COMMENT '商品名称',
  `description`     TEXT          COMMENT '使用说明',
  `original_price`  DECIMAL(10,2) NOT NULL COMMENT '原价',
  `price`           DECIMAL(10,2) NOT NULL COMMENT '折扣价',
  `size`            VARCHAR(50)   DEFAULT NULL COMMENT '尺寸/规格',
  `condition_level` VARCHAR(20)   DEFAULT '九成新' COMMENT '新旧程度',
  `negotiable`      TINYINT       DEFAULT 0 COMMENT '是否允许议价',
  `stock`           INT           NOT NULL DEFAULT 1 COMMENT '库存',
  `sales`           INT           DEFAULT 0 COMMENT '历史销量',
  `good_rate`       DECIMAL(5,2)  DEFAULT 100.00 COMMENT '商品好评率',
  `status`          TINYINT       NOT NULL DEFAULT 0 COMMENT '0待审核 1在售 2交易中 3已售 4已下架 5驳回',
  `reject_reason`   VARCHAR(255)  DEFAULT NULL,
  `cover_image`     VARCHAR(255)  DEFAULT NULL,
  `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted`         TINYINT       DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_merchant` (`merchant_id`),
  KEY `idx_category_status` (`category_id`,`status`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ------------------------------------------------------------
-- 5. 商品图片表（多图）
-- ------------------------------------------------------------
CREATE TABLE `product_image` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT,
  `product_id` BIGINT       NOT NULL,
  `url`        VARCHAR(255) NOT NULL,
  `sort`       INT          DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片';

-- ------------------------------------------------------------
-- 6. 购物车
-- ------------------------------------------------------------
CREATE TABLE `cart_item` (
  `id`          BIGINT   NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT   NOT NULL,
  `product_id`  BIGINT   NOT NULL,
  `quantity`    INT      NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车';

-- ------------------------------------------------------------
-- 7. 订单主表
-- ------------------------------------------------------------
CREATE TABLE `orders` (
  `id`                  BIGINT        NOT NULL AUTO_INCREMENT,
  `order_no`            VARCHAR(32)   NOT NULL COMMENT '订单号',
  `buyer_id`            BIGINT        NOT NULL,
  `merchant_id`         BIGINT        NOT NULL,
  `total_amount`        DECIMAL(12,2) NOT NULL COMMENT '商品总额',
  `points_deduct`       DECIMAL(10,2) DEFAULT 0.00 COMMENT '积分抵扣金额',
  `pay_amount`          DECIMAL(12,2) NOT NULL COMMENT '实付金额',
  `fee_rate`            DECIMAL(5,4)  DEFAULT 0.0000 COMMENT '平台费率',
  `fee_amount`          DECIMAL(12,2) DEFAULT 0.00 COMMENT '平台手续费',
  `settle_amount`       DECIMAL(12,2) DEFAULT 0.00 COMMENT '结算给商家金额',
  `status`              TINYINT       NOT NULL DEFAULT 10 COMMENT '10待收货(托管) 20已确认(结算) 30退货中 40已退货 50已取消',
  `trade_time`          DATETIME      DEFAULT NULL COMMENT '约定线下交易时间',
  `trade_place`         VARCHAR(255)  DEFAULT NULL COMMENT '约定线下交易地点',
  `pay_time`            DATETIME      DEFAULT NULL,
  `confirm_time`        DATETIME      DEFAULT NULL COMMENT '买家确认收货时间',
  `settle_time`         DATETIME      DEFAULT NULL COMMENT '货款结算时间',
  `auto_confirm_time`   DATETIME      DEFAULT NULL COMMENT '7天自动确认时间',
  `return_deadline`     DATETIME      DEFAULT NULL COMMENT '24小时退货截止',
  `return_reason`       VARCHAR(255)  DEFAULT NULL,
  `return_audit_remark` VARCHAR(255)  DEFAULT NULL,
  `create_time`         DATETIME      DEFAULT CURRENT_TIMESTAMP,
  `update_time`         DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_buyer` (`buyer_id`),
  KEY `idx_merchant` (`merchant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单';

-- ------------------------------------------------------------
-- 8. 订单明细
-- ------------------------------------------------------------
CREATE TABLE `order_item` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT,
  `order_id`      BIGINT        NOT NULL,
  `product_id`    BIGINT        NOT NULL,
  `product_name`  VARCHAR(120)  NOT NULL,
  `product_cover` VARCHAR(255)  DEFAULT NULL,
  `price`         DECIMAL(10,2) NOT NULL,
  `quantity`      INT           NOT NULL,
  `subtotal`      DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细';

-- ------------------------------------------------------------
-- 9. 钱包
-- ------------------------------------------------------------
CREATE TABLE `wallet` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT        NOT NULL,
  `balance`     DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包';

-- ------------------------------------------------------------
-- 10. 钱包流水
-- ------------------------------------------------------------
CREATE TABLE `wallet_log` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT        NOT NULL,
  `type`          VARCHAR(20)   NOT NULL COMMENT 'RECHARGE/PAY/REFUND/SETTLE/FEE',
  `amount`        DECIMAL(12,2) NOT NULL COMMENT '正数收入 负数支出',
  `balance_after` DECIMAL(12,2) NOT NULL,
  `order_id`      BIGINT        DEFAULT NULL,
  `remark`        VARCHAR(255)  DEFAULT NULL,
  `create_time`   DATETIME      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包流水';

-- ------------------------------------------------------------
-- 11. 积分流水
-- ------------------------------------------------------------
CREATE TABLE `points_log` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT,
  `user_id`       BIGINT      NOT NULL,
  `type`          VARCHAR(20) NOT NULL COMMENT 'EARN/DEDUCT/REFUND',
  `points`        INT         NOT NULL COMMENT '正数获得 负数扣减',
  `balance_after` INT         NOT NULL,
  `order_id`      BIGINT      DEFAULT NULL,
  `remark`        VARCHAR(255) DEFAULT NULL,
  `create_time`   DATETIME    DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_time` (`user_id`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水';

-- ------------------------------------------------------------
-- 12. 评价表
-- ------------------------------------------------------------
CREATE TABLE `review` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT,
  `order_id`     BIGINT       NOT NULL,
  `product_id`   BIGINT       DEFAULT NULL,
  `from_user_id` BIGINT       NOT NULL,
  `to_user_id`   BIGINT       NOT NULL,
  `type`         VARCHAR(20)  NOT NULL COMMENT 'PRODUCT商品评价 MERCHANT商家服务 BUYER买家评价',
  `rating`       TINYINT      NOT NULL COMMENT '1-5星',
  `content`      VARCHAR(500) DEFAULT NULL,
  `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_type` (`order_id`,`type`),
  KEY `idx_product` (`product_id`),
  KEY `idx_to_user` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价';

-- ------------------------------------------------------------
-- 13. 商家等级与费率
-- ------------------------------------------------------------
CREATE TABLE `merchant_level` (
  `id`               INT          NOT NULL AUTO_INCREMENT,
  `level`            INT          NOT NULL,
  `name`             VARCHAR(50)  NOT NULL,
  `fee_rate`         DECIMAL(5,4) NOT NULL COMMENT '平台费率',
  `min_sales`        DECIMAL(12,2) DEFAULT 0,
  `min_satisfaction` DECIMAL(5,2) DEFAULT 0,
  `description`      VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家等级';

-- ------------------------------------------------------------
-- 14. 操作日志（AOP 自动记录）
-- ------------------------------------------------------------
CREATE TABLE `operation_log` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `user_id`     BIGINT       DEFAULT NULL,
  `username`    VARCHAR(50)  DEFAULT NULL,
  `module`      VARCHAR(50)  DEFAULT NULL,
  `operation`   VARCHAR(100) DEFAULT NULL,
  `method`      VARCHAR(200) DEFAULT NULL,
  `params`      TEXT,
  `ip`          VARCHAR(50)  DEFAULT NULL,
  `cost_time`   BIGINT       DEFAULT NULL COMMENT '耗时毫秒',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- ------------------------------------------------------------
-- 15. 首页轮播图（加分功能）
-- ------------------------------------------------------------
CREATE TABLE `banner` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `title`       VARCHAR(100) NOT NULL,
  `image_url`   VARCHAR(255) NOT NULL,
  `link_url`    VARCHAR(255) DEFAULT NULL,
  `sort`        INT          DEFAULT 0,
  `status`      TINYINT      DEFAULT 1 COMMENT '1启用 0停用',
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图';

-- ------------------------------------------------------------
-- 16. 黑名单（加分功能：商家/平台拉黑恶意买家）
-- ------------------------------------------------------------
CREATE TABLE `blacklist` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT,
  `merchant_id` BIGINT       NOT NULL DEFAULT 0 COMMENT '0表示平台级拉黑',
  `user_id`     BIGINT       NOT NULL COMMENT '被拉黑买家',
  `reason`      VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_user` (`merchant_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='黑名单';

-- ============================================================
-- 初始化数据
-- 所有演示账号密码均为 123456
-- ============================================================
SET @pwd = '$2a$10$.H7wSBYqILed1/JsZ527wubdLM18B0tG.x7HLd4TS1ewcEIwV3lzS';

INSERT INTO `user` (username,password,real_name,phone,email,city,gender,bank_account,role,status,shop_name,merchant_level,satisfaction,total_sales,points) VALUES
('admin',   @pwd,'系统管理员','13800000000','admin@campus.com','杭州',1,'6222020200000001','ADMIN',   1,NULL,1,100.00,0.00,0),
('buyer1',  @pwd,'李同学',   '13800000001','buyer1@campus.com','杭州',2,'6222020200000002','USER',    1,NULL,1,100.00,0.00,520),
('buyer2',  @pwd,'王同学',   '13800000002','buyer2@campus.com','杭州',1,'6222020200000003','USER',    1,NULL,1,100.00,0.00,80),
('merchant1',@pwd,'陈老板',  '13800000003','m1@campus.com','杭州',1,'6222020200000004','MERCHANT',1,'数码小铺',2,96.00,5860.00,0),
('merchant2',@pwd,'旧书斋主','13800000004','m2@campus.com','杭州',2,'6222020200000005','MERCHANT',1,'旧书斋',  1,98.00,1280.00,0),
('merchant3',@pwd,'运动达人','13800000005','m3@campus.com','杭州',1,'6222020200000006','MERCHANT',1,'活力运动仓',3,94.00,12300.00,0),
('newuser', @pwd,'赵新生',   '13800000006','new@campus.com','杭州',1,'6222020200000007','USER',    0,NULL,1,100.00,0.00,0),
('newshop', @pwd,'钱老板',   '13800000007','ns@campus.com','杭州',1,'6222020200000008','MERCHANT',0,'新生小店',1,100.00,0.00,0);

INSERT INTO `merchant_apply` (user_id,shop_name,business_license,id_card,status,audit_remark,audit_time) VALUES
(4,'数码小铺','/api/uploads/demo/license.svg','/api/uploads/demo/idcard.svg',1,'资质齐全',NOW()),
(5,'旧书斋','/api/uploads/demo/license.svg','/api/uploads/demo/idcard.svg',1,'资质齐全',NOW()),
(6,'活力运动仓','/api/uploads/demo/license.svg','/api/uploads/demo/idcard.svg',1,'资质齐全',NOW()),
(8,'新生小店','/api/uploads/demo/license.svg','/api/uploads/demo/idcard.svg',0,NULL,NULL);

INSERT INTO `category` (id,name,sort,status) VALUES
(1,'数码电子',1,1),(2,'图书教材',2,1),(3,'服饰鞋包',3,1),
(4,'运动户外',4,1),(5,'生活百货',5,1),(6,'其他',6,1);

INSERT INTO `merchant_level` (level,name,fee_rate,min_sales,min_satisfaction,description) VALUES
(1,'新入驻商家',0.0010,0,0,'平台收取 0.1% 交易服务费'),
(2,'普通商家',  0.0020,1000,90,'平台收取 0.2% 交易服务费'),
(3,'优质商家',  0.0050,5000,92,'平台收取 0.5% 交易服务费'),
(4,'金牌商家',  0.0075,20000,95,'平台收取 0.75% 交易服务费'),
(5,'旗舰商家',  0.0100,50000,97,'平台收取 1% 交易服务费');

INSERT INTO `product` (id,merchant_id,category_id,name,description,original_price,price,size,condition_level,negotiable,stock,sales,good_rate,status,cover_image) VALUES
(1,4,1,'iPad Air 4 64G 天空蓝','2021年购入，平时贴膜带壳使用，无磕碰，电池健康度 91%，配原装充电器。','4399.00','2100.00','10.9英寸 64G','九成新',1,1,12,98.00,1,'/api/uploads/demo/p1.svg'),
(2,4,1,'索尼 WH-1000XM4 头戴式降噪耳机','降噪效果很好，耳罩无脱皮，附收纳包。','2299.00','899.00','黑色','八成新',1,2,8,96.00,1,'/api/uploads/demo/p2.svg'),
(3,4,1,'87键机械键盘 红轴 RGB','自用一年，手感正常，键帽无打油。','399.00','199.00','87键 红轴','九成新',0,3,25,99.00,1,'/api/uploads/demo/p3.svg'),
(4,5,2,'高等数学 第七版 上下册','有少量笔记，不影响阅读，考研复习神器。','89.00','25.00','上下册','八成新',0,5,40,97.00,1,'/api/uploads/demo/p4.svg'),
(5,5,2,'考研英语真题 2024 黄皮书','只做了前两套，其余全新。','59.00','15.00','2024版','九成新',0,4,18,95.00,1,'/api/uploads/demo/p5.svg'),
(6,5,5,'宜家 LED 护眼台灯','三档调光，宿舍自用，功能完好。','99.00','35.00','白色','八成新',1,2,6,100.00,1,'/api/uploads/demo/p6.svg'),
(7,6,4,'阿迪达斯 Ultraboost 42码','跑步约 50 公里，鞋底磨损轻微。','1299.00','260.00','42码','八成新',1,1,9,93.00,1,'/api/uploads/demo/p7.svg'),
(8,6,4,'小米充电宝 20000mAh','支持 22.5W 快充，容量健康。','149.00','79.00','20000mAh','九成新',0,6,33,98.00,1,'/api/uploads/demo/p8.svg'),
(9,4,1,'罗技 G502 游戏鼠标','待管理员审核的示例商品。','299.00','120.00','有线','八成新',0,1,0,100.00,0,'/api/uploads/demo/p9.svg'),
(10,5,2,'大学英语四级词汇书','已下架示例商品。','45.00','10.00','2023版','七成新',0,1,3,90.00,4,'/api/uploads/demo/p10.svg');

INSERT INTO `product_image` (product_id,url,sort) VALUES
(1,'/api/uploads/demo/p1.svg',0),(1,'/api/uploads/demo/p1b.svg',1),
(2,'/api/uploads/demo/p2.svg',0),(3,'/api/uploads/demo/p3.svg',0),
(4,'/api/uploads/demo/p4.svg',0),(5,'/api/uploads/demo/p5.svg',0),
(6,'/api/uploads/demo/p6.svg',0),(7,'/api/uploads/demo/p7.svg',0),
(8,'/api/uploads/demo/p8.svg',0),(9,'/api/uploads/demo/p9.svg',0),
(10,'/api/uploads/demo/p10.svg',0);

INSERT INTO `wallet` (user_id,balance) VALUES
(1,0.00),(2,986.00),(3,500.00),(4,3240.00),(5,1200.00),(6,8000.00),(7,0.00),(8,0.00);

INSERT INTO `banner` (title,image_url,link_url,sort,status) VALUES
('开学季 · 数码好物专场','/api/uploads/demo/b1.svg','/products?categoryId=1',1,1),
('旧书新知 · 教材五折起','/api/uploads/demo/b2.svg','/products?categoryId=2',2,1),
('运动装备 · 活力开跑','/api/uploads/demo/b3.svg','/products?categoryId=4',3,1);

-- 示例订单1：已完成（买家确认收货，货款已结算）
INSERT INTO `orders` (id,order_no,buyer_id,merchant_id,total_amount,points_deduct,pay_amount,fee_rate,fee_amount,settle_amount,status,trade_time,trade_place,pay_time,confirm_time,settle_time,auto_confirm_time,return_deadline,create_time) VALUES
(1,'202611200001',2,4,199.00,0.00,199.00,0.0020,0.40,198.60,20,'2026-11-20 15:00:00','图书馆一楼大厅','2026-11-20 10:00:00','2026-11-20 16:00:00','2026-11-20 16:00:00','2026-11-27 10:00:00','2026-11-21 16:00:00','2026-11-20 10:00:00');

INSERT INTO `order_item` (order_id,product_id,product_name,product_cover,price,quantity,subtotal) VALUES
(1,3,'87键机械键盘 红轴 RGB','/api/uploads/demo/p3.svg',199.00,1,199.00);

-- 示例订单2：已付款、资金托管中（用于演示确认收货 / 自动确认）
INSERT INTO `orders` (id,order_no,buyer_id,merchant_id,total_amount,points_deduct,pay_amount,fee_rate,fee_amount,settle_amount,status,trade_time,trade_place,pay_time,auto_confirm_time,create_time) VALUES
(2,'202611240002',2,5,25.00,0.00,25.00,0.0010,0.03,24.97,10,'2026-11-24 18:00:00','三号教学楼门口','2026-11-24 09:30:00','2026-12-01 09:30:00','2026-11-24 09:30:00');

INSERT INTO `order_item` (order_id,product_id,product_name,product_cover,price,quantity,subtotal) VALUES
(2,4,'高等数学 第七版 上下册','/api/uploads/demo/p4.svg',25.00,1,25.00);

INSERT INTO `wallet_log` (user_id,type,amount,balance_after,order_id,remark,create_time) VALUES
(2,'PAY',-199.00,986.00,1,'购买商品支出','2026-11-20 10:00:00'),
(4,'SETTLE',198.60,3240.00,1,'订单结算(已扣平台服务费0.40元)','2026-11-20 16:00:00'),
(2,'PAY',-25.00,961.00,2,'购买商品支出','2026-11-24 09:30:00');

INSERT INTO `points_log` (user_id,type,points,balance_after,order_id,remark,create_time) VALUES
(2,'EARN',199,520,1,'消费获得积分','2026-11-20 16:00:00');

INSERT INTO `review` (order_id,product_id,from_user_id,to_user_id,type,rating,content,create_time) VALUES
(1,3,2,4,'PRODUCT',5,'键盘手感很好，和描述一致，卖家也很爽快。','2026-11-20 16:10:00'),
(1,NULL,2,4,'MERCHANT',5,'服务态度很好，约在图书馆交易很方便。','2026-11-20 16:11:00');

INSERT INTO `blacklist` (merchant_id,user_id,reason,create_time) VALUES
(0,3,'多次恶意下单后不履约（平台示例数据）','2026-11-01 10:00:00');
