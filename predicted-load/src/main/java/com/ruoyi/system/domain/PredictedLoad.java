package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * predicted_load对象 predicted_load
 * 
 * @author ruoyi
 * @date 2025-05-15
 */
public class PredictedLoad extends BaseEntity
{
    private static final long serialVersionUID = 1L;
    /** ID */
    private Long id;

    /** 时间 */
    @Excel(name = "时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date time;


    /** 时间粒度：15min / 1h / 24h */
    private String granularity;



    public String getGranularity() {
        return granularity;
    }

    public void setGranularity(String granularity) {
        this.granularity = granularity;
    }


    /** 预测的负荷数据 */
    @Excel(name = "预测的负荷数据")
    private Double predictedLoad;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setTime(Date time)
    {
        this.time = time;
    }

    public Date getTime() 
    {
        return time;
    }

    public void setPredictedLoad(Double predictedLoad)
    {
        this.predictedLoad = predictedLoad;
    }

    public Double getPredictedLoad()
    {
        return predictedLoad;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("time", getTime())
            .append("predictedLoad", getPredictedLoad())
            .toString();
    }

    // 预测负荷最小值
    private Double beginPredictedLoad;

    // 预测负荷最大值
    private Double endPredictedLoad;

    // Getter 和 Setter 方法
    public Double getBeginPredictedLoad() {
        return beginPredictedLoad;
    }

    public void setBeginPredictedLoad(Double beginPredictedLoad) {
        this.beginPredictedLoad = beginPredictedLoad;
    }

    public Double getEndPredictedLoad() {
        return endPredictedLoad;
    }

    public void setEndPredictedLoad(Double endPredictedLoad) {
        this.endPredictedLoad = endPredictedLoad;
    }


}
