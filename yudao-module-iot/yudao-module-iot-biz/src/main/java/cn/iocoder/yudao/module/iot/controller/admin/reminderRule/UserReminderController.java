package cn.iocoder.yudao.module.iot.controller.admin.reminderRule;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderRule.ReminderRuleDO;
import cn.iocoder.yudao.module.iot.dal.mysql.reminderRule.ReminderRuleMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.REMINDER_RULE_NOT_EXISTS;

@Tag(name = "用户端 - 提醒规则")
@RestController
@RequestMapping("/iot/reminder")
@Validated
public class UserReminderController {

    private static final DateTimeFormatter DT_FMT   = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final Map<String, Integer> TYPE_TO_INT = new HashMap<>();
    private static final Map<Integer, String> INT_TO_TYPE = new HashMap<>();

    static {
        TYPE_TO_INT.put("sitting",  1);
        TYPE_TO_INT.put("drink",    2);
        TYPE_TO_INT.put("rest",     3);
        TYPE_TO_INT.put("custom",   4);
        INT_TO_TYPE.put(1, "sitting");
        INT_TO_TYPE.put(2, "drink");
        INT_TO_TYPE.put(3, "rest");
        INT_TO_TYPE.put(4, "custom");
    }

    @Resource
    private ReminderRuleMapper reminderRuleMapper;

    @GetMapping("/list")
    @Operation(summary = "获得当前用户提醒规则列表")
    public CommonResult<List<Map<String, Object>>> getReminderList() {
        List<ReminderRuleDO> list = reminderRuleMapper.selectList(
                new LambdaQueryWrapperX<ReminderRuleDO>()
                        .eq(ReminderRuleDO::getUserId, getLoginUserId())
                        .orderByDesc(ReminderRuleDO::getId));
        return success(list.stream().map(this::toVO).collect(Collectors.toList()));
    }

    @PostMapping("/create")
    @Operation(summary = "创建提醒规则")
    public CommonResult<Map<String, Object>> createReminder(@RequestBody ReminderReqVO reqVO) {
        ReminderRuleDO rule = toBO(reqVO);
        rule.setUserId(getLoginUserId());
        if (rule.getActionVibrate() == null) rule.setActionVibrate(1);
        if (rule.getActionVibrateMs() == null) rule.setActionVibrateMs(500);
        if (rule.getActionBuzzer() == null) rule.setActionBuzzer(0);
        if (rule.getActionOled() == null) rule.setActionOled(1);
        reminderRuleMapper.insert(rule);
        return success(toVO(rule));
    }

    @PutMapping("/update")
    @Operation(summary = "更新提醒规则")
    public CommonResult<Boolean> updateReminder(@RequestBody ReminderReqVO reqVO) {
        validateOwnership(reqVO.getId());
        reminderRuleMapper.updateById(toBO(reqVO));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除提醒规则")
    public CommonResult<Boolean> deleteReminder(@RequestParam("id") Long id) {
        validateOwnership(id);
        reminderRuleMapper.deleteById(id);
        return success(true);
    }

    @PutMapping("/toggle")
    @Operation(summary = "切换提醒规则启用状态")
    public CommonResult<Boolean> toggleReminder(@RequestBody ToggleReqVO reqVO) {
        validateOwnership(reqVO.getId());
        ReminderRuleDO updateObj = new ReminderRuleDO();
        updateObj.setId(reqVO.getId());
        updateObj.setStatus(Boolean.TRUE.equals(reqVO.getEnabled()) ? 1 : 0);
        reminderRuleMapper.updateById(updateObj);
        return success(true);
    }

    // -------- 私有辅助方法 --------

    private void validateOwnership(Long id) {
        if (id == null) throw exception(REMINDER_RULE_NOT_EXISTS);
        ReminderRuleDO rule = reminderRuleMapper.selectOne(
                new LambdaQueryWrapperX<ReminderRuleDO>()
                        .eq(ReminderRuleDO::getId, id)
                        .eq(ReminderRuleDO::getUserId, getLoginUserId()));
        if (rule == null) throw exception(REMINDER_RULE_NOT_EXISTS);
    }

    private Map<String, Object> toVO(ReminderRuleDO r) {
        Map<String, Object> vo = new LinkedHashMap<>();
        vo.put("id",              r.getId());
        vo.put("title",           r.getName());
        vo.put("reminderType",    INT_TO_TYPE.getOrDefault(r.getType(), "custom"));
        vo.put("enabled",         Integer.valueOf(1).equals(r.getStatus()));
        vo.put("deviceId",        r.getDeviceId());
        vo.put("remark",          r.getRemark());
        vo.put("triggerMinutes",  r.getTriggerMinutes());
        vo.put("repeatType",      r.getRepeatType());
        vo.put("oneTimeAt",       r.getOneTimeAt() != null ? r.getOneTimeAt().format(DT_FMT) : null);
        vo.put("startTime",       r.getActiveStartTime() != null ? r.getActiveStartTime().format(TIME_FMT) : null);
        vo.put("endTime",         r.getActiveEndTime()   != null ? r.getActiveEndTime().format(TIME_FMT)   : null);
        vo.put("activeStartTime", r.getActiveStartTime() != null ? r.getActiveStartTime().format(TIME_FMT) : null);
        vo.put("activeEndTime",   r.getActiveEndTime()   != null ? r.getActiveEndTime().format(TIME_FMT)   : null);
        vo.put("repeatDays",      r.getRepeatDays());
        vo.put("actionVibrate",   Integer.valueOf(1).equals(r.getActionVibrate()));
        vo.put("actionVibrateMs", r.getActionVibrateMs());
        vo.put("actionBuzzer",    Integer.valueOf(1).equals(r.getActionBuzzer()));
        vo.put("actionOled",      Integer.valueOf(1).equals(r.getActionOled()));
        vo.put("actionMessage",   r.getActionOledMsg());
        vo.put("actionOledMsg",   r.getActionOledMsg());
        vo.put("actionLedColor",  r.getActionLedColor());
        vo.put("actionLedBlink",  StringUtils.hasText(r.getActionLedColor()));
        vo.put("createTime",      r.getCreateTime() != null ? r.getCreateTime().format(DT_FMT) : null);
        return vo;
    }

    private ReminderRuleDO toBO(ReminderReqVO req) {
        ReminderRuleDO rule = new ReminderRuleDO();
        if (req.getId() != null) rule.setId(req.getId());
        rule.setName(req.getTitle());
        rule.setType(TYPE_TO_INT.getOrDefault(req.getReminderType(), 4));
        rule.setStatus(Boolean.TRUE.equals(req.getEnabled()) ? 1 : 0);
        rule.setDeviceId(req.getDeviceId());
        rule.setRemark(req.getRemark());
        rule.setTriggerMinutes(req.getTriggerMinutes());
        rule.setRepeatType(StringUtils.hasText(req.getRepeatType()) ? req.getRepeatType() : "once");
        if (StringUtils.hasText(req.getOneTimeAt())) {
            rule.setOneTimeAt(LocalDateTime.parse(req.getOneTimeAt(), DT_FMT));
        }
        rule.setRepeatDays(req.getRepeatDays());
        rule.setActionVibrate(toDbSwitch(req.getActionVibrate()));
        rule.setActionVibrateMs(req.getActionVibrateMs());
        rule.setActionBuzzer(toDbSwitch(req.getActionBuzzer()));
        rule.setActionOled(toDbSwitch(req.getActionOled()));
        rule.setActionOledMsg(StringUtils.hasText(req.getActionMessage()) ? req.getActionMessage() : req.getActionOledMsg());
        rule.setActionLedColor(Boolean.TRUE.equals(req.getActionLedBlink()) ? "#4B73F2" : req.getActionLedColor());
        String activeStartTime = StringUtils.hasText(req.getStartTime()) ? req.getStartTime() : req.getActiveStartTime();
        String activeEndTime = StringUtils.hasText(req.getEndTime()) ? req.getEndTime() : req.getActiveEndTime();
        if (StringUtils.hasText(activeStartTime)) {
            rule.setActiveStartTime(parseTime(activeStartTime));
        }
        if (StringUtils.hasText(activeEndTime)) {
            rule.setActiveEndTime(parseTime(activeEndTime));
        }
        return rule;
    }

    private LocalTime parseTime(String time) {
        return LocalTime.parse(time.length() == 5 ? time + ":00" : time, TIME_FMT);
    }

    private Integer toDbSwitch(Boolean value) {
        return Boolean.TRUE.equals(value) ? 1 : 0;
    }

    // -------- 内部 VO 类 --------

    @Data
    static class ReminderReqVO {
        private Long    id;
        private String  title;
        private String  reminderType;
        private Boolean enabled;
        private String  deviceId;
        private String  remark;
        private Integer triggerMinutes;
        private String  repeatType;
        private String  oneTimeAt;
        private String  startTime;
        private String  endTime;
        private String  activeStartTime;
        private String  activeEndTime;
        private String  repeatDays;
        private Boolean actionVibrate;
        private Integer actionVibrateMs;
        private Boolean actionBuzzer;
        private Boolean actionOled;
        private Boolean actionLedBlink;
        private String  actionMessage;
        private String  actionOledMsg;
        private String  actionLedColor;
    }

    @Data
    static class ToggleReqVO {
        @NotNull private Long    id;
        @NotNull private Boolean enabled;
    }

}
