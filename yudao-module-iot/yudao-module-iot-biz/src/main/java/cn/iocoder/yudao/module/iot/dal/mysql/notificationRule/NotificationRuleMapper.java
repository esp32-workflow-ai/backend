package cn.iocoder.yudao.module.iot.dal.mysql.notificationRule;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.iot.dal.dataobject.notificationRule.NotificationRuleDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.iot.controller.admin.notificationRule.vo.*;

/**
 * 消息转发规则 Mapper
 *
 * @author penguin
 */
@Mapper
public interface NotificationRuleMapper extends BaseMapperX<NotificationRuleDO> {

    default PageResult<NotificationRuleDO> selectPage(NotificationRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<NotificationRuleDO>()
                .eqIfPresent(NotificationRuleDO::getUserId, reqVO.getUserId())
                .likeIfPresent(NotificationRuleDO::getName, reqVO.getName())
                .eqIfPresent(NotificationRuleDO::getStatus, reqVO.getStatus())
                .likeIfPresent(NotificationRuleDO::getAppName, reqVO.getAppName())
                .eqIfPresent(NotificationRuleDO::getKeyword, reqVO.getKeyword())
                .eqIfPresent(NotificationRuleDO::getSender, reqVO.getSender())
                .eqIfPresent(NotificationRuleDO::getActionVibrate, reqVO.getActionVibrate())
                .eqIfPresent(NotificationRuleDO::getActionOledMsg, reqVO.getActionOledMsg())
                .eqIfPresent(NotificationRuleDO::getActionLedColor, reqVO.getActionLedColor())
                .eqIfPresent(NotificationRuleDO::getPriority, reqVO.getPriority())
                .betweenIfPresent(NotificationRuleDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(NotificationRuleDO::getId));
    }

}