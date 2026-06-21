package cn.iocoder.yudao.module.system.controller.app.iot;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import cn.iocoder.yudao.module.system.service.iot.AppIotDeviceService;
import cn.iocoder.yudao.module.system.service.iot.AppIotDeviceServiceImpl.IotDeviceInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - IoT 传感器数据")
@RestController
@RequestMapping("/iot/terminal/sensor")
@Validated
public class AppIotSensorController {

    private static final Set<String> PROPERTY_TABLE_BASE_COLUMNS = Set.of("ts", "report_time", "device_id");

    @Resource
    private AppIotDeviceService deviceService;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/latest")
    @Operation(summary = "获取最新传感器数据")
    public CommonResult<SensorVO> getLatest() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        IotDeviceInfo info = getIotDeviceInfo(userId);
        if (info == null) return success(null);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * " +
                "FROM product_property_" + info.getProductId() +
                " WHERE device_id = ? ORDER BY ts DESC LIMIT 1",
                info.getId());
        return success(rows.isEmpty() ? null : toVO(rows.get(0)));
    }

    @GetMapping("/history")
    @Operation(summary = "获取传感器历史数据（折线图）")
    @Parameter(name = "range", description = "时间范围: 1h/6h/24h/7d", example = "1h")
    public CommonResult<List<SensorVO>> getHistory(@RequestParam(defaultValue = "1h") String range) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        IotDeviceInfo info = getIotDeviceInfo(userId);
        if (info == null) return success(List.of());
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = switch (range) {
            case "6h" -> end.minusHours(6);
            case "24h" -> end.minusHours(24);
            case "7d" -> end.minusDays(7);
            default -> end.minusHours(1);
        };
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * " +
                "FROM product_property_" + info.getProductId() +
                " WHERE device_id = ? AND ts BETWEEN ? AND ? ORDER BY ts",
                info.getId(), Timestamp.valueOf(start), Timestamp.valueOf(end));
        List<SensorVO> result = new ArrayList<>();
        for (Map<String, Object> row : rows) result.add(toVO(row));
        return success(result);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询传感器记录")
    public CommonResult<PageResult<SensorVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        IotDeviceInfo info = getIotDeviceInfo(userId);
        if (info == null) return success(PageResult.empty());
        int offset = (pageNo - 1) * pageSize;
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM product_property_" + info.getProductId() + " WHERE device_id = ?",
                Long.class, info.getId());
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * " +
                "FROM product_property_" + info.getProductId() +
                " WHERE device_id = ? ORDER BY ts DESC LIMIT ? OFFSET ?",
                info.getId(), pageSize, offset);
        List<SensorVO> list = new ArrayList<>();
        for (Map<String, Object> row : rows) list.add(toVO(row));
        return success(new PageResult<>(list, total != null ? total : 0L));
    }

    @PostMapping("/report")
    @Operation(summary = "设备上报传感器数据（设备端调用，无需登录）")
    public CommonResult<Boolean> reportSensor(@Valid @RequestBody SensorReportVO req) {
        AppIotDeviceDO device = deviceService.getDeviceByDeviceSn(req.getDeviceSn());
        if (device == null) return success(false);
        IotDeviceInfo info = deviceService.getIotDeviceInfo(device.getDeviceId());
        if (info == null) return success(false);
        jdbcTemplate.update(
                "INSERT INTO product_property_" + info.getProductId() +
                " (ts, report_time, device_id, temperature, humidity, light_level, pir_detected, sitting_minutes) " +
                "VALUES (NOW(), NOW(), ?, ?, ?, ?, ?, ?)",
                info.getId(),
                req.getTemperature() != null ? req.getTemperature().doubleValue() : null,
                req.getHumidity() != null ? req.getHumidity().doubleValue() : null,
                req.getLight(),
                req.getPir(),
                req.getSittingMinutes());
        return success(true);
    }

    // ========== 内部方法 ==========

    private IotDeviceInfo getIotDeviceInfo(Long userId) {
        AppIotDeviceDO device = deviceService.getMyDevice(userId);
        if (device == null || device.getDeviceId() == null) return null;
        return deviceService.getIotDeviceInfo(device.getDeviceId());
    }

    private SensorVO toVO(Map<String, Object> row) {
        SensorVO vo = new SensorVO();
        Object deviceIdVal = row.get("device_id");
        vo.setDeviceId(deviceIdVal instanceof Number ? ((Number) deviceIdVal).longValue() : null);
        Object tempVal = row.get("temperature");
        if (tempVal instanceof Number) vo.setTemperature(new BigDecimal(tempVal.toString()));
        Object humidityVal = row.get("humidity");
        if (humidityVal instanceof Number) vo.setHumidity(new BigDecimal(humidityVal.toString()));
        Object lightVal = row.get("light_level");
        if (lightVal instanceof Number) {
            vo.setLight(((Number) lightVal).intValue());
            vo.setLightLevel(((Number) lightVal).intValue());
        }
        Object pirVal = row.get("pir_detected");
        if (pirVal instanceof Number) {
            vo.setPir(((Number) pirVal).intValue());
            vo.setPirDetected(((Number) pirVal).intValue());
        } else if (pirVal instanceof Boolean) {
            vo.setPir((Boolean) pirVal ? 1 : 0);
            vo.setPirDetected((Boolean) pirVal ? 1 : 0);
        }
        Object sitVal = row.get("sitting_minutes");
        if (sitVal instanceof Number) vo.setSittingMinutes(((Number) sitVal).intValue());
        Object tsVal = row.get("ts");
        if (tsVal instanceof Timestamp) {
            vo.setRecordTime(((Timestamp) tsVal).toLocalDateTime()
                    .atZone(ZoneId.systemDefault()).toLocalDateTime().toString());
        }
        vo.setProperties(toProperties(row));
        return vo;
    }

    private Map<String, Object> toProperties(Map<String, Object> row) {
        Map<String, Object> properties = new LinkedHashMap<>();
        row.forEach((key, value) -> {
            if (value == null || PROPERTY_TABLE_BASE_COLUMNS.contains(key)) {
                return;
            }
            properties.put(toCamelCase(key), value);
        });
        return properties;
    }

    private String toCamelCase(String value) {
        StringBuilder result = new StringBuilder();
        boolean upperNext = false;
        for (char c : value.toCharArray()) {
            if (c == '_') {
                upperNext = true;
            } else if (upperNext) {
                result.append(Character.toUpperCase(c));
                upperNext = false;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    // ========== VO ==========

    @Data
    public static class SensorVO {
        private Long deviceId;
        private BigDecimal temperature;
        private BigDecimal humidity;
        private Integer light;
        private Integer lightLevel;
        private Integer pir;
        private Integer pirDetected;
        private Integer sittingMinutes;
        private String recordTime;
        private Map<String, Object> properties;
    }

    @Data
    public static class SensorReportVO {
        @NotBlank(message = "设备SN不能为空")
        private String deviceSn;
        private BigDecimal temperature;
        private BigDecimal humidity;
        private Integer light;
        private Integer pir;
        private Integer sittingMinutes;
    }

}
