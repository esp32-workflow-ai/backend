package cn.iocoder.yudao.module.system.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@TableName("penguin_iot_reminder_log")
@Data
@EqualsAndHashCode(callSuper = true)
public class AppIotReminderLogDO extends TenantBaseDO {

    private Long id;
    private Long userId;
    private Long reminderId;
    private String reminderTitle;
    private String reminderType;
    /** 状态: triggered/acknowledged/snoozed */
    private String status;
    private LocalDateTime triggeredAt;
    private LocalDateTime acknowledgedAt;

}
