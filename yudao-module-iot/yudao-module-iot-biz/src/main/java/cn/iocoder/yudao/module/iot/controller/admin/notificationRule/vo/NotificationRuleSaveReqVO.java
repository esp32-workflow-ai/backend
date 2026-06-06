package cn.iocoder.yudao.module.iot.controller.admin.notificationRule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 消息转发规则新增/修改 Request VO")
@Data
public class NotificationRuleSaveReqVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "所属用户不能为空")
    private Long userId;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "规则名称不能为空")
    private String name;

    @Schema(description = "状态 0禁用 1启用", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "来源应用名称")
    private String appName;

    @Schema(description = "应用包名")
    private String appPackage;

    @Schema(description = "正文关键词")
    private String keyword;

    @Schema(description = "标题过滤关键词")
    private String titleFilter;

    @Schema(description = "副标题过滤关键词")
    private String subtitleFilter;

    @Schema(description = "指定发送人")
    private String sender;

    @Schema(description = "是否震动", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否震动不能为空")
    private Boolean actionVibrate;

    @Schema(description = "OLED显示内容")
    private String actionOledMsg;

    @Schema(description = "LED颜色 #RRGGBB")
    private String actionLedColor;

    @Schema(description = "优先级 0-9", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "优先级不能为空")
    private Integer priority;

}
