package cn.iocoder.yudao.module.system.controller.app.iot;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotReminderLogDO;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotTaskRuleDO;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotReminderLogMapper;
import cn.iocoder.yudao.module.system.service.iot.AppIotTaskRuleService;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "用户 APP - IoT 提醒规则")
@RestController
@RequestMapping("/iot/terminal/reminder")
@Validated
public class AppIotReminderController {

    @Resource
    private AppIotTaskRuleService ruleService;

    @Resource
    private AppIotReminderLogMapper appIotReminderLogMapper;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ====== 规则 CRUD ======

    @GetMapping("/list")
    @Operation(summary = "获取我的提醒规则列表")
    public CommonResult<List<ReminderVO>> listReminders() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        List<AppIotTaskRuleDO> rules = ruleService.listMyRules(userId);
        return success(rules.stream().map(this::toVO).collect(Collectors.toList()));
    }

    @PostMapping("/create")
    @Operation(summary = "创建提醒规则")
    public CommonResult<Long> createReminder(@Valid @RequestBody ReminderSaveVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(ruleService.createRule(userId, req.toDO()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新提醒规则")
    public CommonResult<Boolean> updateReminder(@Valid @RequestBody ReminderSaveVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        ruleService.updateRule(userId, req.toDO());
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除提醒规则")
    @Parameter(name = "id", description = "规则ID", required = true)
    public CommonResult<Boolean> deleteReminder(@RequestParam("id") @NotNull Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        ruleService.deleteRule(userId, id);
        return success(true);
    }

    @PutMapping("/toggle")
    @Operation(summary = "启用/禁用提醒规则")
    public CommonResult<Boolean> toggleReminder(@Valid @RequestBody ToggleVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        ruleService.toggleRule(userId, req.getId(), req.getEnabled());
        return success(true);
    }

    @PutMapping("/status")
    @Operation(summary = "更新提醒规则状态")
    public CommonResult<Boolean> updateReminderStatus(@Valid @RequestBody StatusVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        ruleService.updateRuleStatus(userId, req.getId(), normalizeRuleStatus(req.getStatus()));
        return success(true);
    }

    // ====== 提醒日志 ======

    @GetMapping("/log/page")
    @Operation(summary = "分页查询提醒日志")
    public CommonResult<PageResult<AppIotReminderLogDO>> getLogPage(
            @RequestParam(required = false) String reminderType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(appIotReminderLogMapper.selectPage(userId, reminderType, startTime, endTime, pageNo, pageSize));
    }

    @PutMapping("/log/acknowledge")
    @Operation(summary = "确认提醒日志")
    public CommonResult<Boolean> acknowledgeLog(@Valid @RequestBody AckVO req) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        AppIotReminderLogDO log = appIotReminderLogMapper.selectById(req.getId());
        if (log != null && log.getUserId().equals(userId)) {
            log.setStatus("acknowledged");
            log.setAcknowledgedAt(LocalDateTime.now());
            appIotReminderLogMapper.updateById(log);
        }
        return success(true);
    }

    // ====== 内部映射 ======

    private ReminderVO toVO(AppIotTaskRuleDO d) {
        ReminderVO vo = new ReminderVO();
        vo.setId(d.getId());
        vo.setUserId(d.getUserId());
        vo.setTitle(d.getName());
        vo.setReminderType(typeToString(d.getType()));
        vo.setEnabled(d.getStatus() != null && d.getStatus() == 1);
        vo.setTriggerMinutes(d.getTriggerMinutes());
        vo.setCustomCondition(d.getCronExpr());
        vo.setRepeatType(d.getRepeatType());
        vo.setRepeatDays(d.getRepeatDays());
        vo.setOneTimeAt(d.getOneTimeAt() != null ? d.getOneTimeAt().format(DATE_TIME_FMT) : null);
        vo.setStartTime(d.getActiveStartTime() != null ? d.getActiveStartTime().format(TIME_FMT) : null);
        vo.setEndTime(d.getActiveEndTime() != null ? d.getActiveEndTime().format(TIME_FMT) : null);
        vo.setActionVibrate(d.getActionVibrate() != null && d.getActionVibrate() == 1);
        vo.setActionVibrateDurationMs(d.getActionVibrateMs());
        vo.setActionBuzzer(d.getActionBuzzer() != null && d.getActionBuzzer() == 1);
        vo.setActionOled(d.getActionOled() == null || d.getActionOled() == 1);
        vo.setActionLedBlink(d.getActionLedColor() != null && !d.getActionLedColor().isBlank());
        vo.setActionMessage(d.getActionOledMsg());
        Map<String, Object> advanced = parseAdvancedSettings(d.getRemark());
        vo.setActionVibrateIntervalSec(readInteger(advanced, "actionVibrateIntervalSec"));
        vo.setActionLedIntervalSec(readInteger(advanced, "actionLedIntervalSec"));
        vo.setActionLedDurationMs(readInteger(advanced, "actionLedDurationMs"));
        vo.setReminderTotalDurationSec(readInteger(advanced, "reminderTotalDurationSec"));
        vo.setRemindUntilAck(readBoolean(advanced, "remindUntilAck"));
        vo.setStatus(isRepeatRule(d) ? "pending" : readRuleStatus(advanced));
        return vo;
    }

    private static String typeToString(Integer type) {
        if (type == null) return "custom";
        return switch (type) {
            case 1 -> "sitting";
            case 2 -> "drink";
            case 3 -> "rest";
            default -> "custom";
        };
    }

    private static Integer stringToType(String type) {
        if (type == null) return 4;
        return switch (type) {
            case "sitting" -> 1;
            case "drink" -> 2;
            case "rest" -> 3;
            default -> 4;
        };
    }

    // ====== VO 定义 ======

    @Data
    public static class ReminderVO {
        private Long id;
        private Long userId;
        private String title;
        private String reminderType;
        private String status;
        private Boolean enabled;
        private Integer triggerMinutes;
        private String customCondition;
        private String repeatType;
        private String repeatDays;
        private String oneTimeAt;
        private String startTime;
        private String endTime;
        private Boolean actionVibrate;
        private Integer actionVibrateIntervalSec;
        private Integer actionVibrateDurationMs;
        private Boolean actionBuzzer;
        private Boolean actionOled;
        private Boolean actionLedBlink;
        private Integer actionLedIntervalSec;
        private Integer actionLedDurationMs;
        private Integer reminderTotalDurationSec;
        private Boolean remindUntilAck;
        private String actionMessage;
    }

    @Data
    public static class ReminderSaveVO {
        private Long id;
        @NotBlank(message = "规则名称不能为空")
        private String title;
        @NotBlank(message = "提醒类型不能为空")
        private String reminderType;
        private String status;
        private Boolean enabled;
        private Integer triggerMinutes;
        private String customCondition;
        private String repeatType;
        private String repeatDays;
        private String oneTimeAt;
        private String startTime;
        private String endTime;
        private Boolean actionVibrate;
        private Integer actionVibrateIntervalSec;
        private Integer actionVibrateDurationMs;
        private Boolean actionBuzzer;
        private Boolean actionOled;
        private Boolean actionLedBlink;
        private Integer actionLedIntervalSec;
        private Integer actionLedDurationMs;
        private Integer reminderTotalDurationSec;
        private Boolean remindUntilAck;
        private String actionMessage;

        public AppIotTaskRuleDO toDO() {
            AppIotTaskRuleDO d = new AppIotTaskRuleDO();
            d.setId(id);
            d.setName(title);
            d.setType(stringToType(reminderType));
            d.setStatus(Boolean.FALSE.equals(enabled) ? 0 : 1);
            d.setTriggerMinutes(triggerMinutes);
            d.setCronExpr(customCondition);
            d.setRepeatType(repeatType);
            d.setRepeatDays(repeatDays);
            d.setOneTimeAt(parseOneTimeAt(oneTimeAt));
            if (startTime != null && !startTime.isBlank()) {
                d.setActiveStartTime(LocalTime.parse(startTime, TIME_FMT));
            }
            if (endTime != null && !endTime.isBlank()) {
                d.setActiveEndTime(LocalTime.parse(endTime, TIME_FMT));
            }
            d.setActionVibrate(Boolean.FALSE.equals(actionVibrate) ? 0 : 1);
            d.setActionVibrateMs(actionVibrateDurationMs != null ? actionVibrateDurationMs : 500);
            d.setActionBuzzer(Boolean.TRUE.equals(actionBuzzer) ? 1 : 0);
            d.setActionOled(Boolean.FALSE.equals(actionOled) ? 0 : 1);
            d.setActionLedColor(Boolean.TRUE.equals(actionLedBlink) ? "white" : null);
            d.setActionOledMsg(actionMessage);
            d.setRemark(buildAdvancedSettingsJson());
            return d;
        }

        private String buildAdvancedSettingsJson() {
            Map<String, Object> settings = new LinkedHashMap<>();
            putIfNotNull(settings, "actionVibrateIntervalSec", actionVibrateIntervalSec);
            putIfNotNull(settings, "actionLedIntervalSec", actionLedIntervalSec);
            putIfNotNull(settings, "actionLedDurationMs", actionLedDurationMs);
            putIfNotNull(settings, "reminderTotalDurationSec", reminderTotalDurationSec);
            putIfNotNull(settings, "remindUntilAck", Boolean.TRUE.equals(remindUntilAck));
            settings.put("ruleStatus", normalizeRuleStatus(status));
            return settings.isEmpty() ? null : JsonUtils.toJsonString(settings);
        }

        private void putIfNotNull(Map<String, Object> settings, String key, Object value) {
            if (value != null) {
                settings.put(key, value);
            }
        }

        private LocalDateTime parseOneTimeAt(String value) {
            if (value == null || value.isBlank()) {
                return null;
            }
            String text = value.trim();
            if (text.startsWith("1970-01-01")) {
                return null;
            }
            if (text.matches("\\d+")) {
                long timestamp = Long.parseLong(text);
                if (timestamp <= 0) {
                    return null;
                }
                long millis = timestamp < 10_000_000_000L ? timestamp * 1000 : timestamp;
                return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault());
            }
            if (text.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
                text = text + ":00";
            }
            try {
                return LocalDateTime.parse(text, DATE_TIME_FMT);
            } catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("提醒时间格式不正确，请使用 yyyy-MM-dd HH:mm:ss");
            }
        }
    }

    @Data
    public static class ToggleVO {
        @NotNull private Long id;
        @NotNull private Boolean enabled;
    }

    @Data
    public static class StatusVO {
        @NotNull private Long id;
        @NotBlank private String status;
    }

    @Data
    public static class AckVO {
        @NotNull private Long id;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseAdvancedSettings(String remark) {
        if (remark == null || remark.isBlank() || !remark.trim().startsWith("{")) {
            return Map.of();
        }
        try {
            Map<String, Object> settings = JsonUtils.parseObject(remark, Map.class);
            return settings != null ? settings : Map.of();
        } catch (Exception ignored) {
            return Map.of();
        }
    }

    private Integer readInteger(Map<String, Object> settings, String key) {
        Object value = settings.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String && !((String) value).isBlank()) {
            return Integer.valueOf((String) value);
        }
        return null;
    }

    private Boolean readBoolean(Map<String, Object> settings, String key) {
        Object value = settings.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return value != null ? Boolean.valueOf(String.valueOf(value)) : null;
    }

    private String readRuleStatus(Map<String, Object> settings) {
        return normalizeRuleStatus(settings.get("ruleStatus") != null ? String.valueOf(settings.get("ruleStatus")) : null);
    }

    private boolean isRepeatRule(AppIotTaskRuleDO rule) {
        String repeatType = rule != null ? rule.getRepeatType() : null;
        return repeatType != null && !repeatType.isBlank() && !"once".equals(repeatType);
    }

    private static String normalizeRuleStatus(String status) {
        if ("completed".equals(status) || "overdue".equals(status)) {
            return status;
        }
        return "pending";
    }

}
