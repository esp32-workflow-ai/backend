package cn.iocoder.yudao.module.iot.controller.admin.reminderLog.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 提醒日志分页 Request VO")
@Data
public class ReminderLogPageReqVO extends PageParam {

    @Schema(description = "触发的规则ID，手动触发可为空", example = "8378")
    private Long ruleId;

    @Schema(description = "所属用户", example = "476")
    private Long userId;

    @Schema(description = "设备ID", example = "15478")
    private String deviceId;

    @Schema(description = "1久坐 2定时 3环境 4手动", example = "2")
    private Integer type;

    @Schema(description = "提醒内容描述")
    private String content;

    @Schema(description = "触发时间")
    private LocalDateTime triggerAt;

    @Schema(description = "用户按键确认时间")
    private LocalDateTime ackAt;

    @Schema(description = "状态：triggered/acknowledged/snoozed", example = "acknowledged")
    private String status;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
