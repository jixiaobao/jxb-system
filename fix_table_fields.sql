-- 修复evaluation_relationship表字段名不匹配问题
-- 连接到rycrm-tenant-1数据库
USE rycrm-tenant-1;

-- 检查当前表结构
SELECT '当前表结构:' AS '状态';
DESC evaluation_relationship;

-- 修改字段名以匹配实体类
ALTER TABLE evaluation_relationship 
CHANGE COLUMN evaluatee_id evaluated_id INT COMMENT '被评价人ID',
CHANGE COLUMN evaluation_type relationship_type VARCHAR(50) COMMENT '关系类型';

-- 验证修改结果
SELECT '修改后的表结构:' AS '状态';
DESC evaluation_relationship;

-- 检查数据是否仍然存在
SELECT '当前数据:' AS '状态';
SELECT * FROM evaluation_relationship;

-- 如果数据丢失，重新插入测试数据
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
SELECT '最终数据验证:' AS '状态';
SELECT * FROM evaluation_relationship;