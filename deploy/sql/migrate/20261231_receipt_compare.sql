-- =============================================================================
-- 现网增量迁移：小票比价模块（2026-12-31）
-- 用途：现网 MySQL 不会自动执行 deploy/sql/init/*.sql，需在现网手动执行一次
-- 幂等：CREATE TABLE IF NOT EXISTS + INSERT IGNORE，可重复执行
-- =============================================================================
USE alex_finance;

CREATE TABLE IF NOT EXISTS `receipt_market_card_info_t` (
  `id` bigint NOT NULL COMMENT 'id',
  `org_id` bigint NOT NULL COMMENT '机构ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `market_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '超市名',
  `aliases` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '别名，逗号分隔',
  `has_card` tinyint NOT NULL DEFAULT '1' COMMENT '是否有储值卡：1-是，0-现金超市',
  `current_balance` decimal(12,2) DEFAULT NULL COMMENT '当前余额（冗余快照，由流水维护）',
  `status` varchar(1) DEFAULT '1' COMMENT '状态',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `creator` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `operator` bigint DEFAULT NULL COMMENT '操作人',
  `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
  `deleter` bigint DEFAULT NULL COMMENT '删除人',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  `is_delete` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_receipt_market_card_user_name` (`user_id`,`market_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='小票比价-超市购物卡';

CREATE TABLE IF NOT EXISTS `receipt_market_card_txn_info_t` (
  `id` bigint NOT NULL COMMENT 'id',
  `org_id` bigint NOT NULL COMMENT '机构ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `market_card_id` bigint NOT NULL COMMENT '超市购物卡ID',
  `txn_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'INIT/RECHARGE/CONSUME/REVERSE/ADJUST',
  `amount` decimal(12,2) NOT NULL COMMENT '变动金额（正负）',
  `balance_after` decimal(12,2) NOT NULL COMMENT '变动后余额',
  `receipt_id` bigint DEFAULT NULL COMMENT '关联小票ID',
  `txn_time` datetime DEFAULT NULL COMMENT '交易时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `creator` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `operator` bigint DEFAULT NULL COMMENT '操作人',
  `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
  `deleter` bigint DEFAULT NULL COMMENT '删除人',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  `is_delete` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_receipt_card_txn_card_time` (`market_card_id`,`txn_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='小票比价-超市购物卡流水';

CREATE TABLE IF NOT EXISTS `receipt_product_info_t` (
  `id` bigint NOT NULL COMMENT 'id',
  `brand` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '品牌',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '商品名',
  `spec` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '规格',
  `category` varchar(128) DEFAULT NULL COMMENT '分类',
  `unit` varchar(32) DEFAULT NULL COMMENT '单位',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `creator` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `operator` bigint DEFAULT NULL COMMENT '操作人',
  `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
  `deleter` bigint DEFAULT NULL COMMENT '删除人',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  `is_delete` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_receipt_product_brand_name_spec` (`brand`,`name`,`spec`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='小票比价-标准商品（全局共享）';

CREATE TABLE IF NOT EXISTS `receipt_product_alias_info_t` (
  `id` bigint NOT NULL COMMENT 'id',
  `org_id` bigint NOT NULL COMMENT '机构ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `raw_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '小票原文名',
  `product_id` bigint NOT NULL COMMENT '标准商品ID',
  `creator` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `operator` bigint DEFAULT NULL COMMENT '操作人',
  `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
  `deleter` bigint DEFAULT NULL COMMENT '删除人',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  `is_delete` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_receipt_product_alias_user_raw` (`user_id`,`raw_name`) USING BTREE,
  KEY `idx_receipt_product_alias_product` (`product_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='小票比价-商品别名';

CREATE TABLE IF NOT EXISTS `receipt_info_t` (
  `id` bigint NOT NULL COMMENT 'id',
  `org_id` bigint NOT NULL COMMENT '机构ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `market_card_id` bigint DEFAULT NULL COMMENT '超市购物卡ID（价签可空）',
  `receipt_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'PAPER/ELEC/TAKEOUT/PRICE_TAG',
  `purchase_time` datetime DEFAULT NULL COMMENT '购买时间',
  `total_amount` decimal(12,2) DEFAULT NULL COMMENT '折前总额（后端按Σitems.amount计算回填）',
  `order_discount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '整单优惠',
  `pay_amount` decimal(12,2) DEFAULT NULL COMMENT '实付',
  `pay_way` varchar(16) DEFAULT NULL COMMENT 'CARD/CASH/OTHER',
  `pay_way_source` varchar(16) DEFAULT NULL COMMENT 'OCR/DEFAULT/MANUAL',
  `check_status` varchar(16) NOT NULL DEFAULT 'PENDING' COMMENT 'OK/DIFF/PENDING',
  `file_info_id` bigint DEFAULT NULL COMMENT '原图OSS文件ID',
  `image_hash` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '图片SHA-256幂等键',
  `ocr_raw` longtext COMMENT '识别原始JSON',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `creator` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `operator` bigint DEFAULT NULL COMMENT '操作人',
  `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
  `deleter` bigint DEFAULT NULL COMMENT '删除人',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  `is_delete` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_receipt_user_image_hash` (`user_id`,`image_hash`) USING BTREE,
  KEY `idx_receipt_user_time` (`user_id`,`purchase_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='小票比价-小票主表';

CREATE TABLE IF NOT EXISTS `receipt_item_info_t` (
  `id` bigint NOT NULL COMMENT 'id',
  `org_id` bigint NOT NULL COMMENT '机构ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `receipt_id` bigint NOT NULL COMMENT '小票ID',
  `product_id` bigint DEFAULT NULL COMMENT '标准商品ID（未归一为空）',
  `raw_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '小票原文名',
  `unit_price` decimal(12,2) DEFAULT NULL COMMENT '单价',
  `quantity` decimal(10,3) NOT NULL DEFAULT '1.000' COMMENT '数量（支持称重小数）',
  `discount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '逐项折扣金额',
  `amount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '折前小计（unit_price×quantity）',
  `actual_amount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '折后小计（amount-discount，后端回填）',
  `is_purchased` tinyint NOT NULL DEFAULT '1' COMMENT '是否购买：1-是，0-价签',
  `creator` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `updater` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `operator` bigint DEFAULT NULL COMMENT '操作人',
  `operate_time` datetime DEFAULT NULL COMMENT '操作时间',
  `deleter` bigint DEFAULT NULL COMMENT '删除人',
  `delete_time` datetime DEFAULT NULL COMMENT '删除时间',
  `is_delete` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_receipt_item_receipt` (`receipt_id`) USING BTREE,
  KEY `idx_receipt_item_product` (`product_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC COMMENT='小票比价-小票明细';

USE alex_user;

-----
-- 小票比价 RBAC 菜单与权限基础数据
-- -----------------------------------------------------------------------------
INSERT IGNORE INTO `t_menu_info` (`id`, `name`, `path`, `title`, `component`, `redirect`, `icon`, `hide_in_menu`, `parent_id`, `summary`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleter`, `delete_time`, `is_delete`, `operator`, `operate_time`, `order_by`, `show_in_home`, `permission_code`) VALUES
(2026123100000000001,'receiptCompare','/selfFinance/receiptCompare','小票比价','/src/views/selfFinance/receiptCompare/index.vue',NULL,'receipt','0',6789,'小票比价与超市购物卡','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,45,'1','selfFinance:receiptCompare');

INSERT IGNORE INTO `t_permission_info` (`id`, `permission_code`, `permission_name`, `summary`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleter`, `delete_time`, `is_delete`, `operator`, `operate_time`, `options`, `parent_id`) VALUES
(2026123100000000011,'selfFinance:receiptCompare:view','小票比价查看','查看小票列表/详情/比价走势与月度统计','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,'/selfFinance/receiptCompare',8768),
(2026123100000000012,'selfFinance:receiptCompare:upload','小票上传识别','上传小票/价签照片并识别入库','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,'/selfFinance/receiptCompare',8768),
(2026123100000000013,'selfFinance:receiptCompare:edit','小票纠错与归一','纠错小票、绑定超市、确认商品归一','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,'/selfFinance/receiptCompare',8768),
(2026123100000000014,'selfFinance:receiptCompare:delete','小票作废','作废删除小票并自动冲正已扣卡余额','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,'/selfFinance/receiptCompare',8768),
(2026123100000000015,'selfFinance:receiptCompare:card','超市购物卡管理','超市卡初始化、充值与余额校正','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL,'/selfFinance/receiptCompare',8768);

INSERT IGNORE INTO `t_role_permission_info` (`id`, `role_id`, `permission_id`, `summary`, `status`, `creator`, `create_time`, `updater`, `update_time`, `deleter`, `delete_time`, `is_delete`, `operator`, `operate_time`) VALUES
(2026123100000000101,'1746681834919378946','2026123100000000011','init: grant receiptCompare to super_super','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000102,'1746681834919378946','2026123100000000012','init: grant receiptCompare to super_super','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000103,'1746681834919378946','2026123100000000013','init: grant receiptCompare to super_super','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000104,'1746681834919378946','2026123100000000014','init: grant receiptCompare to super_super','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000105,'1746681834919378946','2026123100000000015','init: grant receiptCompare to super_super','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000106,'1746681527472701441','2026123100000000011','init: grant receiptCompare to family_admin','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000107,'1746681527472701441','2026123100000000012','init: grant receiptCompare to family_admin','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000108,'1746681527472701441','2026123100000000013','init: grant receiptCompare to family_admin','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000109,'1746681527472701441','2026123100000000014','init: grant receiptCompare to family_admin','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000110,'1746681527472701441','2026123100000000015','init: grant receiptCompare to family_admin','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000111,'1746681960593309698','2026123100000000011','init: grant receiptCompare to finance_user','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000112,'1746681960593309698','2026123100000000012','init: grant receiptCompare to finance_user','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000113,'1746681960593309698','2026123100000000013','init: grant receiptCompare to finance_user','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000114,'1746681960593309698','2026123100000000014','init: grant receiptCompare to finance_user','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL),
(2026123100000000115,'1746681960593309698','2026123100000000015','init: grant receiptCompare to finance_user','1',NULL,NULL,NULL,NULL,NULL,NULL,0,NULL,NULL);
