package cn.iocoder.yudao.module.system.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.time.LocalTime;

@TableName("penguin_iot_task_rule")
@KeySequence("penguin_iot_task_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class AppIotTaskRuleDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long userId;
    /** 关联设备标识，对应 penguin_iot_device_config.device_id */
    private String deviceId;
    /** 规则名称 */
    private String name;
    /** 规则类型: 1=久坐 2=喝水 3=休息 4=自定义 */
    private Integer type;
    /** 状态: 0=禁用 1=启用 */
    private Integer status;
    /** Cron 表达式（可选）*/
    private String cronExpr;
    /** 触发间隔（分钟）*/
    private Integer triggerMinutes;
    /** 重复类型: daily/weekdays/weekends/custom */
    private String repeatType;
    /** 光照下限（仅光感触发规则）*/
    private Integer lightThresholdLow;
    /** 光照上限 */
    private Integer lightThresholdHigh;
    /** 自定义重复星期，逗号分隔 0-6 */
    private String repeatDays;
    /** 单次提醒时间 */
    private LocalDateTime oneTimeAt;
    /** 生效开始时间 */
    private LocalTime activeStartTime;
    /** 生效结束时间 */
    private LocalTime activeEndTime;
    /** 震动开关 0=关 1=开 */
    private Integer actionVibrate;
    /** 震动持续毫秒 */
    private Integer actionVibrateMs;
    /** 蜂鸣器 0=关 1=开 */
    private Integer actionBuzzer;
    /** OLED 显示 0=关 1=开 */
    private Integer actionOled;
    /** OLED 显示内容 */
    private String actionOledMsg;
    /** LED 颜色 */
    private String actionLedColor;
    private String remark;

}
