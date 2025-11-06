package com.ruoyi.evaluation.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.evaluation.mapper.EvaluationIndicatorMapper;
import com.ruoyi.evaluation.domain.EvaluationIndicator;
import com.ruoyi.evaluation.service.IEvaluationIndicatorService;

/**
 * 考核指标 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class EvaluationIndicatorServiceImpl extends ServiceImpl<EvaluationIndicatorMapper, EvaluationIndicator> implements IEvaluationIndicatorService
{
    /**
     * 查询考核指标列表
     * 
     * @param evaluationIndicator 考核指标信息
     * @return 考核指标集合
     */
    @Override
    public List<EvaluationIndicator> selectEvaluationIndicatorList(EvaluationIndicator evaluationIndicator)
    {
        return baseMapper.selectEvaluationIndicatorList(evaluationIndicator);
    }

    /**
     * 通过ID查询考核指标
     * 
     * @param id 考核指标ID
     * @return 考核指标
     */
    @Override
    public EvaluationIndicator selectEvaluationIndicatorById(Long id)
    {
        return baseMapper.selectEvaluationIndicatorById(id);
    }

    /**
     * 通过模板ID查询考核指标列表
     * 
     * @param templateId 模板ID
     * @return 考核指标列表
     */
    @Override
    public List<EvaluationIndicator> selectEvaluationIndicatorByTemplateId(Long templateId)
    {
        return baseMapper.selectEvaluationIndicatorByTemplateId(templateId);
    }

    /**
     * 通过指标类型查询考核指标列表
     * 
     * @param indicatorType 指标类型
     * @return 考核指标集合
     */
    @Override
    public List<EvaluationIndicator> selectEvaluationIndicatorByType(String indicatorType)
    {
        EvaluationIndicator indicator = new EvaluationIndicator();
        indicator.setIndicatorType(indicatorType);
        return baseMapper.selectEvaluationIndicatorList(indicator);
    }

    /**
     * 新增考核指标
     * 
     * @param evaluationIndicator 考核指标信息
     * @return 结果
     */
    @Override
    public int insertEvaluationIndicator(EvaluationIndicator evaluationIndicator)
    {
        return baseMapper.insertEvaluationIndicator(evaluationIndicator);
    }

    /**
     * 修改考核指标
     * 
     * @param evaluationIndicator 考核指标信息
     * @return 结果
     */
    @Override
    public int updateEvaluationIndicator(EvaluationIndicator evaluationIndicator)
    {
        return baseMapper.updateEvaluationIndicator(evaluationIndicator);
    }

    /**
     * 删除考核指标
     * 
     * @param id 考核指标ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationIndicatorById(Long id)
    {
        return baseMapper.deleteEvaluationIndicatorById(id);
    }

    /**
     * 批量删除考核指标
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationIndicatorByIds(Long[] ids)
    {
        return baseMapper.deleteEvaluationIndicatorByIds(ids);
    }

    /**
     * 通过模板ID删除考核指标
     * 
     * @param templateId 模板ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationIndicatorByTemplateId(Long templateId)
    {
        return baseMapper.deleteEvaluationIndicatorByTemplateId(templateId);
    }
}