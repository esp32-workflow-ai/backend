package cn.iocoder.yudao.module.iot.controller.admin.notificationRule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import cn.idev.excel.annotation.*;

@Schema(description = "管理后台 - 消息转发规则 Response VO")
@Data
@ExcelIgnoreUnannotated
public class NotificationRuleRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "所属用户", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属用户")
    private Long userId;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("规则名称")
    private String name;

    @Schema(description = "状态 0禁用 1启用", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "来源应用名称")
    @ExcelProperty("应用名称")
    private String appName;

    @Schema(description = "应用包名")
    @ExcelProperty("应用包名")
    private String appPackage;

    @Schema(description = "正文关键词")
    @ExcelProperty("正文关键词")
    private String keyword;

    @Schema(description = "标题过滤关键词")
    @ExcelProperty("标题过滤")
    private String titleFilter;

    @Schema(description = "副标题过滤关键词")
    @ExcelProperty("副标题过滤")
    private String subtitleFilter;

    @Schema(description = "指定发送人")
    @ExcelProperty("发送人")
    private String sender;

    @Schema(description = "是否震动", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否震动")
    private Boolean actionVibrate;

    @Schema(description = "OLED显示内容")
    @ExcelProperty("OLED内容")
    private String actionOledMsg;

    @Schema(description = "LED颜色 #RRGGBB")
    @ExcelProperty("LED颜色")
    private String actionLedColor;

    @Schema(description = "优先级 0-9", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("优先级")
    private Integer priority;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
