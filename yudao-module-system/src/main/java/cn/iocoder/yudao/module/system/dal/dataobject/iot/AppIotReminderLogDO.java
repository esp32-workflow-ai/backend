package cn.iocoder.yudao.module.system.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@TableName("penguin_iot_reminder_log")
@KeySequence("penguin_iot_reminder_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class AppIotReminderLogDO extends TenantBaseDO {

    @TableId
    private Long id;
    private Long userId;
    private String deviceId;
    @TableField("rule_id")
    private Long reminderId;
    private String reminderTitle;
    private String reminderType;
    private String content;
    /** 状态: triggered/acknowledged/overdue/snoozed */
    private String status;
    private LocalDateTime triggeredAt;
    private LocalDateTime acknowledgedAt;

}
