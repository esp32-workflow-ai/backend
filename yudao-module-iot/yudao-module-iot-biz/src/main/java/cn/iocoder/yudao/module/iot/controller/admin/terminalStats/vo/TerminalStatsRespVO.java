package cn.iocoder.yudao.module.iot.controller.admin.terminalStats.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.time.LocalDate;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 终端统计 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TerminalStatsRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "32634")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "3967")
    @ExcelProperty("所属用户")
    private Long userId;

    @Schema(description = "设备ID", example = "15564")
    @ExcelProperty("设备ID")
    private String deviceId;

    @Schema(description = "统计日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("统计日期")
    private LocalDate statDate;

    @Schema(description = "累计久坐时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("累计久坐时长(分钟)")
    private Integer sittingTotalMin;

    @Schema(description = "久坐提醒次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "2466")
    @ExcelProperty("久坐提醒次数")
    private Integer sittingCount;

    @Schema(description = "累计活动时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("累计活动时长(分钟)")
    private Integer activeTotalMin;

    @Schema(description = "提醒总次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("提醒总次数")
    private Integer reminderTotal;

    @Schema(description = "用户确认次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("用户确认次数")
    private Integer reminderAcked;

    @Schema(description = "平均光照值")
    @ExcelProperty("平均光照值")
    private Integer avgLight;

    @Schema(description = "最低光照值")
    @ExcelProperty("最低光照值")
    private Integer minLight;

    @Schema(description = "最高光照值")
    @ExcelProperty("最高光照值")
    private Integer maxLight;

    @Schema(description = "设备在线时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("设备在线时长(分钟)")
    private Integer onlineMin;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}