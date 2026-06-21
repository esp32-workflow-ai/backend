package cn.iocoder.yudao.module.iot.controller.admin.device.vo.user;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDeviceRespVO {

    private Long id;

    private String deviceId;

    private String deviceName;

    private String remark;

    private Boolean online;

    private LocalDateTime lastSeen;

}
