package cn.iocoder.yudao.module.iot.dal.mysql.reminderLog;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderLog.ReminderLogDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.iot.controller.admin.reminderLog.vo.*;

/**
 * 提醒日志 Mapper
 *
 * @author penguin
 */
@Mapper
public interface ReminderLogMapper extends BaseMapperX<ReminderLogDO> {

    default PageResult<ReminderLogDO> selectPage(ReminderLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ReminderLogDO>()
                .eqIfPresent(ReminderLogDO::getRuleId, reqVO.getRuleId())
                .eqIfPresent(ReminderLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(ReminderLogDO::getDeviceId, reqVO.getDeviceId())
                .eqIfPresent(ReminderLogDO::getType, reqVO.getType())
                .eqIfPresent(ReminderLogDO::getContent, reqVO.getContent())
                .eqIfPresent(ReminderLogDO::getTriggerAt, reqVO.getTriggerAt())
                .eqIfPresent(ReminderLogDO::getAckAt, reqVO.getAckAt())
                .eqIfPresent(ReminderLogDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(ReminderLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ReminderLogDO::getId));
    }

}