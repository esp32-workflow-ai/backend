package cn.iocoder.yudao.module.iot.controller.admin.deviceConfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 设备配置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DeviceConfigRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "20303")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "关联芋道 iot_device 的设备ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6904")
    @ExcelProperty("关联芋道 iot_device 的设备ID")
    private String deviceId;

    @Schema(description = "绑定用户ID", example = "12544")
    @ExcelProperty("绑定用户ID")
    private Long userId;

    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("设备名称")
    private String name;

    @Schema(description = "固件版本")
    @ExcelProperty("固件版本")
    private String firmwareVersion;

    @Schema(description = "久坐提醒阈值(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("久坐提醒阈值(分钟)")
    private Integer sittingAlertMin;

    @Schema(description = "重置所需活动时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("重置所需活动时长(分钟)")
    private Integer sittingResetMin;

    @Schema(description = "OLED亮度 0-255", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("OLED亮度 0-255")
    private Integer oledBrightness;

    @Schema(description = "设备数据刷新频率(毫秒)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("设备数据刷新频率(毫秒)")
    private Integer pollingIntervalMs;

    @Schema(description = "久坐提醒复杂配置 JSON")
    @ExcelProperty("久坐提醒复杂配置 JSON")
    private String sittingConfigJson;

    @Schema(description = "震动强度 1-3", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("震动强度 1-3")
    private Integer vibrateLevel;

    @Schema(description = "光感自动调OLED亮度 0关 1开", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("光感自动调OLED亮度")
    private Integer lightAutoOled;

    @Schema(description = "0离线 1在线", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("0离线 1在线")
    private Integer onlineStatus;

    @Schema(description = "最后心跳时间")
    @ExcelProperty("最后心跳时间")
    private LocalDateTime lastHeartbeatTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
