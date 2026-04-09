package com.ruoyi.system.mapper;

import java.util.Date;
import java.util.List;
import com.ruoyi.system.domain.PredictedLoad;

/**
 * predicted_loadMapper接口
 * 
 * @author ruoyi
 * @date 2025-05-15
 */
public interface PredictedLoadMapper 
{
    /**
     * 查询predicted_load
     * 
     * @param time predicted_load主键
     * @return predicted_load
     */
    public PredictedLoad selectPredictedLoadByTime(Date time);

    /**
     * 查询predicted_load列表
     * 
     * @param predictedLoad predicted_load
     * @return predicted_load集合
     */
    public List<PredictedLoad> selectPredictedLoadList(PredictedLoad predictedLoad);

    /**
     * 新增predicted_load
     * 
     * @param predictedLoad predicted_load
     * @return 结果
     */
    public int insertPredictedLoad(PredictedLoad predictedLoad);

    /**
     * 修改predicted_load
     * 
     * @param predictedLoad predicted_load
     * @return 结果
     */
    public int updatePredictedLoad(PredictedLoad predictedLoad);

    /**
     * 删除predicted_load
     * 
     * @param time predicted_load主键
     * @return 结果
     */
    public int deletePredictedLoadByTime(Date time);

    /**
     * 批量删除predicted_load
     * 
     * @param times 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePredictedLoadByTimes(Date[] times);

    /**
     * 定时任务
     */
    public int invalidateOldRecords();


}
