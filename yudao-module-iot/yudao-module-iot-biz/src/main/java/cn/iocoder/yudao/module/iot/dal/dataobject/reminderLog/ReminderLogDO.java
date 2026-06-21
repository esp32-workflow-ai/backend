package cn.iocoder.yudao.module.iot.dal.dataobject.reminderLog;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 提醒日志 DO
 *
 * @author penguin
 */
@TableName("penguin_iot_reminder_log")
@KeySequence("penguin_iot_reminder_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderLogDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 触发的规则ID，手动触发可为空
     */
    private Long ruleId;
    /**
     * 所属用户
     */
    private Long userId;
    /**
     * 设备ID
     */
    private String deviceId;
    /**
     * 1久坐 2定时 3环境 4手动
     */
    private Integer type;
    /**
     * 提醒内容描述
     */
    private String content;
    /**
     * 触发时间
     */
    private LocalDateTime triggerAt;
    /**
     * 用户按键确认时间
     */
    private LocalDateTime ackAt;
    /**
     * triggered/acknowledged/overdue/snoozed
     */
    private String status;


}
