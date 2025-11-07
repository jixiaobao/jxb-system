package com.ruoyi.evaluation.controller;

import java.util.List;
import java.util.ArrayList;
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
import com.ruoyi.common.constant.HttpStatus;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.evaluation.domain.EvaluationRelationship;
import com.ruoyi.evaluation.service.IEvaluationRelationshipService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 评价关系Controller
 * 
 * @author ruoyi
 * @date 2024-07-05
 */
@RestController
@RequestMapping("/evaluation/relationship")
public class EvaluationRelationshipController extends BaseController
{
    @Autowired
    private IEvaluationRelationshipService evaluationRelationshipService;

    /**
     * 查询评价关系列表
     */
    // @PreAuthorize("@ss.hasPermi('evaluation:relationship:list')")
    @GetMapping("/list")
    public TableDataInfo list(EvaluationRelationship evaluationRelationship)
    {
        TableDataInfo rspData = new TableDataInfo();
        try {
            // 尝试获取分页参数，如果没有则使用默认值
            try {
                startPage();
            } catch (Exception e) {
                // 忽略分页异常，使用不分页的方式
            }
            
            // 查询评价关系列表，Service层会自动关联查询用户姓名
            List<EvaluationRelationship> list = evaluationRelationshipService.selectEvaluationRelationshipList(evaluationRelationship);
            
            rspData.setCode(HttpStatus.SUCCESS);
            rspData.setMsg("操作成功");
            rspData.setRows(list);
            rspData.setTotal(list.size());
        } catch (Exception e) {
            logger.error("查询评价关系列表失败", e);
            rspData.setCode(HttpStatus.ERROR);
            rspData.setMsg("查询失败: " + e.getMessage());
            rspData.setRows(new ArrayList<>());
            rspData.setTotal(0);
        }
        return rspData;
    }

    /**
     * 导出评价关系列表
     */
    @PreAuthorize("@ss.hasPermi('evaluation:relationship:export')")
    @Log(title = "评价关系", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(EvaluationRelationship evaluationRelationship)
    {
        List<EvaluationRelationship> list = evaluationRelationshipService.selectEvaluationRelationshipList(evaluationRelationship);
        ExcelUtil<EvaluationRelationship> util = new ExcelUtil<EvaluationRelationship>(EvaluationRelationship.class);
        return util.exportExcel(list, "评价关系数据");
    }

    /**
     * 获取评价关系详细信息
     */
    @PreAuthorize("@ss.hasPermi('evaluation:relationship:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(evaluationRelationshipService.selectEvaluationRelationshipById(id));
    }

    /**
     * 新增评价关系
     */
    @PreAuthorize("@ss.hasPermi('evaluation:relationship:add')")
    @Log(title = "评价关系", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EvaluationRelationship evaluationRelationship)
    {
        return toAjax(evaluationRelationshipService.insertEvaluationRelationship(evaluationRelationship));
    }

    /**
     * 修改评价关系
     */
    @PreAuthorize("@ss.hasPermi('evaluation:relationship:edit')")
    @Log(title = "评价关系", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EvaluationRelationship evaluationRelationship)
    {
        return toAjax(evaluationRelationshipService.updateEvaluationRelationship(evaluationRelationship));
    }

    /**
     * 删除评价关系
     */
    @PreAuthorize("@ss.hasPermi('evaluation:relationship:remove')")
    @Log(title = "评价关系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(evaluationRelationshipService.deleteEvaluationRelationshipByIds(ids));
    }
}