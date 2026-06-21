package cn.iocoder.yudao.module.iot.controller.admin.reminderLog.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 提醒日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ReminderLogRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "10225")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "触发的规则ID，手动触发可为空", example = "8378")
    @ExcelProperty("触发的规则ID，手动触发可为空")
    private Long ruleId;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "476")
    @ExcelProperty("所属用户")
    private Long userId;

    @Schema(description = "设备ID", example = "15478")
    @ExcelProperty("设备ID")
    private String deviceId;

    @Schema(description = "1久坐 2定时 3环境 4手动", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("1久坐 2定时 3环境 4手动")
    private Integer type;

    @Schema(description = "提醒内容描述")
    @ExcelProperty("提醒内容描述")
    private String content;

    @Schema(description = "触发时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("触发时间")
    private LocalDateTime triggerAt;

    @Schema(description = "用户按键确认时间")
    @ExcelProperty("用户按键确认时间")
    private LocalDateTime ackAt;

    @Schema(description = "状态：triggered/acknowledged/snoozed", requiredMode = Schema.RequiredMode.REQUIRED, example = "acknowledged")
    @ExcelProperty("状态")
    private String status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
