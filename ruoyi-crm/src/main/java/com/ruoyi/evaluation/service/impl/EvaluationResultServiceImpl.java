package com.ruoyi.evaluation.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.evaluation.mapper.EvaluationResultMapper;
import com.ruoyi.evaluation.domain.EvaluationResult;
import com.ruoyi.evaluation.service.IEvaluationResultService;

/**
 * 考核结果 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class EvaluationResultServiceImpl extends ServiceImpl<EvaluationResultMapper, EvaluationResult> implements IEvaluationResultService
{
    /**
     * 查询考核结果列表
     * 
     * @param evaluationResult 考核结果信息
     * @return 考核结果集合
     */
    @Override
    public List<EvaluationResult> selectEvaluationResultList(EvaluationResult evaluationResult)
    {
        return baseMapper.selectEvaluationResultList(evaluationResult);
    }

    /**
     * 通过ID查询考核结果
     * 
     * @param id 考核结果ID
     * @return 考核结果
     */
    @Override
    public EvaluationResult selectEvaluationResultById(Long id)
    {
        return baseMapper.selectEvaluationResultById(id);
    }

    /**
     * 通过考核记录ID查询考核结果列表
     * 
     * @param recordId 考核记录ID
     * @return 考核结果列表
     */
    @Override
    public List<EvaluationResult> selectEvaluationResultByRecordId(Long recordId)
    {
        return baseMapper.selectEvaluationResultByRecordId(recordId);
    }

    /**
     * 通过指标ID查询考核结果列表
     * 
     * @param indicatorId 指标ID
     * @return 考核结果列表
     */
    @Override
    public List<EvaluationResult> selectEvaluationResultByIndicatorId(Long indicatorId)
    {
        return baseMapper.selectEvaluationResultByIndicatorId(indicatorId);
    }

    /**
     * 新增考核结果
     * 
     * @param evaluationResult 考核结果信息
     * @return 结果
     */
    @Override
    public int insertEvaluationResult(EvaluationResult evaluationResult)
    {
        return baseMapper.insertEvaluationResult(evaluationResult);
    }

    /**
     * 修改考核结果
     * 
     * @param evaluationResult 考核结果信息
     * @return 结果
     */
    @Override
    public int updateEvaluationResult(EvaluationResult evaluationResult)
    {
        return baseMapper.updateEvaluationResult(evaluationResult);
    }

    /**
     * 删除考核结果
     * 
     * @param id 考核结果ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationResultById(Long id)
    {
        return baseMapper.deleteEvaluationResultById(id);
    }

    /**
     * 批量删除考核结果
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationResultByIds(Long[] ids)
    {
        return baseMapper.deleteEvaluationResultByIds(ids);
    }

    /**
     * 通过考核记录ID删除考核结果
     * 
     * @param recordId 考核记录ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationResultByRecordId(Long recordId)
    {
        return baseMapper.deleteEvaluationResultByRecordId(recordId);
    }
}