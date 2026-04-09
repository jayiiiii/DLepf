package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 【请填写功能名称】对象 true_load
 *
 * @author ruoyi
 * @date 2025-05-17
 */
public class TrueLoad extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 时间 */
    @Excel(name = "日期")
    private Date time;



    /** 负荷数据 */
    @Excel(name = "负荷数据")
    private BigDecimal trueLoad;
    @Excel(name = "最高温")
    private Double maxtem;
    @Excel(name = "最低温")
    private Double mintem;
    @Excel(name = "平均温度")
    private Double avgtem;
    @Excel(name = "湿度")
    private Double humidity;
    @Excel(name = "降雨量")
    private Double rain;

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

    public void setTrueLoad(BigDecimal trueLoad)
    {
        this.trueLoad = trueLoad;
    }

    public BigDecimal getTrueLoad()
    {
        return trueLoad;
    }

    public Double getMaxtem() {
        return maxtem;
    }

    public void setMaxtem(Double maxtem) {
        this.maxtem = maxtem;
    }

    public Double getMintem() {
        return mintem;
    }

    public void setMintem(Double mintem) {
        this.mintem = mintem;
    }

    public Double getAvgtem() {
        return avgtem;
    }

    public void setAvgtem(Double avgtem) {
        this.avgtem = avgtem;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public Double getRain() {
        return rain;
    }

    public void setRain(Double rain) {
        this.rain = rain;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("time", getTime())
                .append("trueLoad", getTrueLoad())
                .toString();
    }
}
