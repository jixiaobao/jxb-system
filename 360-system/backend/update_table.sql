ALTER TABLE evaluation_template CHANGE template_name templateName varchar(100) NOT NULL COMMENT '模板名称';
ALTER TABLE evaluation_template CHANGE tenant_id tenantId bigint DEFAULT '1' COMMENT '租户ID';
ALTER TABLE evaluation_template CHANGE create_time createTime datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';