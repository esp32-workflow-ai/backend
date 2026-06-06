package cn.iocoder.yudao.module.iot.controller.admin.notificationRule.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 消息转发规则分页 Request VO")
@Data
public class NotificationRulePageReqVO extends PageParam {

    @Schema(description = "所属用户", example = "3676")
    private Long userId;

    @Schema(description = "规则名称", example = "张三")
    private String name;

    @Schema(description = "0禁用 1启用", example = "1")
    private Integer status;

    @Schema(description = "来源应用 如微信/钉钉", example = "张三")
    private String appName;

    @Schema(description = "关键词，逗号分隔，命中任一触发")
    private String keyword;

    @Schema(description = "指定发送人，空则不过滤")
    private String sender;

    @Schema(description = "是否震动")
    private Boolean actionVibrate;

    @Schema(description = "OLED显示内容")
    private String actionOledMsg;

    @Schema(description = "LED颜色 #RRGGBB")
    private String actionLedColor;

    @Schema(description = "优先级 0-9")
    private Integer priority;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}