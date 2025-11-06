package com.ruoyi.evaluation.controller;

import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.evaluation.domain.EvaluationTemplate;
import com.ruoyi.evaluation.service.IEvaluationTemplateService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 考核模板Controller
 * 
 * @author ruoyi
 * @date 2024-07-05
 */
@RestController
@RequestMapping("/evaluation/template")
public class EvaluationTemplateController extends BaseController
{
    @Autowired
    private IEvaluationTemplateService evaluationTemplateService;

    /**
     * 查询考核模板列表
     */
    // @PreAuthorize("@ss.hasPermi('evaluation:template:list')")
    @GetMapping("/list")
    //@PreAuthorize("@ss.hasPermi('evaluation:template:list')")
    public TableDataInfo list(EvaluationTemplate evaluationTemplate)
    {
        startPage();
        List<EvaluationTemplate> list = evaluationTemplateService.selectEvaluationTemplateList(evaluationTemplate);
        return getDataTable(list);
    }

    /**
     * 导出考核模板列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:template:export')")
    @Log(title = "考核模板", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EvaluationTemplate evaluationTemplate)
    {
        List<EvaluationTemplate> list = evaluationTemplateService.selectEvaluationTemplateList(evaluationTemplate);
        ExcelUtil<EvaluationTemplate> util = new ExcelUtil<EvaluationTemplate>(EvaluationTemplate.class);
        util.exportExcel(response, list, "考核模板数据");
    }

    /**
     * 获取考核模板详细信息
     */
    @PreAuthorize("@ss.hasPermi('evaluation:template:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(evaluationTemplateService.selectEvaluationTemplateById(id));
    }

    /**
     * 新增考核模板
     */
    // @PreAuthorize("@ss.hasPermi('evaluation:template:add')")
    @Log(title = "考核模板", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public AjaxResult add(@RequestBody EvaluationTemplate evaluationTemplate)
    {
        // 数据验证：templateName必填
        if (evaluationTemplate.getTemplateName() == null || evaluationTemplate.getTemplateName().trim().isEmpty()) {
            return AjaxResult.error("模板名称不能为空");
        }
        
        // 自动设置createBy、createTime
        evaluationTemplate.setCreateBy(getUsername());
        evaluationTemplate.setCreateTime(new Date());
        
        // 处理租户ID：如果是数字字符串才进行转换，否则不设置或使用默认值
        String tenant = getLoginUser().getTenant();
        if (tenant != null && !tenant.isEmpty()) {
            try {
                evaluationTemplate.setTenantId(Long.parseLong(tenant));
            } catch (NumberFormatException e) {
                // 如果租户ID不是数字格式，记录日志但不影响功能
                logger.warn("Invalid tenant ID format: {}", tenant);
                // 设置默认租户ID为1
                evaluationTemplate.setTenantId(1L);
            }
        } else {
            // 如果租户为空，设置默认值
            evaluationTemplate.setTenantId(1L);
        }
        
        return toAjax(evaluationTemplateService.insertEvaluationTemplate(evaluationTemplate));
    }

    /**
     * 修改考核模板
     */
    @PreAuthorize("@ss.hasPermi('evaluation:template:edit')")
    @Log(title = "考核模板", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EvaluationTemplate evaluationTemplate)
    {
        return toAjax(evaluationTemplateService.updateEvaluationTemplate(evaluationTemplate));
    }

    /**
     * 删除考核模板
     */
    @PreAuthorize("@ss.hasPermi('evaluation:template:remove')")
    @Log(title = "考核模板", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(evaluationTemplateService.deleteEvaluationTemplateByIds(ids));
    }
}