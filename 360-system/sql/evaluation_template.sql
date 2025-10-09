-- 先删除引用该表的外键约束（如果存在）
SET FOREIGN_KEY_CHECKS = 0;

-- 删除旧表（如果存在）
DROP TABLE IF EXISTS evaluation_template;

-- 创建符合中央字段映射字典的考核模板表
CREATE TABLE evaluation_template (
  templateId bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  template_name varchar(100) NOT NULL COMMENT '模板名称',
  status char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  tenant_id bigint DEFAULT '1' COMMENT '租户ID',
  create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (templateId),
  KEY idx_template_name (template_name),
  KEY idx_tenant_id (tenant_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 验证表结构
DESCRIBE evaluation_template;

-- 插入测试数据
INSERT INTO evaluation_template (template_name, status, tenant_id) VALUES
('360度考核模板一', '0', 1),
('季度绩效评估模板', '1', 1),
('年度能力评价模板', '0', 1);

-- 查询测试数据
SELECT * FROM evaluation_template;