package cn.iocoder.yudao.module.system.dal.mysql.iot;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotTaskRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AppIotTaskRuleMapper extends BaseMapperX<AppIotTaskRuleDO> {

    default List<AppIotTaskRuleDO> selectByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<AppIotTaskRuleDO>()
                .eq(AppIotTaskRuleDO::getUserId, userId)
                .orderByDesc(AppIotTaskRuleDO::getCreateTime));
    }

    default long countActiveByUserId(Long userId) {
        return selectCount(new LambdaQueryWrapperX<AppIotTaskRuleDO>()
                .eq(AppIotTaskRuleDO::getUserId, userId)
                .eq(AppIotTaskRuleDO::getStatus, 1));
    }

    default List<AppIotTaskRuleDO> selectActiveByDeviceId(String deviceId) {
        return selectList(new LambdaQueryWrapperX<AppIotTaskRuleDO>()
                .eq(AppIotTaskRuleDO::getDeviceId, deviceId)
                .eq(AppIotTaskRuleDO::getStatus, 1)
                .orderByAsc(AppIotTaskRuleDO::getId));
    }

}
