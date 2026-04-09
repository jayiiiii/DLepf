package com.ruoyi.test.controller;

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
import com.ruoyi.test.domain.Testgenerator;
import com.ruoyi.test.service.ITestgeneratorService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 测试Controller
 * 
 * @author ruoyi
 * @date 2025-04-25
 */
@RestController
@RequestMapping("/test/testgenerator")
public class TestgeneratorController extends BaseController
{
    @Autowired
    private ITestgeneratorService testgeneratorService;

    /**
     * 查询测试列表
     */
    @PreAuthorize("@ss.hasPermi('test:testgenerator:list')")
    @GetMapping("/list")
    public TableDataInfo list(Testgenerator testgenerator)
    {
        startPage();
        List<Testgenerator> list = testgeneratorService.selectTestgeneratorList(testgenerator);
        return getDataTable(list);
    }

    /**
     * 导出测试列表
     */
    @PreAuthorize("@ss.hasPermi('test:testgenerator:export')")
    @Log(title = "测试", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Testgenerator testgenerator)
    {
        List<Testgenerator> list = testgeneratorService.selectTestgeneratorList(testgenerator);
        ExcelUtil<Testgenerator> util = new ExcelUtil<Testgenerator>(Testgenerator.class);
        util.exportExcel(response, list, "测试数据");
    }

    /**
     * 获取测试详细信息
     */
    @PreAuthorize("@ss.hasPermi('test:testgenerator:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(testgeneratorService.selectTestgeneratorById(id));
    }

    /**
     * 新增测试
     */
    @PreAuthorize("@ss.hasPermi('test:testgenerator:add')")
    @Log(title = "测试", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Testgenerator testgenerator)
    {
        return toAjax(testgeneratorService.insertTestgenerator(testgenerator));
    }

    /**
     * 修改测试
     */
    @PreAuthorize("@ss.hasPermi('test:testgenerator:edit')")
    @Log(title = "测试", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Testgenerator testgenerator)
    {
        return toAjax(testgeneratorService.updateTestgenerator(testgenerator));
    }

    /**
     * 删除测试
     */
    @PreAuthorize("@ss.hasPermi('test:testgenerator:remove')")
    @Log(title = "测试", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(testgeneratorService.deleteTestgeneratorByIds(ids));
    }
}
