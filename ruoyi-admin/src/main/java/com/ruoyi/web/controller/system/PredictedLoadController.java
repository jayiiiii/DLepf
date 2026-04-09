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
import com.ruoyi.system.domain.PredictedLoad;
import com.ruoyi.system.service.IPredictedLoadService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * predicted_loadController
 * 
 * @author ruoyi
 * @date 2025-05-15
 */
@RestController
@RequestMapping("/system/load")
public class PredictedLoadController extends BaseController
{
    @Autowired
    private IPredictedLoadService predictedLoadService;

    /**
     * 查询predicted_load列表
     */
    @PreAuthorize("@ss.hasPermi('system:load:list')")
    @GetMapping("/list")

    public TableDataInfo list(PredictedLoad predictedLoad)
    {
        startPage();
        List<PredictedLoad> list = predictedLoadService.selectPredictedLoadList(predictedLoad);
        return getDataTable(list);
    }

    /**
     * 导出predicted_load列表
     */
    @PreAuthorize("@ss.hasPermi('system:load:export')")
    @Log(title = "predicted_load", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PredictedLoad predictedLoad)
    {
        List<PredictedLoad> list = predictedLoadService.selectPredictedLoadList(predictedLoad);
        ExcelUtil<PredictedLoad> util = new ExcelUtil<PredictedLoad>(PredictedLoad.class);
        util.exportExcel(response, list, "predicted_load数据");
    }

    /**
     * 获取predicted_load详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:load:query')")
    @GetMapping(value = "/{time}")
    public AjaxResult getInfo(@PathVariable("time") Date time)
    {
        return success(predictedLoadService.selectPredictedLoadByTime(time));
    }

    /**
     * 新增predicted_load
     */
    @PreAuthorize("@ss.hasPermi('system:load:add')")
    @Log(title = "predicted_load", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PredictedLoad predictedLoad)
    {
        return toAjax(predictedLoadService.insertPredictedLoad(predictedLoad));
    }

    /**
     * 修改predicted_load
     */
    @PreAuthorize("@ss.hasPermi('system:load:edit')")
    @Log(title = "predicted_load", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PredictedLoad predictedLoad)
    {
        return toAjax(predictedLoadService.updatePredictedLoad(predictedLoad));
    }

    /**
     * 删除predicted_load
     */
    @PreAuthorize("@ss.hasPermi('system:load:remove')")
    @Log(title = "predicted_load", businessType = BusinessType.DELETE)
	@DeleteMapping("/{times}")
    public AjaxResult remove(@PathVariable Date[] times)
    {
        return toAjax(predictedLoadService.deletePredictedLoadByTimes(times));
    }
}
