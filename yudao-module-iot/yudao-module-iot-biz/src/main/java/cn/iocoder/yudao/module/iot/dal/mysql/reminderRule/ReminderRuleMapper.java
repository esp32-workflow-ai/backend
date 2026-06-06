package cn.iocoder.yudao.module.iot.dal.mysql.reminderRule;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderRule.ReminderRuleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.iot.controller.admin.reminderRule.vo.*;

/**
 * 提醒规则 Mapper
 *
 * @author penguin
 */
@Mapper
public interface ReminderRuleMapper extends BaseMapperX<ReminderRuleDO> {

    default PageResult<ReminderRuleDO> selectPage(ReminderRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ReminderRuleDO>()
                .eqIfPresent(ReminderRuleDO::getUserId, reqVO.getUserId())
                .eqIfPresent(ReminderRuleDO::getDeviceId, reqVO.getDeviceId())
                .likeIfPresent(ReminderRuleDO::getName, reqVO.getName())
                .eqIfPresent(ReminderRuleDO::getType, reqVO.getType())
                .eqIfPresent(ReminderRuleDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ReminderRuleDO::getCronExpr, reqVO.getCronExpr())
                .eqIfPresent(ReminderRuleDO::getLightThresholdLow, reqVO.getLightThresholdLow())
                .eqIfPresent(ReminderRuleDO::getLightThresholdHigh, reqVO.getLightThresholdHigh())
                .eqIfPresent(ReminderRuleDO::getRepeatDays, reqVO.getRepeatDays())
                .betweenIfPresent(ReminderRuleDO::getActiveStartTime, reqVO.getActiveStartTime())
                .betweenIfPresent(ReminderRuleDO::getActiveEndTime, reqVO.getActiveEndTime())
                .eqIfPresent(ReminderRuleDO::getActionVibrate, reqVO.getActionVibrate())
                .eqIfPresent(ReminderRuleDO::getActionVibrateMs, reqVO.getActionVibrateMs())
                .eqIfPresent(ReminderRuleDO::getActionOledMsg, reqVO.getActionOledMsg())
                .eqIfPresent(ReminderRuleDO::getActionLedColor, reqVO.getActionLedColor())
                .eqIfPresent(ReminderRuleDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ReminderRuleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ReminderRuleDO::getId));
    }

}