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
import com.ruoyi.evaluation.domain.EvaluationRecord;
import com.ruoyi.evaluation.service.IEvaluationRecordService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 考核记录Controller
 * 
 * @author ruoyi
 * @date 2024-07-05
 */
@RestController
@RequestMapping("/evaluation/record")
public class EvaluationRecordController extends BaseController
{
    @Autowired
    private IEvaluationRecordService evaluationRecordService;

    /**
     * 查询考核记录列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:list')")
    @GetMapping("/list")
    public TableDataInfo list(EvaluationRecord evaluationRecord)
    {
        startPage();
        List<EvaluationRecord> list = evaluationRecordService.selectEvaluationRecordList(evaluationRecord);
        return getDataTable(list);
    }

    /**
     * 通过被考核人ID查询考核记录列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:list')")
    @GetMapping("/evaluatee/{evaluateeId}")
    public AjaxResult getByEvaluateeId(@PathVariable("evaluateeId") Long evaluateeId)
    {
        return AjaxResult.success(evaluationRecordService.selectEvaluationRecordByEvaluateeId(evaluateeId));
    }

    /**
     * 通过考核人ID查询考核记录列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:list')")
    @GetMapping("/evaluator/{evaluatorId}")
    public AjaxResult getByEvaluatorId(@PathVariable("evaluatorId") Long evaluatorId)
    {
        return AjaxResult.success(evaluationRecordService.selectEvaluationRecordByEvaluatorId(evaluatorId));
    }

    /**
     * 导出考核记录列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:export')")
    @Log(title = "考核记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EvaluationRecord evaluationRecord)
    {
        List<EvaluationRecord> list = evaluationRecordService.selectEvaluationRecordList(evaluationRecord);
        ExcelUtil<EvaluationRecord> util = new ExcelUtil<EvaluationRecord>(EvaluationRecord.class);
        util.exportExcel(response, list, "考核记录数据");
    }

    /**
     * 获取考核记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(evaluationRecordService.selectEvaluationRecordById(id));
    }

    /**
     * 新增考核记录
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:add')")
    @Log(title = "考核记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EvaluationRecord evaluationRecord)
    {
        return toAjax(evaluationRecordService.insertEvaluationRecord(evaluationRecord));
    }

    /**
     * 修改考核记录
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:edit')")
    @Log(title = "考核记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EvaluationRecord evaluationRecord)
    {
        return toAjax(evaluationRecordService.updateEvaluationRecord(evaluationRecord));
    }

    /**
     * 删除考核记录
     */
    @PreAuthorize("@ss.hasPermi('evaluation:record:remove')")
    @Log(title = "考核记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(evaluationRecordService.deleteEvaluationRecordByIds(ids));
    }
}