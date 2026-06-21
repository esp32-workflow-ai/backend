package cn.iocoder.yudao.module.iot.dal.dataobject.reminderRule;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 提醒规则 DO
 *
 * @author penguin
 */
@TableName("penguin_iot_task_rule")
@KeySequence("penguin_iot_task_rule_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderRuleDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 所属用户
     */
    private Long userId;
    /**
     * 绑定设备ID
     */
    private String deviceId;
    /**
     * 规则名称
     */
    private String name;
    /**
     * 1久坐 2定时 3环境光照 4自定义
     */
    private Integer type;
    /**
     * 0禁用 1启用
     */
    private Integer status;
    /**
     * Cron表达式(定时类型)
     */
    private String cronExpr;
    /**
     * 触发间隔（分钟）
     */
    private Integer triggerMinutes;
    /**
     * 重复类型：once/daily/weekdays/weekends/custom
     */
    private String repeatType;
    /**
     * 光照下限(环境类型)
     */
    private Integer lightThresholdLow;
    /**
     * 光照上限(环境类型)
     */
    private Integer lightThresholdHigh;
    /**
     * 重复日 如135=周一三五
     */
    private String repeatDays;
    /**
     * 单次提醒时间
     */
    private LocalDateTime oneTimeAt;
    /**
     * 生效开始时间
     */
    private LocalTime activeStartTime;
    /**
     * 生效结束时间
     */
    private LocalTime activeEndTime;
    /**
     * 是否震动
     */
    private Integer actionVibrate;
    /**
     * 震动时长(ms)
     */
    private Integer actionVibrateMs;
    /**
     * 蜂鸣器
     */
    private Integer actionBuzzer;
    /**
     * 是否 OLED 显示
     */
    private Integer actionOled;
    /**
     * OLED显示文字
     */
    private String actionOledMsg;
    /**
     * LED颜色 #RRGGBB
     */
    private String actionLedColor;
    /**
     * 备注
     */
    private String remark;


}
