package com.ruoyi.evaluation.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.evaluation.mapper.EvaluationRelationshipMapper;
import com.ruoyi.evaluation.domain.EvaluationRelationship;
import com.ruoyi.evaluation.service.IEvaluationRelationshipService;

/**
 * 评价关系服务实现类
 * 
 * @author ruoyi
 */
@Service
public class EvaluationRelationshipServiceImpl extends ServiceImpl<EvaluationRelationshipMapper, EvaluationRelationship> implements IEvaluationRelationshipService
{
    @Autowired
    private EvaluationRelationshipMapper evaluationRelationshipMapper;

    /**
     * 查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipList(EvaluationRelationship evaluationRelationship)
    {
        return evaluationRelationshipMapper.selectEvaluationRelationshipList(evaluationRelationship);
    }

    /**
     * 查询评价关系
     */
    @Override
    public EvaluationRelationship selectEvaluationRelationshipById(Integer relationshipId)
    {
        return evaluationRelationshipMapper.selectEvaluationRelationshipById(relationshipId);
    }

    /**
     * 通过模板ID查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipByTemplateId(Integer templateId)
    {
        return evaluationRelationshipMapper.selectEvaluationRelationshipByTemplateId(templateId);
    }

    /**
     * 通过评价人ID查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipByEvaluatorId(Integer evaluatorId)
    {
        return evaluationRelationshipMapper.selectEvaluationRelationshipByEvaluatorId(evaluatorId);
    }

    /**
     * 通过被评价人ID查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipByEvaluateeId(Integer evaluateeId)
    {
        return evaluationRelationshipMapper.selectEvaluationRelationshipByEvaluateeId(evaluateeId);
    }

    /**
     * 新增评价关系
     */
    @Override
    public int insertEvaluationRelationship(EvaluationRelationship evaluationRelationship)
    {
        return evaluationRelationshipMapper.insertEvaluationRelationship(evaluationRelationship);
    }

    /**
     * 修改评价关系
     */
    @Override
    public int updateEvaluationRelationship(EvaluationRelationship evaluationRelationship)
    {
        return evaluationRelationshipMapper.updateEvaluationRelationship(evaluationRelationship);
    }

    /**
     * 删除评价关系信息
     */
    @Override
    public int deleteEvaluationRelationshipById(Integer relationshipId)
    {
        return evaluationRelationshipMapper.deleteEvaluationRelationshipById(relationshipId);
    }

    /**
     * 批量删除评价关系
     */
    @Override
    public int deleteEvaluationRelationshipByIds(Integer[] relationshipIds)
    {
        return evaluationRelationshipMapper.deleteEvaluationRelationshipByIds(relationshipIds);
    }
}