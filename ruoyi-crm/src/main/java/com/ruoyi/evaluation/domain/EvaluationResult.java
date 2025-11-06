package com.ruoyi.evaluation.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 考核结果实体类
 * 
 * @author ruoyi
 */
@TableName("evaluation_result")
public class EvaluationResult extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 结果ID */
    private Long id;

    /** 考核记录ID */
    @TableField("record_id")
    private Long recordId;

    /** 指标ID */
    @TableField("indicator_id")
    private Long indicatorId;

    /** 得分 */
    @TableField("score")
    private Double score;

    /** 评价 */
    @TableField("comment")
    private String comment;

    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 获取结果ID
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置结果ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取考核记录ID
     */
    public Long getRecordId() {
        return recordId;
    }

    /**
     * 设置考核记录ID
     */
    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 获取指标ID
     */
    public Long getIndicatorId() {
        return indicatorId;
    }

    /**
     * 设置指标ID
     */
    public void setIndicatorId(Long indicatorId) {
        this.indicatorId = indicatorId;
    }

    /**
     * 获取得分
     */
    public Double getScore() {
        return score;
    }

    /**
     * 设置得分
     */
    public void setScore(Double score) {
        this.score = score;
    }

    /**
     * 获取评价
     */
    public String getComment() {
        return comment;
    }

    /**
     * 设置评价
     */
    public void setComment(String comment) {
        this.comment = comment;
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