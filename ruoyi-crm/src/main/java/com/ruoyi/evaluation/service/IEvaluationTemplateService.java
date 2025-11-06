package com.ruoyi.evaluation.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.evaluation.domain.EvaluationTemplate;

/**
 * 考核模板 服务层
 * 
 * @author ruoyi
 */
public interface IEvaluationTemplateService extends IService<EvaluationTemplate>
{
    /**
     * 查询考核模板列表
     * 
     * @param evaluationTemplate 考核模板信息
     * @return 考核模板集合
     */
    public List<EvaluationTemplate> selectEvaluationTemplateList(EvaluationTemplate evaluationTemplate);

    /**
     * 查询可用的考核模板列表
     * 
     * @return 考核模板集合
     */
    public List<EvaluationTemplate> selectActiveEvaluationTemplates();

    /**
     * 通过模板状态查询考核模板列表
     * 
     * @param status 模板状态
     * @return 考核模板集合
     */
    public List<EvaluationTemplate> selectEvaluationTemplateByStatus(String status);

    /**
     * 通过ID查询考核模板
     * 
     * @param id 考核模板ID
     * @return 考核模板
     */
    public EvaluationTemplate selectEvaluationTemplateById(Long id);

    /**
     * 新增考核模板
     * 
     * @param evaluationTemplate 考核模板信息
     * @return 结果
     */
    public int insertEvaluationTemplate(EvaluationTemplate evaluationTemplate);

    /**
     * 修改考核模板
     * 
     * @param evaluationTemplate 考核模板信息
     * @return 结果
     */
    public int updateEvaluationTemplate(EvaluationTemplate evaluationTemplate);

    /**
     * 删除考核模板
     * 
     * @param id 考核模板ID
     * @return 结果
     */
    public int deleteEvaluationTemplateById(Long id);

    /**
     * 批量删除考核模板
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteEvaluationTemplateByIds(Long[] ids);
}