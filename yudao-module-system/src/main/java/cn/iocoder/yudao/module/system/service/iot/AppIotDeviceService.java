package cn.iocoder.yudao.module.system.service.iot;

import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;

public interface AppIotDeviceService {

    AppIotDeviceDO getMyDevice(Long userId);

    Long bindDevice(Long userId, String deviceSn, String deviceName);

    void updateDevice(Long userId, Long id, String deviceName, String remark);

    void updateDeviceSettings(Long userId, Long id, Integer oledBrightness, Integer pollingIntervalMs,
                              Boolean dndEnabled, String dndStartTime, String dndEndTime,
                              String sittingConfigJson);

    void unbindDevice(Long userId, Long id);

    void reportHeartbeat(String deviceSn, String ipAddress, String firmwareVersion);

    void sendCommand(Long userId, String commandType, String payload);

    /** 通过设备序列号（deviceSn）查找设备，供设备端无需登录的接口使用 */
    AppIotDeviceDO getDeviceByDeviceSn(String deviceSn);

    /**
     * 根据 penguin_iot_device_config.device_id（productKey.deviceName 格式）
     * 查询 iot_device 表，返回数值 id、product_id 和在线状态。
     */
    AppIotDeviceServiceImpl.IotDeviceInfo getIotDeviceInfo(String configDeviceId);

}
