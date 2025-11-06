-- 为evaluation_relationship表添加唯一约束
-- 确保在相同模板下，相同的评价人和被评价人组合只能存在一条记录
ALTER TABLE `evaluation_relationship`
ADD UNIQUE KEY `uk_evaluator_evaluatee_template` (`evaluator_id`, `evaluatee_id`, `template_id`);

-- 验证唯一约束是否已添加
SHOW CREATE TABLE `evaluation_relationship`;

-- 测试唯一约束
-- 尝试插入一条重复的关系记录，应该会报错
-- INSERT INTO `evaluation_relationship` (`relationship_id`, `template_id`, `evaluator_id`, `evaluator_name`, `evaluatee_id`, `evaluatee_name`, `evaluation_type`, `status`, `score`, `tenant_id`, `create_time`) 
-- VALUES (9999, 1, 100, '测试用户1', 200, '测试用户2', '上级', '正常', 0.0, 1, NOW());