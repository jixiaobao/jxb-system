SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS evaluation_template;
CREATE TABLE evaluation_template (
  template_id bigint NOT NULL AUTO_INCREMENT,
  template_name varchar(100) NOT NULL,
  status char(1) DEFAULT '0',
  tenant_id bigint DEFAULT '1',
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (template_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4;
INSERT INTO evaluation_template (template_name, status, tenant_id) VALUES
('360度考核模板一', '0', 1),
('季度绩效评估模板', '1', 1),
('年度能力评价模板', '0', 1);
SET FOREIGN_KEY_CHECKS = 1;