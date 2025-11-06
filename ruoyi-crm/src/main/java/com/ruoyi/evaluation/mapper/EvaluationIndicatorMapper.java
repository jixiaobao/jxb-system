package com.ruoyi.evaluation.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.evaluation.domain.EvaluationIndicator;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考核指标 数据层
 * 
 * @author ruoyi
 */
@Mapper
public interface EvaluationIndicatorMapper extends BaseMapper<EvaluationIndicator>
{
    /**
     * 查询考核指标列表
     * 
     * @param evaluationIndicator 考核指标信息
     * @return 考核指标集合
     */
    public List<EvaluationIndicator> selectEvaluationIndicatorList(EvaluationIndicator evaluationIndicator);

    /**
     * 通过ID查询考核指标
     * 
     * @param id 考核指标ID
     * @return 考核指标
     */
    public EvaluationIndicator selectEvaluationIndicatorById(Long id);

    /**
     * 通过模板ID查询考核指标列表
     * 
     * @param templateId 模板ID
     * @return 考核指标列表
     */
    public List<EvaluationIndicator> selectEvaluationIndicatorByTemplateId(Long templateId);

    /**
     * 新增考核指标
     * 
     * @param evaluationIndicator 考核指标信息
     * @return 结果
     */
    public int insertEvaluationIndicator(EvaluationIndicator evaluationIndicator);

    /**
     * 修改考核指标
     * 
     * @param evaluationIndicator 考核指标信息
     * @return 结果
     */
    public int updateEvaluationIndicator(EvaluationIndicator evaluationIndicator);

    /**
     * 删除考核指标
     * 
     * @param id 考核指标ID
     * @return 结果
     */
    public int deleteEvaluationIndicatorById(Long id);

    /**
     * 批量删除考核指标
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteEvaluationIndicatorByIds(Long[] ids);

    /**
     * 通过模板ID删除考核指标
     * 
     * @param templateId 模板ID
     * @return 结果
     */
    public int deleteEvaluationIndicatorByTemplateId(Long templateId);
}