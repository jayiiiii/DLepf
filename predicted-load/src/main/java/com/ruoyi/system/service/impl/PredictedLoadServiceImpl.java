package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.ruoyi.common.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.PredictedLoadMapper;
import com.ruoyi.system.domain.PredictedLoad;
import com.ruoyi.system.service.IPredictedLoadService;

/**
 * predicted_loadService业务层处理
 * 
 * @author ruoyi
 * @date 2025-05-15
 */
@Service
public class PredictedLoadServiceImpl implements IPredictedLoadService 
{
    @Autowired
    private PredictedLoadMapper predictedLoadMapper;

    /**
     * 查询predicted_load
     * 
     * @param time predicted_load主键
     * @return predicted_load
     */
    @Override
    public PredictedLoad selectPredictedLoadByTime(Date time)
    {

        return predictedLoadMapper.selectPredictedLoadByTime(time);
    }

    /**
     * 查询predicted_load列表
     * 
     * @param predictedLoad predicted_load
     * @return predicted_load
     */
    @Override
    public List<PredictedLoad> selectPredictedLoadList(PredictedLoad predictedLoad)
    {
   return predictedLoadMapper.selectPredictedLoadList(predictedLoad);
    }

    /**
     * 新增predicted_load
     * 
     * @param predictedLoad predicted_load
     * @return 结果
     */
    @Override
    public int insertPredictedLoad(PredictedLoad predictedLoad)
    {
        return predictedLoadMapper.insertPredictedLoad(predictedLoad);
    }

    /**
     * 修改predicted_load
     * 
     * @param predictedLoad predicted_load
     * @return 结果
     */
    @Override
    public int updatePredictedLoad(PredictedLoad predictedLoad)
    {
        return predictedLoadMapper.updatePredictedLoad(predictedLoad);
    }

    /**
     * 批量删除predicted_load
     * 
     * @param times 需要删除的predicted_load主键
     * @return 结果
     */
    @Override
    public int deletePredictedLoadByTimes(Date[] times)
    {
        return predictedLoadMapper.deletePredictedLoadByTimes(times);
    }

    /**
     * 删除predicted_load信息
     * 
     * @param time predicted_load主键
     * @return 结果
     */
    @Override
    public int deletePredictedLoadByTime(Date time)
    {
        return predictedLoadMapper.deletePredictedLoadByTime(time);
    }
}
