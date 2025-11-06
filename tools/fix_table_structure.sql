-- 重新创建evaluation_template表修复乱码问题

-- 1. 备份当前表数据
DROP TABLE IF EXISTS evaluation_template_backup;
CREATE TABLE evaluation_template_backup LIKE evaluation_template;
INSERT INTO evaluation_template_backup SELECT * FROM evaluation_template;

-- 2. 删除原表
DROP TABLE IF EXISTS evaluation_template;

-- 3. 重新创建表，明确指定字符集为utf8mb4
CREATE TABLE evaluation_template (
  id bigint(19) NOT NULL AUTO_INCREMENT COMMENT '主键',
  template_name varchar(100) NOT NULL COMMENT '模板名称',
  status char(1) DEFAULT '0' COMMENT '状态 0正常 1停用',
  tenant_id bigint(19) NOT NULL COMMENT '租户ID',
  create_by varchar(64) DEFAULT '' COMMENT '创建者',
  create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_by varchar(64) DEFAULT '' COMMENT '更新者',
  update_time datetime DEFAULT NULL COMMENT '更新时间',
  remark varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考核模板表';

-- 4. 插入正确的中文测试数据
INSERT INTO evaluation_template (template_name, status, tenant_id, remark) VALUES 
('季度绩效评估模板', '0', 1, '适用于季度绩效考核的标准模板'),
('年度绩效评估模板', '0', 1, '适用于年度综合绩效评估');