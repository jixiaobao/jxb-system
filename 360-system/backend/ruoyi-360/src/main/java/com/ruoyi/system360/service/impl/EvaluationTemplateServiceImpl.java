package com.ruoyi.system360.service.impl;

import com.ruoyi.system360.domain.EvaluationTemplate;
import com.ruoyi.system360.mapper.EvaluationTemplateMapper;
import com.ruoyi.system360.service.EvaluationTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDateTime;

/**
 * 考核模板Service实现
 */
@Service
public class EvaluationTemplateServiceImpl implements EvaluationTemplateService {
    
    @Autowired
    private EvaluationTemplateMapper evaluationTemplateMapper;
    
    @Override
    public List<EvaluationTemplate> selectEvaluationTemplateList(EvaluationTemplate evaluationTemplate) {
        return evaluationTemplateMapper.selectEvaluationTemplateList(evaluationTemplate);
    }
    
    @Override
    public EvaluationTemplate selectEvaluationTemplateById(Long templateId) {
        return evaluationTemplateMapper.selectEvaluationTemplateById(templateId);
    }
    
    @Override
    public int insertEvaluationTemplate(EvaluationTemplate evaluationTemplate) {
        // 设置默认值
        if (evaluationTemplate.getTenantId() == null) {
            evaluationTemplate.setTenantId(1L); // 默认租户ID
        }
        if (evaluationTemplate.getStatus() == null || evaluationTemplate.getStatus().isEmpty()) {
            evaluationTemplate.setStatus("0"); // 默认状态为正常
        }
        if (evaluationTemplate.getCreateTime() == null) {
            evaluationTemplate.setCreateTime(LocalDateTime.now());
        }
        return evaluationTemplateMapper.insertEvaluationTemplate(evaluationTemplate);
    }
    
    @Override
    public int updateEvaluationTemplate(EvaluationTemplate evaluationTemplate) {
        // 验证必填字段
        if (evaluationTemplate.getTemplateId() == null) {
            throw new IllegalArgumentException("模板ID不能为空");
        }
        if (evaluationTemplate.getTemplateName() == null || evaluationTemplate.getTemplateName().trim().isEmpty()) {
            throw new IllegalArgumentException("模板名称不能为空");
        }
        
        return evaluationTemplateMapper.updateEvaluationTemplate(evaluationTemplate);
    }
}