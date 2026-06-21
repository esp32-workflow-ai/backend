package cn.iocoder.yudao.module.iot.controller.admin.terminalStats.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "管理后台 - 终端统计新增/修改 Request VO")
@Data
public class TerminalStatsSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "32634")
    private Long id;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "3967")
    @NotNull(message = "所属用户不能为空")
    private Long userId;

    @Schema(description = "设备ID", example = "15564")
    private String deviceId;

    @Schema(description = "统计日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "统计日期不能为空")
    private LocalDate statDate;

    @Schema(description = "累计久坐时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "累计久坐时长(分钟)不能为空")
    private Integer sittingTotalMin;

    @Schema(description = "久坐提醒次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "2466")
    @NotNull(message = "久坐提醒次数不能为空")
    private Integer sittingCount;

    @Schema(description = "累计活动时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "累计活动时长(分钟)不能为空")
    private Integer activeTotalMin;

    @Schema(description = "提醒总次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "提醒总次数不能为空")
    private Integer reminderTotal;

    @Schema(description = "用户确认次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "用户确认次数不能为空")
    private Integer reminderAcked;

    @Schema(description = "平均光照值")
    private Integer avgLight;

    @Schema(description = "最低光照值")
    private Integer minLight;

    @Schema(description = "最高光照值")
    private Integer maxLight;

    @Schema(description = "设备在线时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备在线时长(分钟)不能为空")
    private Integer onlineMin;

}