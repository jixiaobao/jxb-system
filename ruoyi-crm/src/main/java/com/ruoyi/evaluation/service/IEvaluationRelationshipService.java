package com.ruoyi.evaluation.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.evaluation.domain.EvaluationRelationship;

/**
 * 评价关系服务层
 * 
 * @author ruoyi
 */
public interface IEvaluationRelationshipService extends IService<EvaluationRelationship>
{
    /**
     * 查询评价关系列表
     * 
     * @param evaluationRelationship 评价关系信息
     * @return 评价关系集合
     */
    public List<EvaluationRelationship> selectEvaluationRelationshipList(EvaluationRelationship evaluationRelationship);

    /**
     * 查询评价关系
     * 
     * @param id 评价关系ID
     * @return 评价关系
     */
    public EvaluationRelationship selectEvaluationRelationshipById(Long id);

    /**
     * 通过模板ID查询评价关系列表
     * 
     * @param templateId 模板ID
     * @return 评价关系列表
     */
    public List<EvaluationRelationship> selectEvaluationRelationshipByTemplateId(Long templateId);

    /**
     * 通过评价人ID查询评价关系列表
     * 
     * @param evaluatorId 评价人ID
     * @return 评价关系列表
     */
    public List<EvaluationRelationship> selectEvaluationRelationshipByEvaluatorId(Long evaluatorId);

    /**
     * 通过被评价人ID查询评价关系列表
     * 
     * @param evaluatedId 被评价人ID
     * @return 评价关系列表
     */
    public List<EvaluationRelationship> selectEvaluationRelationshipByEvaluatedId(Long evaluatedId);

    /**
     * 新增评价关系
     * 
     * @param evaluationRelationship 评价关系信息
     * @return 结果
     */
    public int insertEvaluationRelationship(EvaluationRelationship evaluationRelationship);

    /**
     * 修改评价关系
     * 
     * @param evaluationRelationship 评价关系信息
     * @return 结果
     */
    public int updateEvaluationRelationship(EvaluationRelationship evaluationRelationship);

    /**
     * 删除评价关系信息
     * 
     * @param id 评价关系ID
     * @return 结果
     */
    public int deleteEvaluationRelationshipById(Long id);

    /**
     * 批量删除评价关系
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteEvaluationRelationshipByIds(Long[] ids);
}