package com.ruoyi.quartz.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.system.mapper.PredictedLoadMapper;

@Component("predictedLoadTask")
public class PredictedLoadTask {

    @Autowired
    private PredictedLoadMapper predictedLoadMapper;

    public void invalidateOldData() {
        int updatedRows = predictedLoadMapper.invalidateOldRecords();
        System.out.println("已将 " + updatedRows + " 条历史预测记录标记为无效。");
    }
}
