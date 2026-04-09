package com.ruoyi.web.controller.system;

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
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.LoadThreshold;
import com.ruoyi.system.service.ILoadThresholdService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 负荷阈值基准Controller
 * 
 * @author ruoyi
 * @date 2025-05-27
 */
@RestController
@RequestMapping("/system/threshold")
public class LoadThresholdController extends BaseController
{
    @Autowired
    private ILoadThresholdService loadThresholdService;

    /**
     * 查询负荷阈值基准列表
     */
    @PreAuthorize("@ss.hasPermi('system:threshold:list')")
    @GetMapping("/list")
    public TableDataInfo list(LoadThreshold loadThreshold)
    {
        startPage();
        List<LoadThreshold> list = loadThresholdService.selectLoadThresholdList(loadThreshold);
        return getDataTable(list);
    }

    /**
     * 导出负荷阈值基准列表
     */
    @PreAuthorize("@ss.hasPermi('system:threshold:export')")
    @Log(title = "负荷阈值基准", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, LoadThreshold loadThreshold)
    {
        List<LoadThreshold> list = loadThresholdService.selectLoadThresholdList(loadThreshold);
        ExcelUtil<LoadThreshold> util = new ExcelUtil<LoadThreshold>(LoadThreshold.class);
        util.exportExcel(response, list, "负荷阈值基准数据");
    }

    /**
     * 获取负荷阈值基准详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:threshold:query')")
    @GetMapping(value = "/{time}")
    public AjaxResult getInfo(@PathVariable("time") Date time)
    {
        return success(loadThresholdService.selectLoadThresholdByTime(time));
    }

    /**
     * 新增负荷阈值基准
     */
    @PreAuthorize("@ss.hasPermi('system:threshold:add')")
    @Log(title = "负荷阈值基准", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody LoadThreshold loadThreshold)
    {
        return toAjax(loadThresholdService.insertLoadThreshold(loadThreshold));
    }

    /**
     * 修改负荷阈值基准
     */
    @PreAuthorize("@ss.hasPermi('system:threshold:edit')")
    @Log(title = "负荷阈值基准", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody LoadThreshold loadThreshold)
    {
        return toAjax(loadThresholdService.updateLoadThreshold(loadThreshold));
    }

    /**
     * 删除负荷阈值基准
     */
    @PreAuthorize("@ss.hasPermi('system:threshold:remove')")
    @Log(title = "负荷阈值基准", businessType = BusinessType.DELETE)
	@DeleteMapping("/{times}")
    public AjaxResult remove(@PathVariable Date[] times)
    {
        return toAjax(loadThresholdService.deleteLoadThresholdByTimes(times));
    }
}
