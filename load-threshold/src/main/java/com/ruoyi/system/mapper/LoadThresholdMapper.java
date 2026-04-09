package com.ruoyi.system.mapper;

import java.util.Date;
import java.util.List;
import com.ruoyi.system.domain.LoadThreshold;

/**
 * 负荷阈值基准Mapper接口
 * 
 * @author ruoyi
 * @date 2025-05-27
 */
public interface LoadThresholdMapper 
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
     * 删除负荷阈值基准
     * 
     * @param time 负荷阈值基准主键
     * @return 结果
     */
    public int deleteLoadThresholdByTime(Date time);

    /**
     * 批量删除负荷阈值基准
     * 
     * @param times 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteLoadThresholdByTimes(Date[] times);
}
