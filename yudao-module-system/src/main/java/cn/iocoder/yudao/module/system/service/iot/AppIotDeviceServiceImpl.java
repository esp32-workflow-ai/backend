package cn.iocoder.yudao.module.system.service.iot;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.iot.core.mq.message.IotDeviceMessage;
import cn.iocoder.yudao.module.iot.core.mq.producer.IotDeviceMessageProducer;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotDeviceMapper;
import lombok.Data;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.invalidParamException;

@Service
public class AppIotDeviceServiceImpl implements AppIotDeviceService {

    private static final String SERVICE_INVOKE_METHOD = "thing.service.invoke";
    private static final String DEVICE_SERVER_ID_REDIS_KEY = "iot:device_server_id";

    @Resource
    private AppIotDeviceMapper deviceMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IotDeviceMessageProducer deviceMessageProducer;

    @Override
    public AppIotDeviceDO getMyDevice(Long userId) {
        AppIotDeviceDO device = deviceMapper.selectByUserId(userId);
        if (device != null && device.getDeviceId() != null) {
            IotDeviceInfo info = queryIotDevice(device.getDeviceId());
            if (info != null) {
                // state: 0=未激活 1=在线 2=离线
                device.setOnlineStatus(info.getState() == 1 ? 1 : 0);
            }
        }
        return device;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long bindDevice(Long userId, String deviceId, String name) {
        parseConfigDeviceId(deviceId);
        IotDeviceInfo info = queryIotDevice(deviceId);
        if (info == null) {
            throw invalidParamException("设备不存在或未注册到 IoT 平台");
        }
        AppIotDeviceDO existing = deviceMapper.selectByDeviceId(deviceId);
        if (existing != null) {
            throw invalidParamException("该设备已被绑定");
        }
        AppIotDeviceDO device = new AppIotDeviceDO();
        device.setUserId(userId);
        device.setDeviceId(deviceId);
        device.setName(name != null ? name : "我的设备");
        device.setOnlineStatus(0);
        device.setSittingAlertMin(45);
        device.setSittingResetMin(5);
        device.setOledBrightness(180);
        device.setPollingIntervalMs(5000);
        device.setDndEnabled(false);
        device.setDndStartTime("23:00");
        device.setDndEndTime("08:00");
        device.setVibrateLevel(2);
        device.setLightAutoOled(1);
        deviceMapper.insert(device);
        return device.getId();
    }

    @Override
    public void updateDevice(Long userId, Long id, String name, String remark) {
        AppIotDeviceDO device = getOwnedDevice(userId, id);
        device.setName(name);
        if (remark != null) device.setRemark(remark);
        deviceMapper.updateById(device);
    }

    @Override
    public void updateDeviceSettings(Long userId, Long id, Integer oledBrightness, Integer pollingIntervalMs,
                                     Boolean dndEnabled, String dndStartTime, String dndEndTime,
                                     String sittingConfigJson) {
        AppIotDeviceDO device = getOwnedDevice(userId, id);
        if (oledBrightness != null) {
            device.setOledBrightness(Math.max(0, Math.min(255, oledBrightness)));
        }
        if (pollingIntervalMs != null) {
            device.setPollingIntervalMs(normalizePollingIntervalMs(pollingIntervalMs));
        }
        if (dndEnabled != null) {
            device.setDndEnabled(dndEnabled);
        }
        if (hasText(dndStartTime)) {
            device.setDndStartTime(normalizeTimeHHmm(dndStartTime, "23:00"));
        }
        if (hasText(dndEndTime)) {
            device.setDndEndTime(normalizeTimeHHmm(dndEndTime, "08:00"));
        }
        if (sittingConfigJson != null) {
            device.setSittingConfigJson(normalizeSittingConfigJson(sittingConfigJson));
        }
        deviceMapper.updateById(device);
    }

    @Override
    public void unbindDevice(Long userId, Long id) {
        getOwnedDevice(userId, id);
        deviceMapper.deleteById(id);
    }

    @Override
    public void reportHeartbeat(String deviceId, String ipAddress, String firmwareVersion) {
        AppIotDeviceDO device = deviceMapper.selectByDeviceId(deviceId);
        if (device == null) {
            return;
        }
        device.setLastHeartbeatTime(LocalDateTime.now());
        if (firmwareVersion != null) device.setFirmwareVersion(firmwareVersion);
        if (ipAddress != null) device.setIpAddress(ipAddress);
        deviceMapper.updateById(device);

        // 同步更新 iot_device 在线状态
        IotDeviceInfo info = queryIotDevice(deviceId);
        if (info != null) {
            jdbcTemplate.update(
                    "UPDATE iot_device SET state=1, online_time=NOW(), update_time=NOW() WHERE id=? AND deleted=0",
                    info.getId());
        }
    }

    @Override
    public void sendCommand(Long userId, String commandType, String payload) {
        AppIotDeviceDO device = deviceMapper.selectByUserId(userId);
        if (device == null || !hasText(device.getDeviceId())) {
            throw invalidParamException("请先绑定设备");
        }

        parseConfigDeviceId(device.getDeviceId());
        IotDeviceInfo info = queryIotDevice(device.getDeviceId());
        if (info == null) {
            throw invalidParamException("设备不存在或未注册到 IoT 平台");
        }
        String serverId = getDeviceServerId(info.getId());
        if (!hasText(serverId)) {
            throw invalidParamException("设备未连接到 MQTT 网关，无法下发指令");
        }

        Map<String, Object> inputParams = parsePayload(payload);
        String identifier = normalizeCommandIdentifier(commandType, inputParams);
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("identifier", identifier);
        params.put("inputParams", inputParams);

        IotDeviceMessage message = IotDeviceMessage.requestOf(
                info.getId(), info.getTenantId(), serverId, SERVICE_INVOKE_METHOD, params);
        deviceMessageProducer.sendDeviceMessageToGateway(serverId, message);
    }

    @Override
    public AppIotDeviceDO getDeviceByDeviceSn(String deviceSn) {
        return deviceMapper.selectByDeviceId(deviceSn);
    }

    @Override
    public IotDeviceInfo getIotDeviceInfo(String configDeviceId) {
        return queryIotDevice(configDeviceId);
    }

    // ========== 内部方法 ==========

    /**
     * 通过 penguin_iot_device_config.device_id（格式：productKey.deviceName）
     * 查询 iot_device 表，获取数值 id、product_id 和 state。
     */
    private IotDeviceInfo queryIotDevice(String configDeviceId) {
        if (configDeviceId == null) return null;
        String[] parts = configDeviceId.split("\\.", 2);
        if (parts.length != 2 || !hasText(parts[0]) || !hasText(parts[1])) return null;
        String productKey = parts[0];
        String deviceName = parts[1];
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, product_id, tenant_id, state FROM iot_device " +
                "WHERE product_key = ? AND device_name = ? AND deleted = 0 LIMIT 1",
                productKey, deviceName);
        if (rows.isEmpty()) return null;
        Map<String, Object> row = rows.get(0);
        IotDeviceInfo info = new IotDeviceInfo();
        info.setId(((Number) row.get("id")).longValue());
        info.setProductId(((Number) row.get("product_id")).longValue());
        Object tenantIdVal = row.get("tenant_id");
        if (tenantIdVal instanceof Number) {
            info.setTenantId(((Number) tenantIdVal).longValue());
        }
        Object stateVal = row.get("state");
        info.setState(stateVal instanceof Number ? ((Number) stateVal).intValue() : 0);
        return info;
    }

    private String[] parseConfigDeviceId(String configDeviceId) {
        if (!hasText(configDeviceId)) {
            throw invalidParamException("设备标识为空");
        }
        String[] parts = configDeviceId.split("\\.", 2);
        if (parts.length != 2 || !hasText(parts[0]) || !hasText(parts[1])) {
            throw invalidParamException("设备标识格式错误，应为 productKey.deviceName");
        }
        return parts;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parsePayload(String payload) {
        if (!hasText(payload)) {
            return new LinkedHashMap<>();
        }
        Map<String, Object> map = JsonUtils.parseObject(payload, Map.class);
        return map == null ? new LinkedHashMap<>() : new LinkedHashMap<>(map);
    }

    private String normalizeCommandIdentifier(String commandType, Map<String, Object> inputParams) {
        if (!hasText(commandType)) {
            throw invalidParamException("指令类型不能为空");
        }
        switch (commandType) {
            case "vibrate":
                return "vibrate";
            case "led_blink_test":
                return "led_blink_test";
            case "sitting_alert_test":
                return "sitting_alert_test";
            case "oled_clear":
                return "oled_clear";
            case "restart":
                return "restart";
            case "oled_msg":
            case "oled_display":
                return "oled_display";
            case "led_color":
            case "led_off":
                return commandType;
            default:
                throw invalidParamException("不支持的设备指令：{}", commandType);
        }
    }

    private String getDeviceServerId(Long deviceId) {
        Object value = stringRedisTemplate.opsForHash().get(DEVICE_SERVER_ID_REDIS_KEY, String.valueOf(deviceId));
        return value instanceof String ? (String) value : null;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    @SuppressWarnings("unchecked")
    private String normalizeSittingConfigJson(String value) {
        if (!hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > 8192) {
            throw invalidParamException("久坐配置过大");
        }
        Map<String, Object> config;
        try {
            config = JsonUtils.parseObject(trimmed, Map.class);
        } catch (Exception ex) {
            throw invalidParamException("久坐配置 JSON 格式错误");
        }
        if (config == null) {
            throw invalidParamException("久坐配置 JSON 格式错误");
        }
        return JsonUtils.toJsonString(config);
    }

    private AppIotDeviceDO getOwnedDevice(Long userId, Long id) {
        AppIotDeviceDO device = deviceMapper.selectById(id);
        if (device == null || !device.getUserId().equals(userId)) {
            throw invalidParamException("设备不存在或无权操作");
        }
        return device;
    }

    private int normalizePollingIntervalMs(Integer value) {
        if (value == null) {
            return 5000;
        }
        return Math.max(1000, Math.min(300000, value));
    }

    private String normalizeTimeHHmm(String value, String defaultValue) {
        if (!hasText(value) || !value.matches("^\\d{1,2}:\\d{2}$")) {
            return defaultValue;
        }
        String[] parts = value.split(":", 2);
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            return defaultValue;
        }
        return String.format("%02d:%02d", hour, minute);
    }

    @Data
    public static class IotDeviceInfo {
        /** iot_device.id（TimescaleDB 超表中的 device_id）*/
        private Long id;
        /** iot_device.product_id（对应 product_property_{productId} 表）*/
        private Long productId;
        /** 租户编号 */
        private Long tenantId;
        /** 0=未激活 1=在线 2=离线 */
        private int state;
    }

}
