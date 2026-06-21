package cn.iocoder.yudao.module.iot.dal.mysql.terminalStats;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.iot.dal.dataobject.terminalStats.TerminalStatsDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.iot.controller.admin.terminalStats.vo.*;

/**
 * 终端统计 Mapper
 *
 * @author penguin
 */
@Mapper
public interface TerminalStatsMapper extends BaseMapperX<TerminalStatsDO> {

    default PageResult<TerminalStatsDO> selectPage(TerminalStatsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TerminalStatsDO>()
                .eqIfPresent(TerminalStatsDO::getUserId, reqVO.getUserId())
                .eqIfPresent(TerminalStatsDO::getDeviceId, reqVO.getDeviceId())
                .betweenIfPresent(TerminalStatsDO::getStatDate, reqVO.getStatDate())
                .eqIfPresent(TerminalStatsDO::getSittingTotalMin, reqVO.getSittingTotalMin())
                .eqIfPresent(TerminalStatsDO::getSittingCount, reqVO.getSittingCount())
                .eqIfPresent(TerminalStatsDO::getActiveTotalMin, reqVO.getActiveTotalMin())
                .eqIfPresent(TerminalStatsDO::getReminderTotal, reqVO.getReminderTotal())
                .eqIfPresent(TerminalStatsDO::getReminderAcked, reqVO.getReminderAcked())
                .eqIfPresent(TerminalStatsDO::getAvgLight, reqVO.getAvgLight())
                .eqIfPresent(TerminalStatsDO::getMinLight, reqVO.getMinLight())
                .eqIfPresent(TerminalStatsDO::getMaxLight, reqVO.getMaxLight())
                .eqIfPresent(TerminalStatsDO::getOnlineMin, reqVO.getOnlineMin())
                .betweenIfPresent(TerminalStatsDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TerminalStatsDO::getId));
    }

}