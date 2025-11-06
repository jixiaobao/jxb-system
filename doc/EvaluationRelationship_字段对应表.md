# 评价关系实体类与数据库字段对应表

## 对应关系

| 实体类字段名 | 实体类类型 | 数据库字段名 | 数据库类型 | 备注 |
|------------|-----------|------------|-----------|------|
| relationshipId | Integer | relationship_id | int | 主键ID |
| templateId | Integer | template_id | int | 模板ID |
| evaluatorId | Integer | evaluator_id | int | 评价人ID |
| evaluatorName | String | evaluator_name | varchar(50) | 评价人名称 |
| evaluateeId | Integer | evaluatee_id | int | 被评价人ID |
| evaluateeName | String | evaluatee_name | varchar(50) | 被评价人名称 |
| evaluationType | String | evaluation_type | varchar(50) | 评价类型 |
| status | String | status | varchar(20) | 状态 |
| score | Double | score | double | 得分 |
| tenantId | Integer | tenant_id | int | 租户ID |
| createTime | Date | create_time | varchar(50) | 创建时间（继承自BaseEntity，实体类中未显式定义） |

## 说明

1. 所有字段均通过@TableField注解正确映射到数据库列名
2. 实体类继承自BaseEntity，继承了createTime等通用字段
3. 数据类型完全匹配：Integer对应int，String对应varchar，Double对应double
4. 主键字段relationshipId对应主键约束