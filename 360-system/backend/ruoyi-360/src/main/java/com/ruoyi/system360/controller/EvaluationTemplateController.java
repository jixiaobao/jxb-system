package com.ruoyi.system360.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.system360.domain.EvaluationTemplate;
import com.ruoyi.system360.service.EvaluationTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 考核模板Controller
 */
@RestController
@RequestMapping("/api/evaluation/template")
public class EvaluationTemplateController {
    
    @Autowired
    private EvaluationTemplateService evaluationTemplateService;
    
    /**
     * 获取考核模板列表
     */
    @GetMapping("/list")
    public AjaxResult list(EvaluationTemplate evaluationTemplate) {
        List<EvaluationTemplate> list = evaluationTemplateService.selectEvaluationTemplateList(evaluationTemplate);
        return AjaxResult.success(list);
    }
    
    /**
     * 获取考核模板列表（用于测试，免认证）
     */
    @GetMapping("/test/list")
    public AjaxResult testList() {
        List<EvaluationTemplate> list = evaluationTemplateService.selectEvaluationTemplateList(new EvaluationTemplate());
        return AjaxResult.success(list);
    }
    
    /**
     * 获取考核模板列表（公开接口，无需认证）
     */
    @Anonymous
    @GetMapping("/public/list")
    public AjaxResult publicList() {
        List<EvaluationTemplate> list = evaluationTemplateService.selectEvaluationTemplateList(new EvaluationTemplate());
        return AjaxResult.success(list);
    }
    
    /**
     * 根据模板ID获取考核模板详情
     */
    @GetMapping("/{templateId}")
    public AjaxResult getInfo(@PathVariable("templateId") Long templateId) {
        try {
            EvaluationTemplate template = evaluationTemplateService.selectEvaluationTemplateById(templateId);
            if (template != null) {
                return AjaxResult.success(template);
            } else {
                return AjaxResult.error("模板不存在");
            }
        } catch (Exception e) {
            return AjaxResult.error("获取模板详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 新增考核模板
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody EvaluationTemplate evaluationTemplate) {
        // 验证模板名称是否必填
        if (evaluationTemplate.getTemplateName() == null || evaluationTemplate.getTemplateName().trim().isEmpty()) {
            return AjaxResult.error("模板名称不能为空");
        }
        
        try {
            int result = evaluationTemplateService.insertEvaluationTemplate(evaluationTemplate);
            if (result > 0) {
                return AjaxResult.success("新增考核模板成功", evaluationTemplate);
            } else {
                return AjaxResult.error("新增考核模板失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("新增考核模板时发生错误: " + e.getMessage());
        }
    }
    
    /**
     * 更新考核模板
     */
    @PutMapping("/update")
    public AjaxResult update(@RequestBody EvaluationTemplate evaluationTemplate) {
        try {
            int result = evaluationTemplateService.updateEvaluationTemplate(evaluationTemplate);
            if (result > 0) {
                return AjaxResult.success("更新考核模板成功");
            } else {
                return AjaxResult.error("更新考核模板失败，模板不存在");
            }
        } catch (IllegalArgumentException e) {
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            return AjaxResult.error("更新考核模板时发生错误: " + e.getMessage());
        }
    }
}