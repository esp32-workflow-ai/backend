package cn.iocoder.yudao.module.iot.controller.admin.device.vo.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@Data
public class UserDeviceCommandReqVO {

    @NotBlank(message = "设备 ID 不能为空")
    private String deviceId;

    @NotBlank(message = "命令不能为空")
    private String command;

    private Map<String, Object> params;

}
