package com.ruoyi.evaluation.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.evaluation.domain.EvaluationRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考核记录 数据层
 * 
 * @author ruoyi
 */
@Mapper
public interface EvaluationRecordMapper extends BaseMapper<EvaluationRecord>
{
    /**
     * 查询考核记录列表
     * 
     * @param evaluationRecord 考核记录信息
     * @return 考核记录集合
     */
    public List<EvaluationRecord> selectEvaluationRecordList(EvaluationRecord evaluationRecord);

    /**
     * 通过ID查询考核记录
     * 
     * @param id 考核记录ID
     * @return 考核记录
     */
    public EvaluationRecord selectEvaluationRecordById(Long id);

    /**
     * 通过被考核人ID查询考核记录列表
     * 
     * @param evaluateeId 被考核人ID
     * @return 考核记录列表
     */
    public List<EvaluationRecord> selectEvaluationRecordByEvaluateeId(Long evaluateeId);

    /**
     * 通过考核人ID查询考核记录列表
     * 
     * @param evaluatorId 考核人ID
     * @return 考核记录列表
     */
    public List<EvaluationRecord> selectEvaluationRecordByEvaluatorId(Long evaluatorId);

    /**
     * 新增考核记录
     * 
     * @param evaluationRecord 考核记录信息
     * @return 结果
     */
    public int insertEvaluationRecord(EvaluationRecord evaluationRecord);

    /**
     * 修改考核记录
     * 
     * @param evaluationRecord 考核记录信息
     * @return 结果
     */
    public int updateEvaluationRecord(EvaluationRecord evaluationRecord);

    /**
     * 删除考核记录
     * 
     * @param id 考核记录ID
     * @return 结果
     */
    public int deleteEvaluationRecordById(Long id);

    /**
     * 批量删除考核记录
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteEvaluationRecordByIds(Long[] ids);

    /**
     * 通过模板ID删除考核记录
     * 
     * @param templateId 模板ID
     * @return 结果
     */
    public int deleteEvaluationRecordByTemplateId(Long templateId);
}