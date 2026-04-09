package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.TrueLoadMapper;
import com.ruoyi.system.domain.TrueLoad;
import com.ruoyi.system.service.ITrueLoadService;

/**
 * 实际数据Service业务层处理
 *
 * @author ruoyi
 * @date 2025-05-17
 */
@Service
public class TrueLoadServiceImpl implements ITrueLoadService
{
    @Autowired
    private TrueLoadMapper trueLoadMapper;

    /**
     * 查询实际数据
     *
     * @param id 实际数据主键
     * @return 实际数据
     */
    @Override
    public TrueLoad selectTrueLoadById(Long id)
    {
        return trueLoadMapper.selectTrueLoadById(id);
    }

    /**
     * 查询实际数据列表
     *
     * @param trueLoad 实际数据
     * @return 实际数据
     */
    @Override
    public List<TrueLoad> selectTrueLoadList(TrueLoad trueLoad)
    {
        return trueLoadMapper.selectTrueLoadList(trueLoad);
    }
    @Override
    public List<TrueLoad> selectTrueLoadDetailList(TrueLoad trueLoad)
    {
        return trueLoadMapper.selectTrueLoadDetailList(trueLoad);
    }


    /**
     * 新增实际数据
     *
     * @param trueLoad 实际数据
     * @return 结果
     */
    @Override
    public int insertTrueLoad(TrueLoad trueLoad)
    {
        return trueLoadMapper.insertTrueLoad(trueLoad);
    }

    /**
     * 修改实际数据
     *
     * @param trueLoad 实际数据
     * @return 结果
     */
    @Override
    public int updateTrueLoad(TrueLoad trueLoad)
    {
        return trueLoadMapper.updateTrueLoad(trueLoad);
    }

    /**
     * 批量删除实际数据
     *
     * @param ids 需要删除的实际数据主键
     * @return 结果
     */
    @Override
    public int deleteTrueLoadByIds(Long[] ids)
    {
        return trueLoadMapper.deleteTrueLoadByIds(ids);
    }

    /**
     * 删除实际数据信息
     *
     * @param id 实际数据主键
     * @return 结果
     */
    @Override
    public int deleteTrueLoadById(Long id)
    {
        return trueLoadMapper.deleteTrueLoadById(id);
    }
}
