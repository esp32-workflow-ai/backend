package cn.iocoder.yudao.module.iot.controller.admin.device.vo.user;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDeviceStatusRespVO {

    private String deviceId;

    private Boolean online;

    private Double temperature;

    private Double humidity;

    private Integer lightLevel;

    private Boolean pirDetected;

    private LocalDateTime lastSeen;

}
