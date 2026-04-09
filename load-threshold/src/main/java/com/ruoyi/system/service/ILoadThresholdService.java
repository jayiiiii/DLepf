package com.ruoyi.system.service;

import java.util.Date;
import java.util.List;
import com.ruoyi.system.domain.LoadThreshold;

/**
 * 负荷阈值基准Service接口
 * 
 * @author ruoyi
 * @date 2025-05-27
 */
public interface ILoadThresholdService 
{
    /**
     * 查询负荷阈值基准
     * 
     * @param time 负荷阈值基准主键
     * @return 负荷阈值基准
     */
    public LoadThreshold selectLoadThresholdByTime(Date time);

    /**
     * 查询负荷阈值基准列表
     * 
     * @param loadThreshold 负荷阈值基准
     * @return 负荷阈值基准集合
     */
    public List<LoadThreshold> selectLoadThresholdList(LoadThreshold loadThreshold);

    /**
     * 新增负荷阈值基准
     * 
     * @param loadThreshold 负荷阈值基准
     * @return 结果
     */
    public int insertLoadThreshold(LoadThreshold loadThreshold);

    /**
     * 修改负荷阈值基准
     * 
     * @param loadThreshold 负荷阈值基准
     * @return 结果
     */
    public int updateLoadThreshold(LoadThreshold loadThreshold);

    /**
     * 批量删除负荷阈值基准
     * 
     * @param times 需要删除的负荷阈值基准主键集合
     * @return 结果
     */
    public int deleteLoadThresholdByTimes(Date[] times);

    /**
     * 删除负荷阈值基准信息
     * 
     * @param time 负荷阈值基准主键
     * @return 结果
     */
    public int deleteLoadThresholdByTime(Date time);
}
