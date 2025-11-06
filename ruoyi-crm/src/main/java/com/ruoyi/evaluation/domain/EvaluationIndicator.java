package com.ruoyi.evaluation.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 考核指标实体类
 * 
 * @author ruoyi
 */
@TableName("evaluation_indicator")
public class EvaluationIndicator extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 指标ID */
    private Long id;

    /** 指标名称 */
    @TableField("indicator_name")
    private String indicatorName;

    /** 指标类型 */
    @TableField("indicator_type")
    private String indicatorType;

    /** 权重 */
    @TableField("weight")
    private Double weight;

    /** 所属模板ID */
    @TableField("template_id")
    private Long templateId;

    /** 状态 */
    @TableField("status")
    private String status;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 获取指标ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置指标ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取指标名称
     */
    public String getIndicatorName() {
        return indicatorName;
    }

    /**
     * 设置指标名称
     */
    public void setIndicatorName(String indicatorName) {
        this.indicatorName = indicatorName;
    }

    /**
     * 获取指标类型
     */
    public String getIndicatorType() {
        return indicatorType;
    }

    /**
     * 设置指标类型
     */
    public void setIndicatorType(String indicatorType) {
        this.indicatorType = indicatorType;
    }

    /**
     * 获取权重
     */
    public Double getWeight() {
        return weight;
    }

    /**
     * 设置权重
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }

    /**
     * 获取所属模板ID
     */
    public Long getTemplateId() {
        return templateId;
    }

    /**
     * 设置所属模板ID
     */
    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 获取状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态
     */
    public void setStatus(String status) {
        this.status = status;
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