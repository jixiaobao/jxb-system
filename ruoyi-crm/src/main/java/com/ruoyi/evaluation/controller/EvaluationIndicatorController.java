package com.ruoyi.evaluation.controller;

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
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.evaluation.domain.EvaluationIndicator;
import com.ruoyi.evaluation.service.IEvaluationIndicatorService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 考核指标Controller
 * 
 * @author ruoyi
 * @date 2024-07-05
 */
@RestController
@RequestMapping("/evaluation/indicator")
public class EvaluationIndicatorController extends BaseController
{
    @Autowired
    private IEvaluationIndicatorService evaluationIndicatorService;

    /**
     * 查询考核指标列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:indicator:list')")
    @GetMapping("/list")
    public TableDataInfo list(EvaluationIndicator evaluationIndicator)
    {
        startPage();
        List<EvaluationIndicator> list = evaluationIndicatorService.selectEvaluationIndicatorList(evaluationIndicator);
        return getDataTable(list);
    }

    /**
     * 通过模板ID查询考核指标列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:indicator:list')")
    @GetMapping("/template/{templateId}")
    public AjaxResult getByTemplateId(@PathVariable("templateId") Long templateId)
    {
        return AjaxResult.success(evaluationIndicatorService.selectEvaluationIndicatorByTemplateId(templateId));
    }

    /**
     * 导出考核指标列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:indicator:export')")
    @Log(title = "考核指标", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EvaluationIndicator evaluationIndicator)
    {
        List<EvaluationIndicator> list = evaluationIndicatorService.selectEvaluationIndicatorList(evaluationIndicator);
        ExcelUtil<EvaluationIndicator> util = new ExcelUtil<EvaluationIndicator>(EvaluationIndicator.class);
        util.exportExcel(response, list, "考核指标数据");
    }

    /**
     * 获取考核指标详细信息
     */
    @PreAuthorize("@ss.hasPermi('evaluation:indicator:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(evaluationIndicatorService.selectEvaluationIndicatorById(id));
    }

    /**
     * 新增考核指标
     */
    @PreAuthorize("@ss.hasPermi('evaluation:indicator:add')")
    @Log(title = "考核指标", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EvaluationIndicator evaluationIndicator)
    {
        return toAjax(evaluationIndicatorService.insertEvaluationIndicator(evaluationIndicator));
    }

    /**
     * 修改考核指标
     */
    @PreAuthorize("@ss.hasPermi('evaluation:indicator:edit')")
    @Log(title = "考核指标", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EvaluationIndicator evaluationIndicator)
    {
        return toAjax(evaluationIndicatorService.updateEvaluationIndicator(evaluationIndicator));
    }

    /**
     * 删除考核指标
     */
    @PreAuthorize("@ss.hasPermi('evaluation:indicator:remove')")
    @Log(title = "考核指标", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(evaluationIndicatorService.deleteEvaluationIndicatorByIds(ids));
    }
}