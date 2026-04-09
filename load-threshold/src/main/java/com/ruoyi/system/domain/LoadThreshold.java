package com.ruoyi.system.domain;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 负荷阈值基准对象 load_threshold
 * 
 * @author ruoyi
 * @date 2025-05-27
 */
public class LoadThreshold extends BaseEntity
{
    private static final long serialVersionUID = 1L;



    /**  */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date time;

    /**  */
    @Excel(name = "阈值")
    private Double threshold;

    /**  */
    @Excel(name = "标准差")
    private Double dataStandard;

    public void setTime(Date time) 
    {
        this.time = time;
    }

    public Date getTime() 
    {
        return time;
    }

    public void setThreshold(Double threshold) 
    {
        this.threshold = threshold;
    }

    public Double getThreshold() 
    {
        return threshold;
    }

    public void setDataStandard(Double dataStandard) 
    {
        this.dataStandard = dataStandard;
    }

    public Double getDataStandard() 
    {
        return dataStandard;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("time", getTime())
            .append("threshold", getThreshold())
            .append("dataStandard", getDataStandard())
            .toString();
    }
}
