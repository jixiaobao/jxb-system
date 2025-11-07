-- 添加评价关系类型字典配置
-- 连接到rycrm-tenant-1数据库（使用反引号处理特殊字符）
USE `rycrm-tenant-1`;

-- 检查是否已存在evaluation_relationship_type字典类型
SELECT '检查字典类型是否已存在...' AS '状态';
SELECT * FROM sys_dict_type WHERE dict_type = 'evaluation_relationship_type';

-- 如果不存在，添加字典类型
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark) 
SELECT '评价关系类型', 'evaluation_relationship_type', '0', 'admin', NOW(), '评价关系类型：1-上级，2-同级，3-下级'
FROM dual 
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'evaluation_relationship_type');

-- 检查是否已存在字典数据
SELECT '检查字典数据是否已存在...' AS '状态';
SELECT * FROM sys_dict_data WHERE dict_type = 'evaluation_relationship_type';

-- 如果不存在，添加字典数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
SELECT 1, '上级', '1', 'evaluation_relationship_type', '', 'default', 'N', '0', 'admin', NOW(), '上级评价关系'
FROM dual 
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'evaluation_relationship_type' AND dict_value = '1');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
SELECT 2, '同级', '2', 'evaluation_relationship_type', '', 'default', 'N', '0', 'admin', NOW(), '同级评价关系'
FROM dual 
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'evaluation_relationship_type' AND dict_value = '2');

INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark) 
SELECT 3, '下级', '3', 'evaluation_relationship_type', '', 'default', 'N', '0', 'admin', NOW(), '下级评价关系'
FROM dual 
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_data WHERE dict_type = 'evaluation_relationship_type' AND dict_value = '3');

-- 验证添加结果
SELECT '验证字典类型添加结果...' AS '状态';
SELECT * FROM sys_dict_type WHERE dict_type = 'evaluation_relationship_type';

SELECT '验证字典数据添加结果...' AS '状态';
SELECT dict_code, dict_sort, dict_label, dict_value, dict_type, is_default, status 
FROM sys_dict_data 
WHERE dict_type = 'evaluation_relationship_type' 
ORDER BY dict_sort;

SELECT '字典配置完成！' AS '状态';