package cn.iocoder.yudao.module.iot.dal.dataobject.deviceConfig;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 设备配置 DO
 *
 * @author penguin
 */
@TableName("penguin_iot_device_config")
@KeySequence("penguin_iot_device_config_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceConfigDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 关联芋道 iot_device 的设备ID
     */
    private String deviceId;
    /**
     * 绑定用户ID
     */
    private Long userId;
    /**
     * 设备名称
     */
    private String name;
    /**
     * 固件版本
     */
    private String firmwareVersion;
    /**
     * 久坐提醒阈值(分钟)
     */
    private Integer sittingAlertMin;
    /**
     * 重置所需活动时长(分钟)
     */
    private Integer sittingResetMin;
    /**
     * OLED亮度 0-255
     */
    private Integer oledBrightness;
    /**
     * 设备数据刷新频率(毫秒)
     */
    private Integer pollingIntervalMs;
    /**
     * 久坐提醒复杂配置 JSON
     */
    private String sittingConfigJson;
    /**
     * 震动强度 1-3
     */
    private Integer vibrateLevel;
    /**
     * 光感自动调OLED亮度 0关 1开
     */
    private Integer lightAutoOled;
    /**
     * 0离线 1在线
     */
    private Integer onlineStatus;
    /**
     * 最后心跳时间
     */
    private LocalDateTime lastHeartbeatTime;


}
