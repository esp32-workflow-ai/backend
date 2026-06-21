package cn.iocoder.yudao.module.iot.controller.admin.terminalStats.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 终端统计分页 Request VO")
@Data
public class TerminalStatsPageReqVO extends PageParam {

    @Schema(description = "所属用户", example = "3967")
    private Long userId;

    @Schema(description = "设备ID", example = "15564")
    private String deviceId;

    @Schema(description = "统计日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDate[] statDate;

    @Schema(description = "累计久坐时长(分钟)")
    private Integer sittingTotalMin;

    @Schema(description = "久坐提醒次数", example = "2466")
    private Integer sittingCount;

    @Schema(description = "累计活动时长(分钟)")
    private Integer activeTotalMin;

    @Schema(description = "提醒总次数")
    private Integer reminderTotal;

    @Schema(description = "用户确认次数")
    private Integer reminderAcked;

    @Schema(description = "平均光照值")
    private Integer avgLight;

    @Schema(description = "最低光照值")
    private Integer minLight;

    @Schema(description = "最高光照值")
    private Integer maxLight;

    @Schema(description = "设备在线时长(分钟)")
    private Integer onlineMin;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}