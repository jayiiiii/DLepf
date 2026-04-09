package com.ruoyi.web.controller.system;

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
import com.ruoyi.system.domain.TrueLoad;
import com.ruoyi.system.service.ITrueLoadService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 实际数据Controller
 *
 * @author ruoyi
 * @date 2025-05-17
 */
@RestController
@RequestMapping("/system/trueload")
public class TrueLoadController extends BaseController
{
    @Autowired
    private ITrueLoadService trueLoadService;

    /**
     * 查询实际数据列表
     */
    @PreAuthorize("@ss.hasPermi('system:trueload:list')")
    @GetMapping("/list")
    public TableDataInfo list(TrueLoad trueLoad)
    {
        startPage();
        List<TrueLoad> list = trueLoadService.selectTrueLoadList(trueLoad);
        return getDataTable(list);
    }

    /**
     * 查询实际数据详细列表
     */
    @PreAuthorize("@ss.hasPermi('system:trueload:list')")
    @GetMapping("/detail")
    public TableDataInfo listDetail(TrueLoad trueLoad)
    {
        startPage();
        List<TrueLoad> list = trueLoadService.selectTrueLoadDetailList(trueLoad);
        return getDataTable(list);
    }


    /**
     * 导出实际数据列表
     */
    @PreAuthorize("@ss.hasPermi('system:trueload:export')")
    @Log(title = "实际数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TrueLoad trueLoad)
    {
        List<TrueLoad> list = trueLoadService.selectTrueLoadList(trueLoad);
        ExcelUtil<TrueLoad> util = new ExcelUtil<TrueLoad>(TrueLoad.class);
        util.exportExcel(response, list, "实际数据数据");
    }

    /**
     * 获取实际数据详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:trueload:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(trueLoadService.selectTrueLoadById(id));
    }

    /**
     * 新增实际数据
     */
    @PreAuthorize("@ss.hasPermi('system:trueload:add')")
    @Log(title = "实际数据", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody TrueLoad trueLoad)
    {

        return toAjax(trueLoadService.insertTrueLoad(trueLoad));
    }

    /**
     * 修改实际数据
     */
    @PreAuthorize("@ss.hasPermi('system:trueload:edit')")
    @Log(title = "实际数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody TrueLoad trueLoad)
    {
        return toAjax(trueLoadService.updateTrueLoad(trueLoad));
    }

    /**
     * 删除实际数据
     */
    @PreAuthorize("@ss.hasPermi('system:trueload:remove')")
    @Log(title = "实际数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(trueLoadService.deleteTrueLoadByIds(ids));
    }
}
