package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.LoadThresholdMapper;
import com.ruoyi.system.domain.LoadThreshold;
import com.ruoyi.system.service.ILoadThresholdService;

/**
 * 负荷阈值基准Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-05-27
 */
@Service
public class LoadThresholdServiceImpl implements ILoadThresholdService 
{
    @Autowired
    private LoadThresholdMapper loadThresholdMapper;

    /**
     * 查询负荷阈值基准
     * 
     * @param time 负荷阈值基准主键
     * @return 负荷阈值基准
     */
    @Override
    public LoadThreshold selectLoadThresholdByTime(Date time)
    {
        return loadThresholdMapper.selectLoadThresholdByTime(time);
    }

    /**
     * 查询负荷阈值基准列表
     * 
     * @param loadThreshold 负荷阈值基准
     * @return 负荷阈值基准
     */
    @Override
    public List<LoadThreshold> selectLoadThresholdList(LoadThreshold loadThreshold)
    {
        return loadThresholdMapper.selectLoadThresholdList(loadThreshold);
    }

    /**
     * 新增负荷阈值基准
     * 
     * @param loadThreshold 负荷阈值基准
     * @return 结果
     */
    @Override
    public int insertLoadThreshold(LoadThreshold loadThreshold)
    {
        return loadThresholdMapper.insertLoadThreshold(loadThreshold);
    }

    /**
     * 修改负荷阈值基准
     * 
     * @param loadThreshold 负荷阈值基准
     * @return 结果
     */
    @Override
    public int updateLoadThreshold(LoadThreshold loadThreshold)
    {
        return loadThresholdMapper.updateLoadThreshold(loadThreshold);
    }

    /**
     * 批量删除负荷阈值基准
     * 
     * @param times 需要删除的负荷阈值基准主键
     * @return 结果
     */
    @Override
    public int deleteLoadThresholdByTimes(Date[] times)
    {
        return loadThresholdMapper.deleteLoadThresholdByTimes(times);
    }

    /**
     * 删除负荷阈值基准信息
     * 
     * @param time 负荷阈值基准主键
     * @return 结果
     */
    @Override
    public int deleteLoadThresholdByTime(Date time)
    {
        return loadThresholdMapper.deleteLoadThresholdByTime(time);
    }
}
