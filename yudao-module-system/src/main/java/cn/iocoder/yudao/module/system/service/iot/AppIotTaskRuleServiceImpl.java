package cn.iocoder.yudao.module.system.service.iot;

import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotTaskRuleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.iot.AppIotDeviceDO;
import cn.iocoder.yudao.module.system.dal.mysql.iot.AppIotTaskRuleMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class AppIotTaskRuleServiceImpl implements AppIotTaskRuleService {

    @Resource
    private AppIotTaskRuleMapper ruleMapper;
    @Resource
    private AppIotDeviceService deviceService;

    @Override
    public List<AppIotTaskRuleDO> listMyRules(Long userId) {
        return ruleMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRule(Long userId, AppIotTaskRuleDO rule) {
        rule.setUserId(userId);
        if (rule.getDeviceId() == null || rule.getDeviceId().isBlank()) {
            AppIotDeviceDO device = deviceService.getMyDevice(userId);
            if (device == null || device.getDeviceId() == null || device.getDeviceId().isBlank()) {
                throw new IllegalArgumentException("请先绑定设备，再创建提醒规则");
            }
            rule.setDeviceId(device.getDeviceId());
        }
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        ruleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRule(Long userId, AppIotTaskRuleDO rule) {
        getOwned(userId, rule.getId());
        ruleMapper.update(null, new LambdaUpdateWrapper<AppIotTaskRuleDO>()
                .eq(AppIotTaskRuleDO::getId, rule.getId())
                .eq(AppIotTaskRuleDO::getUserId, userId)
                .set(AppIotTaskRuleDO::getName, rule.getName())
                .set(AppIotTaskRuleDO::getType, rule.getType())
                .set(AppIotTaskRuleDO::getStatus, rule.getStatus())
                .set(AppIotTaskRuleDO::getCronExpr, rule.getCronExpr())
                .set(AppIotTaskRuleDO::getTriggerMinutes, rule.getTriggerMinutes())
                .set(AppIotTaskRuleDO::getRepeatType, rule.getRepeatType())
                .set(AppIotTaskRuleDO::getRepeatDays, rule.getRepeatDays())
                .set(AppIotTaskRuleDO::getOneTimeAt, rule.getOneTimeAt())
                .set(AppIotTaskRuleDO::getActiveStartTime, rule.getActiveStartTime())
                .set(AppIotTaskRuleDO::getActiveEndTime, rule.getActiveEndTime())
                .set(AppIotTaskRuleDO::getActionVibrate, rule.getActionVibrate())
                .set(AppIotTaskRuleDO::getActionVibrateMs, rule.getActionVibrateMs())
                .set(AppIotTaskRuleDO::getActionBuzzer, rule.getActionBuzzer())
                .set(AppIotTaskRuleDO::getActionOled, rule.getActionOled())
                .set(AppIotTaskRuleDO::getActionLedColor, rule.getActionLedColor())
                .set(AppIotTaskRuleDO::getActionOledMsg, rule.getActionOledMsg())
                .set(AppIotTaskRuleDO::getRemark, rule.getRemark()));
    }

    @Override
    public void deleteRule(Long userId, Long id) {
        getOwned(userId, id);
        ruleMapper.deleteById(id);
    }

    @Override
    public void toggleRule(Long userId, Long id, Boolean enabled) {
        AppIotTaskRuleDO rule = getOwned(userId, id);
        rule.setStatus(Boolean.TRUE.equals(enabled) ? 1 : 0);
        ruleMapper.updateById(rule);
    }

    @Override
    public long countActiveRules(Long userId) {
        return ruleMapper.countActiveByUserId(userId);
    }

    private AppIotTaskRuleDO getOwned(Long userId, Long id) {
        AppIotTaskRuleDO rule = ruleMapper.selectById(id);
        if (rule == null || !rule.getUserId().equals(userId)) {
            throw new IllegalArgumentException("规则不存在或无权操作");
        }
        return rule;
    }

}
