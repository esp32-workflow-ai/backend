package cn.iocoder.yudao.module.iot.controller.admin.reminderRule.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 提醒规则分页 Request VO")
@Data
public class ReminderRulePageReqVO extends PageParam {

    @Schema(description = "所属用户", example = "23374")
    private Long userId;

    @Schema(description = "绑定设备ID", example = "23504")
    private String deviceId;

    @Schema(description = "规则名称", example = "张三")
    private String name;

    @Schema(description = "1久坐 2定时 3环境光照 4自定义", example = "1")
    private Integer type;

    @Schema(description = "0禁用 1启用", example = "1")
    private Integer status;

    @Schema(description = "Cron表达式(定时类型)")
    private String cronExpr;

    @Schema(description = "光照下限(环境类型)")
    private Integer lightThresholdLow;

    @Schema(description = "光照上限(环境类型)")
    private Integer lightThresholdHigh;

    @Schema(description = "重复日 如135=周一三五")
    private String repeatDays;

    @Schema(description = "生效开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalTime[] activeStartTime;

    @Schema(description = "生效结束时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalTime[] activeEndTime;

    @Schema(description = "是否震动")
    private Boolean actionVibrate;

    @Schema(description = "震动时长(ms)")
    private Integer actionVibrateMs;

    @Schema(description = "OLED显示文字")
    private String actionOledMsg;

    @Schema(description = "LED颜色 #RRGGBB")
    private String actionLedColor;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}