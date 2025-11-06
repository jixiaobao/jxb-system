package com.ruoyi.evaluation.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 考核记录实体类
 * 
 * @author ruoyi
 */
@TableName("evaluation_record")
public class EvaluationRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long id;

    /** 考核模板ID */
    @TableField("template_id")
    private Long templateId;

    /** 被考核人ID */
    @TableField("evaluatee_id")
    private Long evaluateeId;

    /** 被考核人姓名 */
    @TableField("evaluatee_name")
    private String evaluateeName;

    /** 考核人ID */
    @TableField("evaluator_id")
    private Long evaluatorId;

    /** 考核人姓名 */
    @TableField("evaluator_name")
    private String evaluatorName;

    /** 考核周期 */
    @TableField("evaluation_period")
    private String evaluationPeriod;

    /** 考核状态 */
    @TableField("status")
    private String status;

    /** 评分 */
    @TableField("score")
    private Double score;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 获取记录ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置记录ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取考核模板ID
     */
    public Long getTemplateId() {
        return templateId;
    }

    /**
     * 设置考核模板ID
     */
    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 获取被考核人ID
     */
    public Long getEvaluateeId() {
        return evaluateeId;
    }

    /**
     * 设置被考核人ID
     */
    public void setEvaluateeId(Long evaluateeId) {
        this.evaluateeId = evaluateeId;
    }

    /**
     * 获取被考核人姓名
     */
    public String getEvaluateeName() {
        return evaluateeName;
    }

    /**
     * 设置被考核人姓名
     */
    public void setEvaluateeName(String evaluateeName) {
        this.evaluateeName = evaluateeName;
    }

    /**
     * 获取考核人ID
     */
    public Long getEvaluatorId() {
        return evaluatorId;
    }

    /**
     * 设置考核人ID
     */
    public void setEvaluatorId(Long evaluatorId) {
        this.evaluatorId = evaluatorId;
    }

    /**
     * 获取考核人姓名
     */
    public String getEvaluatorName() {
        return evaluatorName;
    }

    /**
     * 设置考核人姓名
     */
    public void setEvaluatorName(String evaluatorName) {
        this.evaluatorName = evaluatorName;
    }

    /**
     * 获取考核周期
     */
    public String getEvaluationPeriod() {
        return evaluationPeriod;
    }

    /**
     * 设置考核周期
     */
    public void setEvaluationPeriod(String evaluationPeriod) {
        this.evaluationPeriod = evaluationPeriod;
    }

    /**
     * 获取考核状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置考核状态
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取评分
     */
    public Double getScore() {
        return score;
    }

    /**
     * 设置评分
     */
    public void setScore(Double score) {
        this.score = score;
    }

    /**
     * 获取租户ID
     */
    public Long getTenantId() {
        return tenantId;
    }

    /**
     * 设置租户ID
     */
    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }
}