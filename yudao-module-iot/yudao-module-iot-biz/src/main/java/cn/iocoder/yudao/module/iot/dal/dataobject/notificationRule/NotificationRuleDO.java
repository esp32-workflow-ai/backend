package cn.iocoder.yudao.module.iot.dal.dataobject.notificationRule;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 消息转发规则 DO
 *
 * @author penguin
 */
@TableName("penguin_iot_notification_rule")
@KeySequence("penguin_iot_notification_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRuleDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private String name;
    private Integer status;
    /** 来源应用显示名 如微信/钉钉 */
    private String appName;
    /** 应用包名 如 com.tencent.mm */
    private String appPackage;
    /** 通知正文关键词，逗号分隔 */
    private String keyword;
    /** 通知标题关键词，逗号分隔 */
    private String titleFilter;
    /** 通知副标题关键词，逗号分隔 */
    private String subtitleFilter;
    /** 指定发送人，空则不过滤 */
    private String sender;
    private Boolean actionVibrate;
    private String actionOledMsg;
    private String actionLedColor;
    private Integer priority;

}
