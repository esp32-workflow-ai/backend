package cn.iocoder.yudao.module.iot.dal.dataobject.terminalStats;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalDate;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 终端统计 DO
 *
 * @author penguin
 */
@TableName("penguin_iot_terminal_stats")
@KeySequence("penguin_iot_terminal_stats_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TerminalStatsDO extends BaseDO {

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
     * 设备ID
     */
    private String deviceId;
    /**
     * 统计日期
     */
    private LocalDate statDate;
    /**
     * 累计久坐时长(分钟)
     */
    private Integer sittingTotalMin;
    /**
     * 久坐提醒次数
     */
    private Integer sittingCount;
    /**
     * 累计活动时长(分钟)
     */
    private Integer activeTotalMin;
    /**
     * 提醒总次数
     */
    private Integer reminderTotal;
    /**
     * 用户确认次数
     */
    private Integer reminderAcked;
    /**
     * 平均光照值
     */
    private Integer avgLight;
    /**
     * 最低光照值
     */
    private Integer minLight;
    /**
     * 最高光照值
     */
    private Integer maxLight;
    /**
     * 设备在线时长(分钟)
     */
    private Integer onlineMin;


}