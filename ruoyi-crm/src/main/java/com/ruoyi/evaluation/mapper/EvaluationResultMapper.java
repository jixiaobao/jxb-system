package com.ruoyi.evaluation.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.evaluation.domain.EvaluationResult;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考核结果 数据层
 * 
 * @author ruoyi
 */
@Mapper
public interface EvaluationResultMapper extends BaseMapper<EvaluationResult>
{
    /**
     * 查询考核结果列表
     * 
     * @param evaluationResult 考核结果信息
     * @return 考核结果集合
     */
    public List<EvaluationResult> selectEvaluationResultList(EvaluationResult evaluationResult);

    /**
     * 通过ID查询考核结果
     * 
     * @param id 考核结果ID
     * @return 考核结果
     */
    public EvaluationResult selectEvaluationResultById(Long id);

    /**
     * 通过考核记录ID查询考核结果列表
     * 
     * @param recordId 考核记录ID
     * @return 考核结果列表
     */
    public List<EvaluationResult> selectEvaluationResultByRecordId(Long recordId);

    /**
     * 通过指标ID查询考核结果列表
     * 
     * @param indicatorId 指标ID
     * @return 考核结果列表
     */
    public List<EvaluationResult> selectEvaluationResultByIndicatorId(Long indicatorId);

    /**
     * 新增考核结果
     * 
     * @param evaluationResult 考核结果信息
     * @return 结果
     */
    public int insertEvaluationResult(EvaluationResult evaluationResult);

    /**
     * 修改考核结果
     * 
     * @param evaluationResult 考核结果信息
     * @return 结果
     */
    public int updateEvaluationResult(EvaluationResult evaluationResult);

    /**
     * 删除考核结果
     * 
     * @param id 考核结果ID
     * @return 结果
     */
    public int deleteEvaluationResultById(Long id);

    /**
     * 批量删除考核结果
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteEvaluationResultByIds(Long[] ids);

    /**
     * 通过考核记录ID删除考核结果
     * 
     * @param recordId 考核记录ID
     * @return 结果
     */
    public int deleteEvaluationResultByRecordId(Long recordId);
}