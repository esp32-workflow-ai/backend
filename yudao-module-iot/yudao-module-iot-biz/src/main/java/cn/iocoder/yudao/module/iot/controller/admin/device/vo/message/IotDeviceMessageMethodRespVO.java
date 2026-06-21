package cn.iocoder.yudao.module.iot.controller.admin.device.vo.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - IoT 设备消息方法 Response VO")
@Data
public class IotDeviceMessageMethodRespVO {

    @Schema(description = "请求方法", requiredMode = Schema.RequiredMode.REQUIRED, example = "thing.property.post")
    private String method;

    @Schema(description = "方法名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "属性上报")
    private String name;

    @Schema(description = "是否上行消息", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean upstream;

}
