package cn.iocoder.yudao.module.system.dal.mysql.iot;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotReminderLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

@Mapper
public interface AppIotReminderLogMapper extends BaseMapperX<AppIotReminderLogDO> {

    default PageResult<AppIotReminderLogDO> selectPage(Long userId, String reminderType,
                                                       LocalDateTime startTime, LocalDateTime endTime,
                                                       Integer pageNo, Integer pageSize) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<AppIotReminderLogDO>()
                .eq(AppIotReminderLogDO::getUserId, userId)
                .eqIfPresent(AppIotReminderLogDO::getReminderType, reminderType)
                .geIfPresent(AppIotReminderLogDO::getTriggeredAt, startTime)
                .leIfPresent(AppIotReminderLogDO::getTriggeredAt, endTime)
                .orderByDesc(AppIotReminderLogDO::getTriggeredAt));
    }

    default long countByUserIdAndDate(Long userId, LocalDateTime start, LocalDateTime end) {
        return selectCount(new LambdaQueryWrapperX<AppIotReminderLogDO>()
                .eq(AppIotReminderLogDO::getUserId, userId)
                .between(AppIotReminderLogDO::getTriggeredAt, start, end));
    }

    default long countByUserIdAndDateAndStatus(Long userId, LocalDateTime start, LocalDateTime end, String status) {
        return selectCount(new LambdaQueryWrapperX<AppIotReminderLogDO>()
                .eq(AppIotReminderLogDO::getUserId, userId)
                .eq(AppIotReminderLogDO::getStatus, status)
                .between(AppIotReminderLogDO::getTriggeredAt, start, end));
    }

    default long countByUserIdAndDateAndType(Long userId, LocalDateTime start, LocalDateTime end, String reminderType) {
        return selectCount(new LambdaQueryWrapperX<AppIotReminderLogDO>()
                .eq(AppIotReminderLogDO::getUserId, userId)
                .eq(AppIotReminderLogDO::getReminderType, reminderType)
                .between(AppIotReminderLogDO::getTriggeredAt, start, end));
    }

    default AppIotReminderLogDO selectLatestTriggeredByRule(Long userId, Long reminderId, String deviceId) {
        return selectOne(new LambdaQueryWrapperX<AppIotReminderLogDO>()
                .eq(AppIotReminderLogDO::getUserId, userId)
                .eq(AppIotReminderLogDO::getReminderId, reminderId)
                .eq(AppIotReminderLogDO::getDeviceId, deviceId)
                .eq(AppIotReminderLogDO::getStatus, "triggered")
                .orderByDesc(AppIotReminderLogDO::getTriggeredAt)
                .last("LIMIT 1"));
    }

    default AppIotReminderLogDO selectLatestTriggeredByType(Long userId, String deviceId, String reminderType) {
        return selectOne(new LambdaQueryWrapperX<AppIotReminderLogDO>()
                .eq(AppIotReminderLogDO::getUserId, userId)
                .eq(AppIotReminderLogDO::getDeviceId, deviceId)
                .eq(AppIotReminderLogDO::getReminderType, reminderType)
                .eq(AppIotReminderLogDO::getStatus, "triggered")
                .orderByDesc(AppIotReminderLogDO::getTriggeredAt)
                .last("LIMIT 1"));
    }

}
