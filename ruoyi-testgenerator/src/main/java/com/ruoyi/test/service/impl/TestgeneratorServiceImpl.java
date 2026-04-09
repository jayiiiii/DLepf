package com.ruoyi.test.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.test.mapper.TestgeneratorMapper;
import com.ruoyi.test.domain.Testgenerator;
import com.ruoyi.test.service.ITestgeneratorService;

/**
 * 测试Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-04-25
 */
@Service
public class TestgeneratorServiceImpl implements ITestgeneratorService 
{
    @Autowired
    private TestgeneratorMapper testgeneratorMapper;

    /**
     * 查询测试
     * 
     * @param id 测试主键
     * @return 测试
     */
    @Override
    public Testgenerator selectTestgeneratorById(Long id)
    {
        return testgeneratorMapper.selectTestgeneratorById(id);
    }

    /**
     * 查询测试列表
     * 
     * @param testgenerator 测试
     * @return 测试
     */
    @Override
    public List<Testgenerator> selectTestgeneratorList(Testgenerator testgenerator)
    {
        return testgeneratorMapper.selectTestgeneratorList(testgenerator);
    }

    /**
     * 新增测试
     * 
     * @param testgenerator 测试
     * @return 结果
     */
    @Override
    public int insertTestgenerator(Testgenerator testgenerator)
    {
        return testgeneratorMapper.insertTestgenerator(testgenerator);
    }

    /**
     * 修改测试
     * 
     * @param testgenerator 测试
     * @return 结果
     */
    @Override
    public int updateTestgenerator(Testgenerator testgenerator)
    {
        return testgeneratorMapper.updateTestgenerator(testgenerator);
    }

    /**
     * 批量删除测试
     * 
     * @param ids 需要删除的测试主键
     * @return 结果
     */
    @Override
    public int deleteTestgeneratorByIds(Long[] ids)
    {
        return testgeneratorMapper.deleteTestgeneratorByIds(ids);
    }

    /**
     * 删除测试信息
     * 
     * @param id 测试主键
     * @return 结果
     */
    @Override
    public int deleteTestgeneratorById(Long id)
    {
        return testgeneratorMapper.deleteTestgeneratorById(id);
    }
}
