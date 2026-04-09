package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TrueLoad;

/**
 * 实际数据Service接口
 *
 * @author ruoyi
 * @date 2025-05-17
 */
public interface ITrueLoadService
{
    /**
     * 查询实际数据
     *
     * @param id 实际数据主键
     * @return 实际数据
     */
    public TrueLoad selectTrueLoadById(Long id);

    /**
     * 查询实际数据列表
     *
     * @param trueLoad 实际数据
     * @return 实际数据集合
     */
    public List<TrueLoad> selectTrueLoadList(TrueLoad trueLoad);


    /**
     * 查询实际数据列表
     *
     * @param trueLoad 实际数据
     * @return 实际数据集合
     */
    public List<TrueLoad> selectTrueLoadDetailList(TrueLoad trueLoad);


    /**
     * 新增实际数据
     *
     * @param trueLoad 实际数据
     * @return 结果
     */
    public int insertTrueLoad(TrueLoad trueLoad);

    /**
     * 修改实际数据
     *
     * @param trueLoad 实际数据
     * @return 结果
     */
    public int updateTrueLoad(TrueLoad trueLoad);

    /**
     * 批量删除实际数据
     *
     * @param ids 需要删除的实际数据主键集合
     * @return 结果
     */
    public int deleteTrueLoadByIds(Long[] ids);

    /**
     * 删除实际数据信息
     *
     * @param id 实际数据主键
     * @return 结果
     */
    public int deleteTrueLoadById(Long id);
}
