package cn.iocoder.yudao.module.iot.service.terminalStats;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.iot.controller.admin.terminalStats.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.terminalStats.TerminalStatsDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.iot.dal.mysql.terminalStats.TerminalStatsMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.*;

/**
 * 终端统计 Service 实现类
 *
 * @author penguin
 */
@Service
@Validated
public class TerminalStatsServiceImpl implements TerminalStatsService {

    @Resource
    private TerminalStatsMapper terminalStatsMapper;

    @Override
    public Long createTerminalStats(TerminalStatsSaveReqVO createReqVO) {
        // 插入
        TerminalStatsDO terminalStats = BeanUtils.toBean(createReqVO, TerminalStatsDO.class);
        terminalStatsMapper.insert(terminalStats);

        // 返回
        return terminalStats.getId();
    }

    @Override
    public void updateTerminalStats(TerminalStatsSaveReqVO updateReqVO) {
        // 校验存在
        validateTerminalStatsExists(updateReqVO.getId());
        // 更新
        TerminalStatsDO updateObj = BeanUtils.toBean(updateReqVO, TerminalStatsDO.class);
        terminalStatsMapper.updateById(updateObj);
    }

    @Override
    public void deleteTerminalStats(Long id) {
        // 校验存在
        validateTerminalStatsExists(id);
        // 删除
        terminalStatsMapper.deleteById(id);
    }

    @Override
        public void deleteTerminalStatsListByIds(List<Long> ids) {
        // 删除
        terminalStatsMapper.deleteByIds(ids);
        }


    private void validateTerminalStatsExists(Long id) {
        if (terminalStatsMapper.selectById(id) == null) {
            throw exception(TERMINAL_STATS_NOT_EXISTS);
        }
    }

    @Override
    public TerminalStatsDO getTerminalStats(Long id) {
        return terminalStatsMapper.selectById(id);
    }

    @Override
    public PageResult<TerminalStatsDO> getTerminalStatsPage(TerminalStatsPageReqVO pageReqVO) {
        return terminalStatsMapper.selectPage(pageReqVO);
    }

}