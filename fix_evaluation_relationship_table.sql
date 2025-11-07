-- 修改evaluation_relationship表结构以匹配实体类字段
-- 首先检查表是否存在
SELECT '检查表是否存在...' AS '状态';
SHOW TABLES LIKE 'evaluation_relationship';

-- 如果表存在，修改字段名
ALTER TABLE evaluation_relationship 
CHANGE COLUMN evaluatee_id evaluated_id INT COMMENT '被评价人ID',
CHANGE COLUMN evaluation_type relationship_type VARCHAR(50) COMMENT '关系类型';

-- 验证修改结果
SELECT '验证修改结果...' AS '状态';
DESC evaluation_relationship;

-- 检查数据是否仍然存在
SELECT '检查数据...' AS '状态';
SELECT * FROM evaluation_relationship LIMIT 5;

-- 如果需要，重新插入测试数据
SELECT '如果需要，重新插入测试数据...' AS '状态';
INSERT INTO evaluation_relationship (relationship_id, template_id, evaluator_id, evaluated_id, relationship_type, tenant_id, create_time, status) VALUES
(1001, 1, 100, 200, '上级', 1, NOW(), '正常'),
(1002, 1, 200, 300, '同级', 1, NOW(), '正常'),
(1003, 1, 300, 400, '下级', 1, NOW(), '正常'),
(1004, 2, 101, 201, '上级', 1, NOW(), '正常'),
(1005, 2, 201, 301, '同级', 1, NOW(), '正常')
ON DUPLICATE KEY UPDATE 
    template_id = VALUES(template_id),
    evaluator_id = VALUES(evaluator_id),
    evaluated_id = VALUES(evaluated_id),
    relationship_type = VALUES(relationship_type),
    tenant_id = VALUES(tenant_id),
    create_time = VALUES(create_time),
    status = VALUES(status);

-- 最终验证
SELECT '最终验证...' AS '状态';
SELECT * FROM evaluation_relationship;