package com.ruoyi.system360.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 考核模板实体�?
 * 字段命名符合中央字段映射字典
 */
@Data
@TableName("evaluation_template")
public class EvaluationTemplate {
    
    /** 主键 */
    @TableId(value = "template_id", type = IdType.AUTO)
    private Long templateId;
    
    /** 模板名称 */
    @TableField("template_name")
    private String templateName;
    
    /** 状态（0正常 1停用） */
    @TableField("status")
    private String status;
    
    /** 租户ID */
    @TableField("tenant_id")
    private Long tenantId;
    
    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;
}