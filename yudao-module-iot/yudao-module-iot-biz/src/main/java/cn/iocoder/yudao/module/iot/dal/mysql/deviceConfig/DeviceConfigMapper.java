package cn.iocoder.yudao.module.iot.dal.mysql.deviceConfig;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.iot.dal.dataobject.deviceConfig.DeviceConfigDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.iot.controller.admin.deviceConfig.vo.*;

/**
 * 设备配置 Mapper
 *
 * @author penguin
 */
@Mapper
public interface DeviceConfigMapper extends BaseMapperX<DeviceConfigDO> {

    default PageResult<DeviceConfigDO> selectPage(DeviceConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DeviceConfigDO>()
                .eqIfPresent(DeviceConfigDO::getDeviceId, reqVO.getDeviceId())
                .eqIfPresent(DeviceConfigDO::getUserId, reqVO.getUserId())
                .likeIfPresent(DeviceConfigDO::getName, reqVO.getName())
                .eqIfPresent(DeviceConfigDO::getFirmwareVersion, reqVO.getFirmwareVersion())
                .eqIfPresent(DeviceConfigDO::getSittingAlertMin, reqVO.getSittingAlertMin())
                .eqIfPresent(DeviceConfigDO::getSittingResetMin, reqVO.getSittingResetMin())
                .eqIfPresent(DeviceConfigDO::getOledBrightness, reqVO.getOledBrightness())
                .eqIfPresent(DeviceConfigDO::getPollingIntervalMs, reqVO.getPollingIntervalMs())
                .likeIfPresent(DeviceConfigDO::getSittingConfigJson, reqVO.getSittingConfigJson())
                .eqIfPresent(DeviceConfigDO::getVibrateLevel, reqVO.getVibrateLevel())
                .eqIfPresent(DeviceConfigDO::getLightAutoOled, reqVO.getLightAutoOled())
                .eqIfPresent(DeviceConfigDO::getOnlineStatus, reqVO.getOnlineStatus())
                .betweenIfPresent(DeviceConfigDO::getLastHeartbeatTime, reqVO.getLastHeartbeatTime())
                .betweenIfPresent(DeviceConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DeviceConfigDO::getId));
    }

    default List<DeviceConfigDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<DeviceConfigDO>()
                .eq(DeviceConfigDO::getUserId, userId)
                .orderByDesc(DeviceConfigDO::getId));
    }

    default DeviceConfigDO selectByUserIdAndDeviceId(Long userId, String deviceId) {
        return selectOne(new LambdaQueryWrapperX<DeviceConfigDO>()
                .eq(DeviceConfigDO::getUserId, userId)
                .eq(DeviceConfigDO::getDeviceId, deviceId));
    }

}
