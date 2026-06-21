package cn.iocoder.yudao.module.iot.controller.admin.device;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.iot.controller.admin.device.vo.user.UserDeviceCommandReqVO;
import cn.iocoder.yudao.module.iot.controller.admin.device.vo.user.UserDeviceRespVO;
import cn.iocoder.yudao.module.iot.controller.admin.device.vo.user.UserDeviceStatusRespVO;
import cn.iocoder.yudao.module.iot.controller.admin.device.vo.user.UserDeviceUpdateReqVO;
import cn.iocoder.yudao.module.iot.core.enums.device.IotDeviceStateEnum;
import cn.iocoder.yudao.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.yudao.module.iot.dal.dataobject.device.IotDevicePropertyDO;
import cn.iocoder.yudao.module.iot.dal.dataobject.deviceConfig.DeviceConfigDO;
import cn.iocoder.yudao.module.iot.dal.mysql.deviceConfig.DeviceConfigMapper;
import cn.iocoder.yudao.module.iot.service.device.IotDeviceService;
import cn.iocoder.yudao.module.iot.service.device.property.IotDevicePropertyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.DEVICE_CONFIG_NOT_EXISTS;

@Tag(name = "用户端 - 授权设备")
@RestController
@RequestMapping("/iot/device")
@Validated
public class UserDeviceController {

    @Resource
    private DeviceConfigMapper deviceConfigMapper;

    @Resource
    private IotDeviceService deviceService;

    @Resource
    private IotDevicePropertyService devicePropertyService;

    @GetMapping("/my/list")
    @Operation(summary = "获得当前用户已授权设备")
    public CommonResult<List<UserDeviceRespVO>> getMyDeviceList() {
        List<DeviceConfigDO> configs = deviceConfigMapper.selectListByUserId(getLoginUserId());
        return success(configs.stream().map(this::toRespVO).collect(Collectors.toList()));
    }

    @PutMapping("/my/update")
    @Operation(summary = "更新当前用户已授权设备显示信息")
    public CommonResult<Boolean> updateMyDevice(@Valid @RequestBody UserDeviceUpdateReqVO reqVO) {
        DeviceConfigDO config = validateMyDevice(reqVO.getDeviceId());
        deviceConfigMapper.updateById(new DeviceConfigDO()
                .setId(config.getId())
                .setName(reqVO.getDeviceName()));
        return success(true);
    }

    @GetMapping("/status")
    @Operation(summary = "获得当前用户已授权设备状态")
    public CommonResult<UserDeviceStatusRespVO> getDeviceStatus(@RequestParam(value = "deviceId", required = false) String deviceId) {
        DeviceConfigDO config = deviceId == null || deviceId.isBlank()
                ? deviceConfigMapper.selectListByUserId(getLoginUserId()).stream().findFirst().orElse(null)
                : validateMyDevice(deviceId);
        if (config == null) {
            return success(null);
        }

        UserDeviceStatusRespVO respVO = new UserDeviceStatusRespVO();
        respVO.setDeviceId(config.getDeviceId());

        // 从 IotDevice 缓存读取真实在线状态，并获取设备数值 id 用于查 Redis 属性
        IotDeviceDO iotDevice = resolveIotDevice(config.getDeviceId());
        respVO.setOnline(iotDevice != null && IotDeviceStateEnum.ONLINE.getState().equals(iotDevice.getState()));

        // 从 Redis 读最新属性值（ESP32 每次上报都会更新）
        if (iotDevice != null) {
            Map<String, IotDevicePropertyDO> props = devicePropertyService.getLatestDeviceProperties(iotDevice.getId());
            if (props != null) {
                respVO.setTemperature(toDouble(props.get("temperature")));
                respVO.setHumidity(toDouble(props.get("humidity")));
                respVO.setLightLevel(toInt(props.get("lightLevel")));
                respVO.setPirDetected(toBool(props.get("pirDetected")));
                // lastSeen 取最新一条属性的上报时间
                props.values().stream()
                        .filter(p -> p.getUpdateTime() != null)
                        .map(IotDevicePropertyDO::getUpdateTime)
                        .max(LocalDateTime::compareTo)
                        .ifPresent(respVO::setLastSeen);
            }
        }

        // 兜底默认值
        if (respVO.getTemperature() == null) respVO.setTemperature(0D);
        if (respVO.getHumidity() == null) respVO.setHumidity(0D);
        if (respVO.getLightLevel() == null) respVO.setLightLevel(0);
        if (respVO.getPirDetected() == null) respVO.setPirDetected(false);
        if (respVO.getLastSeen() == null) respVO.setLastSeen(config.getLastHeartbeatTime());

        return success(respVO);
    }

    @PostMapping("/command")
    @Operation(summary = "向当前用户已授权设备发送命令")
    public CommonResult<Boolean> sendCommand(@Valid @RequestBody UserDeviceCommandReqVO reqVO) {
        validateMyDevice(reqVO.getDeviceId());
        // 已在这里完成用户-设备授权校验。实际 MQTT/HTTP 下发可在此处接入设备下行服务。
        return success(true);
    }

    private DeviceConfigDO validateMyDevice(String deviceId) {
        DeviceConfigDO config = deviceConfigMapper.selectByUserIdAndDeviceId(getLoginUserId(), deviceId);
        if (config == null) {
            throw exception(DEVICE_CONFIG_NOT_EXISTS);
        }
        return config;
    }

    private UserDeviceRespVO toRespVO(DeviceConfigDO config) {
        UserDeviceRespVO respVO = new UserDeviceRespVO();
        respVO.setId(config.getId());
        respVO.setDeviceId(config.getDeviceId());
        respVO.setDeviceName(config.getName());
        IotDeviceDO iotDevice = resolveIotDevice(config.getDeviceId());
        respVO.setOnline(iotDevice != null && IotDeviceStateEnum.ONLINE.getState().equals(iotDevice.getState()));
        respVO.setLastSeen(config.getLastHeartbeatTime());
        return respVO;
    }

    /** 从 "productKey.deviceName" 格式的 deviceId 解析出 IotDeviceDO，失败返回 null */
    private IotDeviceDO resolveIotDevice(String configDeviceId) {
        if (StrUtil.isBlank(configDeviceId)) return null;
        String[] parts = configDeviceId.split("\\.", 2);
        if (parts.length != 2) return null;
        try {
            return deviceService.getDeviceFromCache(parts[0], parts[1]);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Double toDouble(IotDevicePropertyDO prop) {
        if (prop == null || prop.getValue() == null) return null;
        return ((Number) prop.getValue()).doubleValue();
    }

    private static Integer toInt(IotDevicePropertyDO prop) {
        if (prop == null || prop.getValue() == null) return null;
        return ((Number) prop.getValue()).intValue();
    }

    private static Boolean toBool(IotDevicePropertyDO prop) {
        if (prop == null || prop.getValue() == null) return null;
        Object v = prop.getValue();
        if (v instanceof Boolean) return (Boolean) v;
        return ((Number) v).intValue() != 0;
    }

}
