package com.ruoyi.evaluation.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.evaluation.mapper.EvaluationRecordMapper;
import com.ruoyi.evaluation.domain.EvaluationRecord;
import com.ruoyi.evaluation.service.IEvaluationRecordService;

/**
 * 考核记录 服务层实现
 * 
 * @author ruoyi
 */
@Service
public class EvaluationRecordServiceImpl extends ServiceImpl<EvaluationRecordMapper, EvaluationRecord> implements IEvaluationRecordService
{
    /**
     * 查询考核记录列表
     * 
     * @param evaluationRecord 考核记录信息
     * @return 考核记录集合
     */
    @Override
    public List<EvaluationRecord> selectEvaluationRecordList(EvaluationRecord evaluationRecord)
    {
        return baseMapper.selectEvaluationRecordList(evaluationRecord);
    }

    /**
     * 通过ID查询考核记录
     * 
     * @param id 考核记录ID
     * @return 考核记录
     */
    @Override
    public EvaluationRecord selectEvaluationRecordById(Long id)
    {
        return baseMapper.selectEvaluationRecordById(id);
    }

    /**
     * 通过被考核人ID查询考核记录列表
     * 
     * @param evaluateeId 被考核人ID
     * @return 考核记录列表
     */
    @Override
    public List<EvaluationRecord> selectEvaluationRecordByEvaluateeId(Long evaluateeId)
    {
        return baseMapper.selectEvaluationRecordByEvaluateeId(evaluateeId);
    }

    /**
     * 通过考核人ID查询考核记录列表
     * 
     * @param evaluatorId 考核人ID
     * @return 考核记录列表
     */
    @Override
    public List<EvaluationRecord> selectEvaluationRecordByEvaluatorId(Long evaluatorId)
    {
        return baseMapper.selectEvaluationRecordByEvaluatorId(evaluatorId);
    }

    /**
     * 新增考核记录
     * 
     * @param evaluationRecord 考核记录信息
     * @return 结果
     */
    @Override
    public int insertEvaluationRecord(EvaluationRecord evaluationRecord)
    {
        return baseMapper.insertEvaluationRecord(evaluationRecord);
    }

    /**
     * 修改考核记录
     * 
     * @param evaluationRecord 考核记录信息
     * @return 结果
     */
    @Override
    public int updateEvaluationRecord(EvaluationRecord evaluationRecord)
    {
        return baseMapper.updateEvaluationRecord(evaluationRecord);
    }

    /**
     * 删除考核记录
     * 
     * @param id 考核记录ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationRecordById(Long id)
    {
        return baseMapper.deleteEvaluationRecordById(id);
    }

    /**
     * 批量删除考核记录
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationRecordByIds(Long[] ids)
    {
        return baseMapper.deleteEvaluationRecordByIds(ids);
    }

    /**
     * 通过模板ID删除考核记录
     * 
     * @param templateId 模板ID
     * @return 结果
     */
    @Override
    public int deleteEvaluationRecordByTemplateId(Long templateId)
    {
        return baseMapper.deleteEvaluationRecordByTemplateId(templateId);
    }
}