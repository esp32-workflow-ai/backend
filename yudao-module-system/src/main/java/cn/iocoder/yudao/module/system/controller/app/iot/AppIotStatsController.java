package cn.iocoder.yudao.module.system.controller.app.iot;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotReminderLogMapper;
import cn.iocoder.yudao.module.system.service.iot.AppIotDeviceService;
import cn.iocoder.yudao.module.system.service.iot.AppIotDeviceServiceImpl.IotDeviceInfo;
import cn.iocoder.yudao.module.system.service.iot.AppIotNotificationRuleService;
import cn.iocoder.yudao.module.system.service.iot.AppIotTaskRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - IoT 统计数据")
@RestController
@RequestMapping("/iot/terminal/stats")
@Validated
public class AppIotStatsController {

    @Resource
    private AppIotDeviceService deviceService;

    @Resource
    private AppIotTaskRuleService ruleService;

    @Resource
    private AppIotNotificationRuleService notificationRuleService;

    @Resource
    private AppIotReminderLogMapper appIotReminderLogMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/summary")
    @Operation(summary = "获取统计摘要（首页用）")
    public CommonResult<SummaryVO> getSummary() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppIotDeviceDO device = deviceService.getMyDevice(userId);

        SummaryVO vo = new SummaryVO();
        vo.setDeviceBound(device != null);
        // getMyDevice() 已从 iot_device.state 同步了真实在线状态
        vo.setDeviceOnline(device != null && Integer.valueOf(1).equals(device.getOnlineStatus()));
        vo.setActiveRuleCount((int) (ruleService.countActiveRules(userId)
                + notificationRuleService.countActiveRules(userId)));

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        vo.setTodayReminderCount((int) appIotReminderLogMapper.countByUserIdAndDate(userId, todayStart, todayEnd));
        vo.setTodayCompletedTaskCount((int) appIotReminderLogMapper.countByUserIdAndDateAndStatus(userId, todayStart, todayEnd, "acknowledged"));
        vo.setTodayForwardedMessageCount((int) appIotReminderLogMapper.countByUserIdAndDateAndType(userId, todayStart, todayEnd, "forward"));

        if (device != null && device.getDeviceId() != null) {
            IotDeviceInfo info = deviceService.getIotDeviceInfo(device.getDeviceId());
            if (info != null) {
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                        "SELECT temperature, humidity, light_level, pir_detected " +
                        "FROM product_property_" + info.getProductId() +
                        " WHERE device_id = ? ORDER BY ts DESC LIMIT 1",
                        info.getId());
                if (!rows.isEmpty()) {
                    Map<String, Object> r = rows.get(0);
                    Object temp = r.get("temperature");
                    if (temp instanceof Number) vo.setTemperature(new BigDecimal(temp.toString()).setScale(1, RoundingMode.HALF_UP));
                    Object humidity = r.get("humidity");
                    if (humidity instanceof Number) vo.setHumidity(new BigDecimal(humidity.toString()).setScale(1, RoundingMode.HALF_UP));
                    Object light = r.get("light_level");
                    if (light instanceof Number) vo.setLight(((Number) light).intValue());
                    Object pir = r.get("pir_detected");
                    if (pir instanceof Number) vo.setPir(((Number) pir).intValue());
                }
            }
        }
        return success(vo);
    }

    @GetMapping("/daily")
    @Operation(summary = "获取每日统计数据（图表用）")
    @Parameter(name = "days", description = "统计天数，默认7", example = "7")
    public CommonResult<List<DailyStatVO>> getDailyStats(@RequestParam(defaultValue = "7") Integer days) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppIotDeviceDO device = deviceService.getMyDevice(userId);
        IotDeviceInfo info = (device != null && device.getDeviceId() != null)
                ? deviceService.getIotDeviceInfo(device.getDeviceId()) : null;

        List<DailyStatVO> result = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = LocalDateTime.of(date, LocalTime.MIDNIGHT);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);

            DailyStatVO stat = new DailyStatVO();
            stat.setDate(date.toString());
            stat.setReminderCount((int) appIotReminderLogMapper.countByUserIdAndDate(userId, start, end));
            stat.setCompletedTaskCount((int) appIotReminderLogMapper.countByUserIdAndDateAndStatus(userId, start, end, "acknowledged"));
            stat.setForwardedMessageCount((int) appIotReminderLogMapper.countByUserIdAndDateAndType(userId, start, end, "forward"));

            if (info != null) {
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                        "SELECT temperature, humidity, light_level FROM product_property_" + info.getProductId() +
                        " WHERE device_id = ? AND ts BETWEEN ? AND ?",
                        info.getId(), Timestamp.valueOf(start), Timestamp.valueOf(end));
                if (!rows.isEmpty()) {
                    double avgTemp = average(rows, "temperature");
                    if (!Double.isNaN(avgTemp)) stat.setAvgTemperature(BigDecimal.valueOf(avgTemp).setScale(1, RoundingMode.HALF_UP));
                    double avgHumidity = average(rows, "humidity");
                    if (!Double.isNaN(avgHumidity)) stat.setAvgHumidity(BigDecimal.valueOf(avgHumidity).setScale(1, RoundingMode.HALF_UP));
                    double avgLight = average(rows, "light_level");
                    if (!Double.isNaN(avgLight)) stat.setAvgLight(BigDecimal.valueOf(avgLight).setScale(1, RoundingMode.HALF_UP));
                }
            }
            result.add(stat);
        }
        return success(result);
    }

    private double average(List<Map<String, Object>> rows, String key) {
        return rows.stream()
                .filter(r -> r.get(key) instanceof Number)
                .mapToDouble(r -> ((Number) r.get(key)).doubleValue())
                .average().orElse(Double.NaN);
    }

    @Data
    public static class SummaryVO {
        private boolean deviceBound;
        private boolean deviceOnline;
        private int activeRuleCount;
        private int todayReminderCount;
        private int todayCompletedTaskCount;
        private int todayForwardedMessageCount;
        private BigDecimal temperature;
        private BigDecimal humidity;
        private Integer light;
        private Integer pir;
    }

    @Data
    public static class DailyStatVO {
        private String date;
        private int reminderCount;
        private int completedTaskCount;
        private int forwardedMessageCount;
        private BigDecimal avgTemperature;
        private BigDecimal avgHumidity;
        private BigDecimal avgLight;
    }

}
