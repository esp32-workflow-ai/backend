package cn.iocoder.yudao.module.iot.service.reminderLog;

import cn.hutool.core.collection.CollUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.iocoder.yudao.module.iot.controller.admin.reminderLog.vo.*;
import cn.iocoder.yudao.module.iot.dal.dataobject.reminderLog.ReminderLogDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;

import cn.iocoder.yudao.module.iot.dal.mysql.reminderLog.ReminderLogMapper;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.diffList;
import static cn.iocoder.yudao.module.iot.enums.ErrorCodeConstants.*;

/**
 * 提醒日志 Service 实现类
 *
 * @author penguin
 */
@Service
@Validated
public class ReminderLogServiceImpl implements ReminderLogService {

    @Resource
    private ReminderLogMapper reminderLogMapper;

    @Override
    public Long createReminderLog(ReminderLogSaveReqVO createReqVO) {
        // 插入
        ReminderLogDO reminderLog = BeanUtils.toBean(createReqVO, ReminderLogDO.class);
        reminderLogMapper.insert(reminderLog);

        // 返回
        return reminderLog.getId();
    }

    @Override
    public void updateReminderLog(ReminderLogSaveReqVO updateReqVO) {
        // 校验存在
        validateReminderLogExists(updateReqVO.getId());
        // 更新
        ReminderLogDO updateObj = BeanUtils.toBean(updateReqVO, ReminderLogDO.class);
        reminderLogMapper.updateById(updateObj);
    }

    @Override
    public void deleteReminderLog(Long id) {
        // 校验存在
        validateReminderLogExists(id);
        // 删除
        reminderLogMapper.deleteById(id);
    }

    @Override
        public void deleteReminderLogListByIds(List<Long> ids) {
        // 删除
        reminderLogMapper.deleteByIds(ids);
        }


    private void validateReminderLogExists(Long id) {
        if (reminderLogMapper.selectById(id) == null) {
            throw exception(REMINDER_LOG_NOT_EXISTS);
        }
    }

    @Override
    public ReminderLogDO getReminderLog(Long id) {
        return reminderLogMapper.selectById(id);
    }

    @Override
    public PageResult<ReminderLogDO> getReminderLogPage(ReminderLogPageReqVO pageReqVO) {
        return reminderLogMapper.selectPage(pageReqVO);
    }

}