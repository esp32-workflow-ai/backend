package cn.iocoder.yudao.module.iot.service.reminderRule;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.iot.controller.admin.reminderRule.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderRule.ReminderRuleDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.iot.dal.mysql.reminderRule.ReminderRuleMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.*;

/**
 * 提醒规则 Service 实现类
 *
 * @author penguin
 */
@Service
@Validated
public class ReminderRuleServiceImpl implements ReminderRuleService {

    @Resource
    private ReminderRuleMapper reminderRuleMapper;

    @Override
    public Long createReminderRule(ReminderRuleSaveReqVO createReqVO) {
        // 插入
        ReminderRuleDO reminderRule = BeanUtils.toBean(createReqVO, ReminderRuleDO.class);
        reminderRuleMapper.insert(reminderRule);

        // 返回
        return reminderRule.getId();
    }

    @Override
    public void updateReminderRule(ReminderRuleSaveReqVO updateReqVO) {
        // 校验存在
        validateReminderRuleExists(updateReqVO.getId());
        // 更新
        ReminderRuleDO updateObj = BeanUtils.toBean(updateReqVO, ReminderRuleDO.class);
        reminderRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteReminderRule(Long id) {
        // 校验存在
        validateReminderRuleExists(id);
        // 删除
        reminderRuleMapper.deleteById(id);
    }

    @Override
        public void deleteReminderRuleListByIds(List<Long> ids) {
        // 删除
        reminderRuleMapper.deleteByIds(ids);
        }


    private void validateReminderRuleExists(Long id) {
        if (reminderRuleMapper.selectById(id) == null) {
            throw exception(REMINDER_RULE_NOT_EXISTS);
        }
    }

    @Override
    public ReminderRuleDO getReminderRule(Long id) {
        return reminderRuleMapper.selectById(id);
    }

    @Override
    public PageResult<ReminderRuleDO> getReminderRulePage(ReminderRulePageReqVO pageReqVO) {
        return reminderRuleMapper.selectPage(pageReqVO);
    }

}