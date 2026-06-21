package cn.iocoder.yudao.module.system.dal.mysql.iot;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppIotDeviceMapper extends BaseMapperX<AppIotDeviceDO> {

    default AppIotDeviceDO selectByUserId(Long userId) {
        return selectOne(new LambdaQueryWrapperX<AppIotDeviceDO>()
                .eq(AppIotDeviceDO::getUserId, userId));
    }

    default AppIotDeviceDO selectByDeviceId(String deviceId) {
        return selectOne(new LambdaQueryWrapperX<AppIotDeviceDO>()
                .eq(AppIotDeviceDO::getDeviceId, deviceId));
    }

}
