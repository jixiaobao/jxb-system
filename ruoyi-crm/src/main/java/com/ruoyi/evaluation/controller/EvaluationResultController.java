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
import com.ruoyi.evaluation.domain.EvaluationResult;
import com.ruoyi.evaluation.service.IEvaluationResultService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 考核结果Controller
 * 
 * @author ruoyi
 * @date 2024-07-05
 */
@RestController
@RequestMapping("/evaluation/result")
public class EvaluationResultController extends BaseController
{
    @Autowired
    private IEvaluationResultService evaluationResultService;

    /**
     * 查询考核结果列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:list')")
    @GetMapping("/list")
    public TableDataInfo list(EvaluationResult evaluationResult)
    {
        startPage();
        List<EvaluationResult> list = evaluationResultService.selectEvaluationResultList(evaluationResult);
        return getDataTable(list);
    }

    /**
     * 通过考核记录ID查询考核结果列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:list')")
    @GetMapping("/record/{recordId}")
    public AjaxResult getByRecordId(@PathVariable("recordId") Long recordId)
    {
        return AjaxResult.success(evaluationResultService.selectEvaluationResultByRecordId(recordId));
    }

    /**
     * 通过指标ID查询考核结果列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:list')")
    @GetMapping("/indicator/{indicatorId}")
    public AjaxResult getByIndicatorId(@PathVariable("indicatorId") Long indicatorId)
    {
        return AjaxResult.success(evaluationResultService.selectEvaluationResultByIndicatorId(indicatorId));
    }

    /**
     * 导出考核结果列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:export')")
    @Log(title = "考核结果", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EvaluationResult evaluationResult)
    {
        List<EvaluationResult> list = evaluationResultService.selectEvaluationResultList(evaluationResult);
        ExcelUtil<EvaluationResult> util = new ExcelUtil<EvaluationResult>(EvaluationResult.class);
        util.exportExcel(response, list, "考核结果数据");
    }

    /**
     * 获取考核结果详细信息
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(evaluationResultService.selectEvaluationResultById(id));
    }

    /**
     * 新增考核结果
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:add')")
    @Log(title = "考核结果", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EvaluationResult evaluationResult)
    {
        return toAjax(evaluationResultService.insertEvaluationResult(evaluationResult));
    }

    /**
     * 修改考核结果
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:edit')")
    @Log(title = "考核结果", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EvaluationResult evaluationResult)
    {
        return toAjax(evaluationResultService.updateEvaluationResult(evaluationResult));
    }

    /**
     * 删除考核结果
     */
    @PreAuthorize("@ss.hasPermi('evaluation:result:remove')")
    @Log(title = "考核结果", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(evaluationResultService.deleteEvaluationResultByIds(ids));
    }
}