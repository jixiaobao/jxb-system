package com.ruoyi.evaluation.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.evaluation.mapper.EvaluationRelationshipMapper;
import com.ruoyi.evaluation.domain.EvaluationRelationship;
import com.ruoyi.evaluation.service.IEvaluationRelationshipService;
import com.ruoyi.evaluation.service.IEvaluationTemplateService;
import com.ruoyi.evaluation.domain.EvaluationTemplate;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;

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
    
    @Autowired
    private ISysUserService sysUserService;
    
    @Autowired
    private IEvaluationTemplateService evaluationTemplateService;

    /**
     * 查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipList(EvaluationRelationship evaluationRelationship)
    {
        List<EvaluationRelationship> list = evaluationRelationshipMapper.selectEvaluationRelationshipList(evaluationRelationship);
        
        // 关联查询用户姓名和模板名称
        for (EvaluationRelationship relationship : list) {
            // 查询评价人姓名
            if (relationship.getEvaluatorId() != null) {
                try {
                    SysUser evaluator = sysUserService.selectUserById(relationship.getEvaluatorId());
                    if (evaluator != null) {
                        relationship.setEvaluatorName(evaluator.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatorName("用户" + relationship.getEvaluatorId());
                }
            }
            
            // 查询被评价人姓名
            if (relationship.getEvaluatedId() != null) {
                try {
                    SysUser evaluated = sysUserService.selectUserById(relationship.getEvaluatedId());
                    if (evaluated != null) {
                        relationship.setEvaluatedName(evaluated.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatedName("用户" + relationship.getEvaluatedId());
                }
            }
            
            // 查询模板名称
            if (relationship.getTemplateId() != null) {
                try {
                    EvaluationTemplate template = evaluationTemplateService.selectEvaluationTemplateById(relationship.getTemplateId());
                    if (template != null) {
                        relationship.setTemplateName(template.getTemplateName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setTemplateName("模板" + relationship.getTemplateId());
                }
            }
        }
        
        return list;
    }

    /**
     * 查询评价关系
     */
    @Override
    public EvaluationRelationship selectEvaluationRelationshipById(Long id)
    {
        EvaluationRelationship relationship = evaluationRelationshipMapper.selectEvaluationRelationshipById(id);
        
        // 关联查询用户姓名和模板名称
        if (relationship != null) {
            // 查询评价人姓名
            if (relationship.getEvaluatorId() != null) {
                try {
                    SysUser evaluator = sysUserService.selectUserById(relationship.getEvaluatorId());
                    if (evaluator != null) {
                        relationship.setEvaluatorName(evaluator.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatorName("用户" + relationship.getEvaluatorId());
                }
            }
            
            // 查询被评价人姓名
            if (relationship.getEvaluatedId() != null) {
                try {
                    SysUser evaluated = sysUserService.selectUserById(relationship.getEvaluatedId());
                    if (evaluated != null) {
                        relationship.setEvaluatedName(evaluated.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatedName("用户" + relationship.getEvaluatedId());
                }
            }
            
            // 查询模板名称
            if (relationship.getTemplateId() != null) {
                try {
                    EvaluationTemplate template = evaluationTemplateService.selectEvaluationTemplateById(relationship.getTemplateId());
                    if (template != null) {
                        relationship.setTemplateName(template.getTemplateName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setTemplateName("模板" + relationship.getTemplateId());
                }
            }
        }
        
        return relationship;
    }

    /**
     * 通过模板ID查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipByTemplateId(Long templateId)
    {
        List<EvaluationRelationship> list = evaluationRelationshipMapper.selectEvaluationRelationshipByTemplateId(templateId);
        
        // 关联查询用户姓名和模板名称
        for (EvaluationRelationship relationship : list) {
            // 查询评价人姓名
            if (relationship.getEvaluatorId() != null) {
                try {
                    SysUser evaluator = sysUserService.selectUserById(relationship.getEvaluatorId());
                    if (evaluator != null) {
                        relationship.setEvaluatorName(evaluator.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatorName("用户" + relationship.getEvaluatorId());
                }
            }
            
            // 查询被评价人姓名
            if (relationship.getEvaluatedId() != null) {
                try {
                    SysUser evaluated = sysUserService.selectUserById(relationship.getEvaluatedId());
                    if (evaluated != null) {
                        relationship.setEvaluatedName(evaluated.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatedName("用户" + relationship.getEvaluatedId());
                }
            }
            
            // 查询模板名称
            if (relationship.getTemplateId() != null) {
                try {
                    EvaluationTemplate template = evaluationTemplateService.selectEvaluationTemplateById(relationship.getTemplateId());
                    if (template != null) {
                        relationship.setTemplateName(template.getTemplateName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setTemplateName("模板" + relationship.getTemplateId());
                }
            }
        }
        
        return list;
    }

    /**
     * 通过评价人ID查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipByEvaluatorId(Long evaluatorId)
    {
        List<EvaluationRelationship> list = evaluationRelationshipMapper.selectEvaluationRelationshipByEvaluatorId(evaluatorId);
        
        // 关联查询用户姓名和模板名称
        for (EvaluationRelationship relationship : list) {
            // 查询评价人姓名
            if (relationship.getEvaluatorId() != null) {
                try {
                    SysUser evaluator = sysUserService.selectUserById(relationship.getEvaluatorId());
                    if (evaluator != null) {
                        relationship.setEvaluatorName(evaluator.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatorName("用户" + relationship.getEvaluatorId());
                }
            }
            
            // 查询被评价人姓名
            if (relationship.getEvaluatedId() != null) {
                try {
                    SysUser evaluated = sysUserService.selectUserById(relationship.getEvaluatedId());
                    if (evaluated != null) {
                        relationship.setEvaluatedName(evaluated.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatedName("用户" + relationship.getEvaluatedId());
                }
            }
            
            // 查询模板名称
            if (relationship.getTemplateId() != null) {
                try {
                    EvaluationTemplate template = evaluationTemplateService.selectEvaluationTemplateById(relationship.getTemplateId());
                    if (template != null) {
                        relationship.setTemplateName(template.getTemplateName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setTemplateName("模板" + relationship.getTemplateId());
                }
            }
        }
        
        return list;
    }

    /**
     * 通过被评价人ID查询评价关系列表
     */
    @Override
    public List<EvaluationRelationship> selectEvaluationRelationshipByEvaluatedId(Long evaluatedId)
    {
        List<EvaluationRelationship> list = evaluationRelationshipMapper.selectEvaluationRelationshipByEvaluatedId(evaluatedId);
        
        // 关联查询用户姓名和模板名称
        for (EvaluationRelationship relationship : list) {
            // 查询评价人姓名
            if (relationship.getEvaluatorId() != null) {
                try {
                    SysUser evaluator = sysUserService.selectUserById(relationship.getEvaluatorId());
                    if (evaluator != null) {
                        relationship.setEvaluatorName(evaluator.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatorName("用户" + relationship.getEvaluatorId());
                }
            }
            
            // 查询被评价人姓名
            if (relationship.getEvaluatedId() != null) {
                try {
                    SysUser evaluated = sysUserService.selectUserById(relationship.getEvaluatedId());
                    if (evaluated != null) {
                        relationship.setEvaluatedName(evaluated.getNickName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setEvaluatedName("用户" + relationship.getEvaluatedId());
                }
            }
            
            // 查询模板名称
            if (relationship.getTemplateId() != null) {
                try {
                    EvaluationTemplate template = evaluationTemplateService.selectEvaluationTemplateById(relationship.getTemplateId());
                    if (template != null) {
                        relationship.setTemplateName(template.getTemplateName());
                    }
                } catch (Exception e) {
                    // 关联查询失败时，设置默认值
                    relationship.setTemplateName("模板" + relationship.getTemplateId());
                }
            }
        }
        
        return list;
    }

    /**
     * 新增评价关系
     */
    @Override
    public int insertEvaluationRelationship(EvaluationRelationship evaluationRelationship)
    {
        // 业务验证：不能自评
        if (evaluationRelationship.getEvaluatorId() != null && 
            evaluationRelationship.getEvaluatedId() != null &&
            evaluationRelationship.getEvaluatorId().equals(evaluationRelationship.getEvaluatedId())) {
            throw new ServiceException("评价人和被评价人不能是同一人");
        }
        
        // 业务验证：关系不能重复
        EvaluationRelationship query = new EvaluationRelationship();
        query.setTemplateId(evaluationRelationship.getTemplateId());
        query.setEvaluatorId(evaluationRelationship.getEvaluatorId());
        query.setEvaluatedId(evaluationRelationship.getEvaluatedId());
        query.setRelationshipType(evaluationRelationship.getRelationshipType());
        
        List<EvaluationRelationship> existingRelations = evaluationRelationshipMapper.selectEvaluationRelationshipList(query);
        if (existingRelations != null && !existingRelations.isEmpty()) {
            throw new ServiceException("该评价关系已存在，请勿重复添加");
        }
        
        // 自动设置createBy、createTime、tenantId等字段
        // 这些字段由BaseEntity自动处理，MyBatis-Plus会自动填充
        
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
    public int deleteEvaluationRelationshipById(Long id)
    {
        return evaluationRelationshipMapper.deleteEvaluationRelationshipById(id);
    }

    /**
     * 批量删除评价关系
     */
    @Override
    public int deleteEvaluationRelationshipByIds(Long[] ids)
    {
        return evaluationRelationshipMapper.deleteEvaluationRelationshipByIds(ids);
    }
}