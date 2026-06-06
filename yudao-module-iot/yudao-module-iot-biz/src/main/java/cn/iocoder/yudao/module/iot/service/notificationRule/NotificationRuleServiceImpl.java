package cn.iocoder.yudao.module.iot.service.notificationRule;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.iot.controller.admin.notificationRule.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.notificationRule.NotificationRuleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.iot.dal.mysql.notificationRule.NotificationRuleMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.*;

/**
 * 消息转发规则 Service 实现类
 *
 * @author penguin
 */
@Service
@Validated
public class NotificationRuleServiceImpl implements NotificationRuleService {

    @Resource
    private NotificationRuleMapper notificationRuleMapper;

    @Override
    public Long createNotificationRule(NotificationRuleSaveReqVO createReqVO) {
        // 插入
        NotificationRuleDO notificationRule = BeanUtils.toBean(createReqVO, NotificationRuleDO.class);
        notificationRuleMapper.insert(notificationRule);

        // 返回
        return notificationRule.getId();
    }

    @Override
    public void updateNotificationRule(NotificationRuleSaveReqVO updateReqVO) {
        // 校验存在
        validateNotificationRuleExists(updateReqVO.getId());
        // 更新
        NotificationRuleDO updateObj = BeanUtils.toBean(updateReqVO, NotificationRuleDO.class);
        notificationRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteNotificationRule(Long id) {
        // 校验存在
        validateNotificationRuleExists(id);
        // 删除
        notificationRuleMapper.deleteById(id);
    }

    @Override
        public void deleteNotificationRuleListByIds(List<Long> ids) {
        // 删除
        notificationRuleMapper.deleteByIds(ids);
        }


    private void validateNotificationRuleExists(Long id) {
        if (notificationRuleMapper.selectById(id) == null) {
            throw exception(NOTIFICATION_RULE_NOT_EXISTS);
        }
    }

    @Override
    public NotificationRuleDO getNotificationRule(Long id) {
        return notificationRuleMapper.selectById(id);
    }

    @Override
    public PageResult<NotificationRuleDO> getNotificationRulePage(NotificationRulePageReqVO pageReqVO) {
        return notificationRuleMapper.selectPage(pageReqVO);
    }

}