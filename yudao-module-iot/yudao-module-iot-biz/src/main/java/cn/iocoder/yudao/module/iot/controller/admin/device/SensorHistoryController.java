package cn.iocoder.yudao.module.iot.controller.admin.device;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.iot.dal.dataobject.device.IotDeviceDO;
import cn.iocoder.yudao.module.iot.dal.timescaledb.IotDevicePropertyMapper;
import cn.iocoder.yudao.module.iot.service.device.IotDeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户端 - 传感器历史数据")
@RestController
@RequestMapping("/iot/sensor")
@Validated
public class SensorHistoryController {

    private static final DateTimeFormatter PARAM_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter OUT_FMT   = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private IotDeviceService deviceService;

    @Resource
    private IotDevicePropertyMapper devicePropertyMapper;

    @GetMapping("/history")
    @Operation(summary = "获取传感器历史数据")
    public CommonResult<List<Map<String, Object>>> getSensorHistory(
            @RequestParam String deviceId,
            @RequestParam String startTime,
            @RequestParam String endTime) {

        // 1. 解析 "productKey.deviceName" 格式，换取数值型 device.id
        IotDeviceDO device = resolveDevice(deviceId);
        if (device == null) {
            return success(Collections.emptyList());
        }

        // 2. 把时间字符串转成 epoch 毫秒（URL 里的 + 号被 decode 成空格，无需额外处理）
        LocalDateTime startDt = LocalDateTime.parse(startTime.replace("+", " "), PARAM_FMT);
        LocalDateTime endDt   = LocalDateTime.parse(endTime.replace("+", " "), PARAM_FMT);
        long startMs = LocalDateTimeUtil.toEpochMilli(startDt);
        long endMs   = LocalDateTimeUtil.toEpochMilli(endDt);

        // 3. 查 Timescale
        List<Map<String, Object>> rows;
        try {
            rows = devicePropertyMapper.selectSensorHistory(device.getProductId(), device.getId(), startMs, endMs);
        } catch (Exception e) {
            // 表不存在（设备从未上报）时静默返回空列表
            return success(Collections.emptyList());
        }

        // 4. 组装前端期望的 SensorRecord 结构
        List<Map<String, Object>> result = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            Map<String, Object> rec = new LinkedHashMap<>();
            rec.put("id", i + 1);
            rec.put("deviceId", deviceId);
            rec.put("temperature", toDouble(row.get("temperature")));
            rec.put("humidity",    toDouble(row.get("humidity")));
            rec.put("lightLevel",  toInt(row.get("light_level")));
            rec.put("recordTime",  formatTs(row.get("record_time")));
            result.add(rec);
        }
        return success(result);
    }

    private IotDeviceDO resolveDevice(String configDeviceId) {
        if (StrUtil.isBlank(configDeviceId)) return null;
        String[] parts = configDeviceId.split("\\.", 2);
        if (parts.length != 2) return null;
        try {
            return deviceService.getDeviceFromCache(parts[0], parts[1]);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Double toDouble(Object v) {
        if (v == null) return 0D;
        return ((Number) v).doubleValue();
    }

    private static Integer toInt(Object v) {
        if (v == null) return 0;
        return ((Number) v).intValue();
    }

    private static String formatTs(Object tsObj) {
        if (tsObj == null) return "";
        if (tsObj instanceof Timestamp) {
            return LocalDateTime.ofInstant(((Timestamp) tsObj).toInstant(), ZoneId.systemDefault())
                    .format(OUT_FMT);
        }
        if (tsObj instanceof Long) {
            return LocalDateTime.ofInstant(Instant.ofEpochMilli((Long) tsObj), ZoneId.systemDefault())
                    .format(OUT_FMT);
        }
        return tsObj.toString();
    }
}
