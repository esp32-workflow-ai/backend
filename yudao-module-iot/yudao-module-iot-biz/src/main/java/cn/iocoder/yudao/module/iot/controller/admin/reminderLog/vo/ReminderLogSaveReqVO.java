package cn.iocoder.yudao.module.iot.controller.admin.reminderLog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 提醒日志新增/修改 Request VO")
@Data
public class ReminderLogSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "10225")
    private Long id;

    @Schema(description = "触发的规则ID，手动触发可为空", example = "8378")
    private Long ruleId;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "476")
    @NotNull(message = "所属用户不能为空")
    private Long userId;

    @Schema(description = "设备ID", example = "15478")
    private String deviceId;

    @Schema(description = "1久坐 2定时 3环境 4手动", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "1久坐 2定时 3环境 4手动不能为空")
    private Integer type;

    @Schema(description = "提醒内容描述")
    private String content;

    @Schema(description = "触发时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "触发时间不能为空")
    private LocalDateTime triggerAt;

    @Schema(description = "用户按键确认时间")
    private LocalDateTime ackAt;

    @Schema(description = "状态：triggered/acknowledged/snoozed", requiredMode = Schema.RequiredMode.REQUIRED, example = "acknowledged")
    @NotBlank(message = "状态不能为空")
    private String status;

}
