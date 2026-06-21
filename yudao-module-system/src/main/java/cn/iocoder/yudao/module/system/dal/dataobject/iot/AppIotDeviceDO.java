package cn.iocoder.yudao.module.system.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@TableName("penguin_iot_device_config")
@KeySequence("penguin_iot_device_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class AppIotDeviceDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** IoT设备标识，格式: productKey.deviceName */
    private String deviceId;
    private Long userId;
    private String name;
    private String firmwareVersion;
    private Integer sittingAlertMin;
    private Integer sittingResetMin;
    private Integer oledBrightness;
    private Integer pollingIntervalMs;
    private Boolean dndEnabled;
    private String dndStartTime;
    private String dndEndTime;
    private String sittingConfigJson;
    private Integer vibrateLevel;
    private Integer lightAutoOled;
    /** 在线状态 0=离线 1=在线 */
    private Integer onlineStatus;
    private LocalDateTime lastHeartbeatTime;
    private String ipAddress;
    private String remark;

}
