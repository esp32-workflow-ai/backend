package cn.iocoder.yudao.module.iot.controller.admin.device.vo.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserDeviceUpdateReqVO {

    @NotBlank(message = "设备 ID 不能为空")
    private String deviceId;

    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    private String remark;

}
