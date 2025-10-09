-- 1. 检查数据库字符集配置
SELECT default_character_set_name, default_collation_name 
FROM information_schema.SCHEMATA 
WHERE schema_name = '360';

-- 2. 检查表字符集
SELECT table_name, table_collation 
FROM information_schema.TABLES 
WHERE table_schema = '360';

-- 3. 检查MySQL系统字符集设置
SHOW VARIABLES LIKE 'character_set%';
SHOW VARIABLES LIKE 'collation%';

-- 4. 如果需要修改数据库字符集（请在确认后取消注释执行）
-- ALTER DATABASE 360 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- 5. 生成修改所有表字符集的SQL语句（复制结果后单独执行）
SELECT CONCAT("ALTER TABLE `", TABLE_NAME, "` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;") 
AS target_tables 
FROM INFORMATION_SCHEMA.TABLES 
WHERE TABLE_SCHEMA = "360" 
AND TABLE_TYPE = "BASE TABLE";