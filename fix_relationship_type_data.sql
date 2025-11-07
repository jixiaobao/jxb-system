-- 修复评价关系表中关系类型字段的数据
-- 将中文文本改为对应的数字代码

-- 查看当前数据
SELECT relationship_id, relationship_type FROM evaluation_relationship;

-- 修复关系类型数据：将中文改为对应的数字代码
UPDATE evaluation_relationship 
SET relationship_type = '1' 
WHERE relationship_type = '上级' OR relationship_type = 'ä¸çº§';

UPDATE evaluation_relationship 
SET relationship_type = '2' 
WHERE relationship_type = '同级' OR relationship_type = 'åçº§';

UPDATE evaluation_relationship 
SET relationship_type = '3' 
WHERE relationship_type = '下级';

-- 验证修复结果
SELECT relationship_id, relationship_type FROM evaluation_relationship;