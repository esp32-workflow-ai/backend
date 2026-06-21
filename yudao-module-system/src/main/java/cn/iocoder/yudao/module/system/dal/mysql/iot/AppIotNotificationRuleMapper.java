package cn.iocoder.yudao.module.system.dal.mysql.iot;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotNotificationRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AppIotNotificationRuleMapper extends BaseMapperX<AppIotNotificationRuleDO> {

    default List<AppIotNotificationRuleDO> selectByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<AppIotNotificationRuleDO>()
                .eq(AppIotNotificationRuleDO::getUserId, userId)
                .orderByDesc(AppIotNotificationRuleDO::getCreateTime));
    }

    default List<AppIotNotificationRuleDO> selectActiveByDeviceId(String deviceId) {
        return selectList(new LambdaQueryWrapperX<AppIotNotificationRuleDO>()
                .eq(AppIotNotificationRuleDO::getDeviceId, deviceId)
                .eq(AppIotNotificationRuleDO::getStatus, 1)
                .orderByAsc(AppIotNotificationRuleDO::getPriority)
                .orderByAsc(AppIotNotificationRuleDO::getId));
    }

    default long countActiveByUserId(Long userId) {
        return selectCount(new LambdaQueryWrapperX<AppIotNotificationRuleDO>()
                .eq(AppIotNotificationRuleDO::getUserId, userId)
                .eq(AppIotNotificationRuleDO::getStatus, 1));
    }

}
