-- 创建考核模板表
drop table if exists evaluation_template;
create table evaluation_template (
  id bigint not null auto_increment comment '模板ID',
  template_name varchar(100) not null comment '模板名称',
  status char(1) default '0' comment '状态 0正常 1停用',
  tenant_id bigint not null comment '租户ID',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  remark varchar(500) default null comment '备注',
  primary key (id)
) engine=innodb auto_increment=1 comment='考核模板表';

-- 插入测试数据
insert into evaluation_template (template_name, status, tenant_id, create_by, create_time) values
('部门员工月度考核模板', '1', 0, 'admin', now()),
('销售业绩季度考核模板', '1', 0, 'admin', now()),
('管理层年度考核模板', '1', 0, 'admin', now());