package com.ruoyi.evaluation.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 评价关系实体类
 * 
 * @author ruoyi
 */
@TableName("evaluation_relationship")
public class EvaluationRelationship extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId("relationship_id")
    private Long id;

    /** 模板ID */
    @TableField("template_id")
    private Long templateId;

    /** 评价人ID */
    @TableField("evaluator_id")
    private Long evaluatorId;

    /** 被评价人ID */
    @TableField("evaluated_id")
    private Long evaluatedId;

    /** 关系类型 */
    @TableField("relationship_type")
    private String relationshipType;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
    
    /** 评价人姓名 - 非数据库字段 */
    @TableField(exist = false)
    private String evaluatorName;
    
    /** 被评价人姓名 - 非数据库字段 */
    @TableField(exist = false)
    private String evaluatedName;
    
    /** 模板名称 - 非数据库字段 */
    @TableField(exist = false)
    private String templateName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public Long getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(Long evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    public Long getEvaluatedId() {
        return evaluatedId;
    }

    public void setEvaluatedId(Long evaluatedId) {
        this.evaluatedId = evaluatedId;
    }

    public String getRelationshipType() {
        return relationshipType;
    }

    public void setRelationshipType(String relationshipType) {
        this.relationshipType = relationshipType;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }
    
    public String getEvaluatorName() {
        return evaluatorName;
    }
    
    public void setEvaluatorName(String evaluatorName) {
        this.evaluatorName = evaluatorName;
    }
    
    public String getEvaluatedName() {
        return evaluatedName;
    }
    
    public void setEvaluatedName(String evaluatedName) {
        this.evaluatedName = evaluatedName;
    }
    
    public String getTemplateName() {
        return templateName;
    }
    
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
}