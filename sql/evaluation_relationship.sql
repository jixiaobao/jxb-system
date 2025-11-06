-- 在rycrm-tenant-1数据库中创建评价关系表
CREATE TABLE IF NOT EXISTS `evaluation_relationship` (
  `relationship_id` int NOT NULL COMMENT '主键ID',
  `template_id` int DEFAULT NULL COMMENT '模板ID',
  `evaluator_id` int DEFAULT NULL COMMENT '评价人ID',
  `evaluator_name` varchar(50) DEFAULT NULL COMMENT '评价人名称',
  `evaluatee_id` int DEFAULT NULL COMMENT '被评价人ID',
  `evaluatee_name` varchar(50) DEFAULT NULL COMMENT '被评价人名称',
  `evaluation_type` varchar(50) DEFAULT NULL COMMENT '评价类型',
  `status` varchar(20) DEFAULT NULL COMMENT '状态',
  `score` double DEFAULT NULL COMMENT '得分',
  `tenant_id` int DEFAULT NULL COMMENT '租户ID',
  `create_time` varchar(50) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`relationship_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入测试数据
INSERT INTO `evaluation_relationship` (`relationship_id`, `template_id`, `evaluator_id`, `evaluatee_id`, `evaluation_type`, `tenant_id`, `create_time`, `status`) VALUES
(1001, 1, 100, 200, '上级', 1, NOW(), '正常'),
(1002, 1, 200, 300, '同级', 1, NOW(), '正常'),
(1003, 1, 300, 400, '下级', 1, NOW(), '正常'),
(1004, 2, 101, 201, '上级', 1, NOW(), '正常'),
(1005, 2, 201, 301, '同级', 1, NOW(), '正常');

-- 验证数据插入的SQL
SELECT * FROM `evaluation_relationship` LIMIT 10;

-- 验证表结构的SQL
DESC `evaluation_relationship`;

-- 验证唯一约束的SQL
-- 尝试插入重复数据，应该报错
-- INSERT INTO `evaluation_relationship` (`template_id`, `evaluator_id`, `evaluated_id`, `relationship_type`, `tenant_id`) VALUES (1, 100, 200, '1', 1);