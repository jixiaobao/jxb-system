package com.ruoyi.system360.service;

import com.ruoyi.system360.domain.EvaluationTemplate;
import java.util.List;

/**
 * 考核模板Service接口
 */
public interface EvaluationTemplateService {
    
    /**
     * 查询考核模板列表
     * @param evaluationTemplate 查询条件
     * @return 考核模板列表
     */
    List<EvaluationTemplate> selectEvaluationTemplateList(EvaluationTemplate evaluationTemplate);
    
    /**
     * 根据模板ID查询考核模板
     * @param templateId 模板ID
     * @return 考核模板
     */
    EvaluationTemplate selectEvaluationTemplateById(Long templateId);
    
    /**
     * 新增考核模板
     * @param evaluationTemplate 考核模板信息
     * @return 影响行数
     */
    int insertEvaluationTemplate(EvaluationTemplate evaluationTemplate);
    
    /**
     * 更新考核模板
     * @param evaluationTemplate 考核模板信息
     * @return 影响行数
     */
    int updateEvaluationTemplate(EvaluationTemplate evaluationTemplate);
}