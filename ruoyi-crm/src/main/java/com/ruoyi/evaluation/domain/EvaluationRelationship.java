package com.ruoyi.evaluation.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 评价关系实体类
 * 
 * @author ruoyi
 */
@TableName("evaluation_relationship")
public class EvaluationRelationship extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 关系ID */
    @TableField("relationship_id")
    private Integer relationshipId;

    /** 模板ID */
    @TableField("template_id")
    private Integer templateId;

    /** 评价人ID */
    @TableField("evaluator_id")
    private Integer evaluatorId;

    /** 评价人名称 */
    @TableField("evaluator_name")
    private String evaluatorName;

    /** 被评价人ID */
    @TableField("evaluatee_id")
    private Integer evaluateeId;

    /** 被评价人名称 */
    @TableField("evaluatee_name")
    private String evaluateeName;

    /** 评价类型 */
    @TableField("evaluation_type")
    private String evaluationType;

    /** 状态 */
    @TableField("status")
    private String status;

    /** 得分 */
    @TableField("score")
    private Double score;

    /** 租户ID */
    @TableField("tenant_id")
    private Integer tenantId;

    public Integer getRelationshipId() {
        return relationshipId;
    }

    public void setRelationshipId(Integer relationshipId) {
        this.relationshipId = relationshipId;
    }

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }

    public Integer getEvaluatorId() {
        return evaluatorId;
    }

    public void setEvaluatorId(Integer evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    public String getEvaluatorName() {
        return evaluatorName;
    }

    public void setEvaluatorName(String evaluatorName) {
        this.evaluatorName = evaluatorName;
    }

    public Integer getEvaluateeId() {
        return evaluateeId;
    }

    public void setEvaluateeId(Integer evaluateeId) {
        this.evaluateeId = evaluateeId;
    }

    public String getEvaluateeName() {
        return evaluateeName;
    }

    public void setEvaluateeName(String evaluateeName) {
        this.evaluateeName = evaluateeName;
    }

    public String getEvaluationType() {
        return evaluationType;
    }

    public void setEvaluationType(String evaluationType) {
        this.evaluationType = evaluationType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Integer getTenantId() {
        return tenantId;
    }

    public void setTenantId(Integer tenantId) {
        this.tenantId = tenantId;
    }
}