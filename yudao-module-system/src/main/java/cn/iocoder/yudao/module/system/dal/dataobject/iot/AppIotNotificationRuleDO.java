package cn.iocoder.yudao.module.system.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("penguin_iot_notification_rule")
@KeySequence("penguin_iot_notification_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class AppIotNotificationRuleDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long userId;
    /** 关联设备标识，对应 penguin_iot_device_config.device_id */
    private String deviceId;
    /** 规则名称 */
    private String name;
    /** 状态: 0=禁用 1=启用 */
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
    /** 震动开关 0=关 1=开 */
    private Integer actionVibrate;
    /** OLED 显示 0=关 1=开 */
    private Integer actionOled;
    /** OLED 显示内容 */
    private String actionOledMsg;
    /** LED 颜色，空表示不开启 */
    private String actionLedColor;
    private Integer priority;
    private String remark;

}
