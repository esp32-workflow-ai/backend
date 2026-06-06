package cn.iocoder.yudao.module.iot.service.reminderRule;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.iot.controller.admin.reminderRule.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderRule.ReminderRuleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 提醒规则 Service 接口
 *
 * @author penguin
 */
public interface ReminderRuleService {

    /**
     * 创建提醒规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createReminderRule(@Valid ReminderRuleSaveReqVO createReqVO);

    /**
     * 更新提醒规则
     *
     * @param updateReqVO 更新信息
     */
    void updateReminderRule(@Valid ReminderRuleSaveReqVO updateReqVO);

    /**
     * 删除提醒规则
     *
     * @param id 编号
     */
    void deleteReminderRule(Long id);

    /**
    * 批量删除提醒规则
    *
    * @param ids 编号
    */
    void deleteReminderRuleListByIds(List<Long> ids);

    /**
     * 获得提醒规则
     *
     * @param id 编号
     * @return 提醒规则
     */
    ReminderRuleDO getReminderRule(Long id);

    /**
     * 获得提醒规则分页
     *
     * @param pageReqVO 分页查询
     * @return 提醒规则分页
     */
    PageResult<ReminderRuleDO> getReminderRulePage(ReminderRulePageReqVO pageReqVO);

}