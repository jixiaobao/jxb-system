-- 检查360数据库字符集
SELECT default_character_set_name, default_collation_name FROM information_schema.SCHEMATA WHERE schema_name = '360';

-- 检查360数据库中的表
SELECT table_name FROM information_schema.TABLES WHERE table_schema = '360';

-- 检查MySQL系统字符集设置
SHOW VARIABLES LIKE 'character_set%';