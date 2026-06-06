package cn.iocoder.yudao.module.iot.service.notificationRule;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.iot.controller.admin.notificationRule.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.notificationRule.NotificationRuleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

/**
 * 消息转发规则 Service 接口
 *
 * @author penguin
 */
public interface NotificationRuleService {

    /**
     * 创建消息转发规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createNotificationRule(@Valid NotificationRuleSaveReqVO createReqVO);

    /**
     * 更新消息转发规则
     *
     * @param updateReqVO 更新信息
     */
    void updateNotificationRule(@Valid NotificationRuleSaveReqVO updateReqVO);

    /**
     * 删除消息转发规则
     *
     * @param id 编号
     */
    void deleteNotificationRule(Long id);

    /**
    * 批量删除消息转发规则
    *
    * @param ids 编号
    */
    void deleteNotificationRuleListByIds(List<Long> ids);

    /**
     * 获得消息转发规则
     *
     * @param id 编号
     * @return 消息转发规则
     */
    NotificationRuleDO getNotificationRule(Long id);

    /**
     * 获得消息转发规则分页
     *
     * @param pageReqVO 分页查询
     * @return 消息转发规则分页
     */
    PageResult<NotificationRuleDO> getNotificationRulePage(NotificationRulePageReqVO pageReqVO);

}