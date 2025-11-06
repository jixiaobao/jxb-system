package com.ruoyi.evaluation.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.evaluation.mapper.EvaluationTemplateMapper;
import com.ruoyi.evaluation.domain.EvaluationTemplate;
import com.ruoyi.evaluation.service.IEvaluationTemplateService;

/**
 * 考核模板 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class EvaluationTemplateServiceImpl extends ServiceImpl<EvaluationTemplateMapper, EvaluationTemplate> implements IEvaluationTemplateService
{
    /**
     * 查询考核模板列表
     * 
     * @param evaluationTemplate 考核模板信息
     * @return 考核模板集合
     */
    @Override
    public List<EvaluationTemplate> selectEvaluationTemplateList(EvaluationTemplate evaluationTemplate)
    {
        return baseMapper.selectEvaluationTemplateList(evaluationTemplate);
    }

    /**
     * 通过ID查询考核模板
     * 
     * @param id 考核模板ID
     * @return 考核模板
     */
    @Override
    public EvaluationTemplate selectEvaluationTemplateById(Long id)
    {
        return baseMapper.selectEvaluationTemplateById(id);
    }

    /**
     * 新增考核模板
     * 
     * @param evaluationTemplate 考核模板信息
     * @return 结果
     */
    @Override
    public int insertEvaluationTemplate(EvaluationTemplate evaluationTemplate)
    {
        return baseMapper.insertEvaluationTemplate(evaluationTemplate);
    }

    /**
     * 修改考核模板
     * 
     * @param evaluationTemplate 考核模板信息
     * @return 结果
     */
    @Override
    public int updateEvaluationTemplate(EvaluationTemplate evaluationTemplate)
    {
        return baseMapper.updateEvaluationTemplate(evaluationTemplate);
    }

    /**
     * 删除考核模板
     * 
     * @param id 考核模板ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationTemplateById(Long id)
    {
        return baseMapper.deleteEvaluationTemplateById(id);
    }

    /**
     * 批量删除考核模板
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationTemplateByIds(Long[] ids)
    {
        return baseMapper.deleteEvaluationTemplateByIds(ids);
    }

    /**
     * 查询可用的考核模板列表
     * 
     * @return 考核模板集合
     */
    @Override
    public List<EvaluationTemplate> selectActiveEvaluationTemplates()
    {
        EvaluationTemplate template = new EvaluationTemplate();
        template.setStatus("0"); // "0"表示正常状态
        return baseMapper.selectEvaluationTemplateList(template);
    }

    /**
     * 通过模板状态查询考核模板列表
     * 
     * @param status 模板状态
     * @return 考核模板集合
     */
    @Override
    public List<EvaluationTemplate> selectEvaluationTemplateByStatus(String status)
    {
        EvaluationTemplate template = new EvaluationTemplate();
        template.setStatus(status);
        return baseMapper.selectEvaluationTemplateList(template);
    }
}