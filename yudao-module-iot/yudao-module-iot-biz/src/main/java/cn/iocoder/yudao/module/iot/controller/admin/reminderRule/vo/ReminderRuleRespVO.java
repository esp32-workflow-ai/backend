package cn.iocoder.yudao.module.iot.controller.admin.reminderRule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 提醒规则 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ReminderRuleRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "31681")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "23374")
    @ExcelProperty("所属用户")
    private Long userId;

    @Schema(description = "绑定设备ID", example = "23504")
    @ExcelProperty("绑定设备ID")
    private String deviceId;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("规则名称")
    private String name;

    @Schema(description = "1久坐 2定时 3环境光照 4自定义", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("1久坐 2定时 3环境光照 4自定义")
    private Integer type;

    @Schema(description = "0禁用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("0禁用 1启用")
    private Integer status;

    @Schema(description = "Cron表达式(定时类型)")
    @ExcelProperty("Cron表达式(定时类型)")
    private String cronExpr;

    @Schema(description = "光照下限(环境类型)")
    @ExcelProperty("光照下限(环境类型)")
    private Integer lightThresholdLow;

    @Schema(description = "光照上限(环境类型)")
    @ExcelProperty("光照上限(环境类型)")
    private Integer lightThresholdHigh;

    @Schema(description = "重复日 如135=周一三五")
    @ExcelProperty("重复日 如135=周一三五")
    private String repeatDays;

    @Schema(description = "生效开始时间")
    @ExcelProperty("生效开始时间")
    private LocalTime activeStartTime;

    @Schema(description = "生效结束时间")
    @ExcelProperty("生效结束时间")
    private LocalTime activeEndTime;

    @Schema(description = "是否震动", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否震动")
    private Boolean actionVibrate;

    @Schema(description = "震动时长(ms)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("震动时长(ms)")
    private Integer actionVibrateMs;

    @Schema(description = "OLED显示文字")
    @ExcelProperty("OLED显示文字")
    private String actionOledMsg;

    @Schema(description = "LED颜色 #RRGGBB")
    @ExcelProperty("LED颜色 #RRGGBB")
    private String actionLedColor;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}