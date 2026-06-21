package cn.iocoder.yudao.module.iot.controller.admin.deviceConfig.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 设备配置分页 Request VO")
@Data
public class DeviceConfigPageReqVO extends PageParam {

    @Schema(description = "关联芋道 iot_device 的设备ID", example = "6904")
    private String deviceId;

    @Schema(description = "绑定用户ID", example = "12544")
    private Long userId;

    @Schema(description = "设备名称", example = "芋艿")
    private String name;

    @Schema(description = "固件版本")
    private String firmwareVersion;

    @Schema(description = "久坐提醒阈值(分钟)")
    private Integer sittingAlertMin;

    @Schema(description = "重置所需活动时长(分钟)")
    private Integer sittingResetMin;

    @Schema(description = "OLED亮度 0-255")
    private Integer oledBrightness;

    @Schema(description = "设备数据刷新频率(毫秒)")
    private Integer pollingIntervalMs;

    @Schema(description = "久坐提醒复杂配置 JSON")
    private String sittingConfigJson;

    @Schema(description = "震动强度 1-3")
    private Integer vibrateLevel;

    @Schema(description = "光感自动调OLED亮度")
    private Boolean lightAutoOled;

    @Schema(description = "0离线 1在线", example = "2")
    private Integer onlineStatus;

    @Schema(description = "最后心跳时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] lastHeartbeatTime;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
