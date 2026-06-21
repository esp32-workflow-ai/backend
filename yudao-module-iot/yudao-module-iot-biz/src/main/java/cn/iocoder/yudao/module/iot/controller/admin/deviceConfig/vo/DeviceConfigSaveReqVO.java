package cn.iocoder.yudao.module.iot.controller.admin.deviceConfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 设备配置新增/修改 Request VO")
@Data
public class DeviceConfigSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "20303")
    private Long id;

    @Schema(description = "关联芋道 iot_device 的设备ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6904")
    @NotEmpty(message = "关联芋道 iot_device 的设备ID不能为空")
    private String deviceId;

    @Schema(description = "绑定用户ID", example = "12544")
    private Long userId;

    @Schema(description = "设备名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "设备名称不能为空")
    private String name;

    @Schema(description = "固件版本")
    private String firmwareVersion;

    @Schema(description = "久坐提醒阈值(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "久坐提醒阈值(分钟)不能为空")
    private Integer sittingAlertMin;

    @Schema(description = "重置所需活动时长(分钟)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "重置所需活动时长(分钟)不能为空")
    private Integer sittingResetMin;

    @Schema(description = "OLED亮度 0-255", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "OLED亮度 0-255不能为空")
    private Integer oledBrightness;

    @Schema(description = "设备数据刷新频率(毫秒)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备数据刷新频率不能为空")
    private Integer pollingIntervalMs;

    @Schema(description = "久坐提醒复杂配置 JSON")
    private String sittingConfigJson;

    @Schema(description = "震动强度 1-3", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "震动强度 1-3不能为空")
    private Integer vibrateLevel;

    @Schema(description = "光感自动调OLED亮度 0关 1开", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "光感自动调OLED亮度不能为空")
    private Integer lightAutoOled;

    @Schema(description = "0离线 1在线", example = "0")
    private Integer onlineStatus;

    @Schema(description = "最后心跳时间")
    private LocalDateTime lastHeartbeatTime;

}
