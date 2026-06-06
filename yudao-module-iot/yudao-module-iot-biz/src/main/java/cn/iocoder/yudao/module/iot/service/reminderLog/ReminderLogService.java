package cn.iocoder.yudao.module.iot.service.reminderLog;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.iot.controller.admin.reminderLog.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderLog.ReminderLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 提醒日志 Service 接口
 *
 * @author penguin
 */
public interface ReminderLogService {

    /**
     * 创建提醒日志
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createReminderLog(@Valid ReminderLogSaveReqVO createReqVO);

    /**
     * 更新提醒日志
     *
     * @param updateReqVO 更新信息
     */
    void updateReminderLog(@Valid ReminderLogSaveReqVO updateReqVO);

    /**
     * 删除提醒日志
     *
     * @param id 编号
     */
    void deleteReminderLog(Long id);

    /**
    * 批量删除提醒日志
    *
    * @param ids 编号
    */
    void deleteReminderLogListByIds(List<Long> ids);

    /**
     * 获得提醒日志
     *
     * @param id 编号
     * @return 提醒日志
     */
    ReminderLogDO getReminderLog(Long id);

    /**
     * 获得提醒日志分页
     *
     * @param pageReqVO 分页查询
     * @return 提醒日志分页
     */
    PageResult<ReminderLogDO> getReminderLogPage(ReminderLogPageReqVO pageReqVO);

}