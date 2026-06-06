package cn.iocoder.yudao.module.iot.controller.admin.reminderRule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import java.time.LocalTime;

@Schema(description = "管理后台 - 提醒规则新增/修改 Request VO")
@Data
public class ReminderRuleSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "31681")
    private Long id;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "23374")
    @NotNull(message = "所属用户不能为空")
    private Long userId;

    @Schema(description = "绑定设备ID", example = "23504")
    private String deviceId;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "规则名称不能为空")
    private String name;

    @Schema(description = "1久坐 2定时 3环境光照 4自定义", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "1久坐 2定时 3环境光照 4自定义不能为空")
    private Integer type;

    @Schema(description = "0禁用 1启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "0禁用 1启用不能为空")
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
    private LocalTime activeStartTime;

    @Schema(description = "生效结束时间")
    private LocalTime activeEndTime;

    @Schema(description = "是否震动", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否震动不能为空")
    private Boolean actionVibrate;

    @Schema(description = "震动时长(ms)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "震动时长(ms)不能为空")
    private Integer actionVibrateMs;

    @Schema(description = "OLED显示文字")
    private String actionOledMsg;

    @Schema(description = "LED颜色 #RRGGBB")
    private String actionLedColor;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}